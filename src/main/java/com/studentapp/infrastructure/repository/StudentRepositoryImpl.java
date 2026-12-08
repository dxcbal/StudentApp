package com.studentapp.infrastructure.repository;

import com.studentapp.domain.entity.Student;
import com.studentapp.domain.exception.DomainException;
import com.studentapp.domain.repository.StudentRepository;
import com.studentapp.infrastructure.datasource.DatabaseConfig;
import com.studentapp.infrastructure.datasource.TransactionManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// Реализация репозитория студентов для MySQL (бывший DAO): весь SQL — только здесь
public class StudentRepositoryImpl implements StudentRepository {

    private final DatabaseConfig config;
    private final TransactionManager tx;

    public StudentRepositoryImpl(DatabaseConfig config, TransactionManager tx) {
        this.config = config;
        this.tx = tx;
    }

    @Override
    public List<Student> findAll() throws SQLException {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT * FROM students ORDER BY id";
        try (Connection conn = config.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    @Override
    public void insert(Student s) throws SQLException {
        String sql = "INSERT INTO students (name, group_name, course, email) VALUES (?, ?, ?, ?)";
        try (Connection conn = config.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, s.getName());
            ps.setString(2, s.getGroupName());
            ps.setInt(3, s.getCourse());
            ps.setString(4, s.getEmail());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    s.setId(keys.getInt(1));
                }
            }
        }
    }

    @Override
    public void update(Student s) throws SQLException {
        String sql = "UPDATE students SET name = ?, group_name = ?, course = ?, email = ? WHERE id = ?";
        try (Connection conn = config.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getName());
            ps.setString(2, s.getGroupName());
            ps.setInt(3, s.getCourse());
            ps.setString(4, s.getEmail());
            ps.setInt(5, s.getId());
            ps.executeUpdate();
        }
    }

    // Удаление студента вместе с его платежами — одной транзакцией
    @Override
    public void delete(int id) throws Exception {
        tx.inTransaction(conn -> {
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM payments WHERE student_id = ?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM students WHERE id = ?")) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }
            return null;
        });
    }

    // Перевод группы на следующий курс — атомарно.
    // Студенты переводятся по одному; если кто-то уже на последнем курсе,
    // бросается исключение и TransactionManager делает ROLLBACK:
    // уже переведённые в этой транзакции студенты возвращаются на свой курс.
    @Override
    public int promoteGroup(String groupName) throws Exception {
        return tx.inTransaction(conn -> {
            List<Student> group = new ArrayList<>();
            // FOR UPDATE — блокируем строки группы, пока транзакция не закончится (Isolation)
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT * FROM students WHERE group_name = ? ORDER BY course, id FOR UPDATE")) {
                ps.setString(1, groupName);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        group.add(map(rs));
                    }
                }
            }
            int updated = 0;
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE students SET course = course + 1 WHERE id = ?")) {
                for (Student s : group) {
                    if (!s.canBePromoted()) { // бизнес-правило из Domain
                        throw new DomainException("Студент «" + s.getName() + "» уже на "
                                + Student.MAX_COURSE + " курсе.\nПеревод группы отменён (ROLLBACK).\n"
                                + "Уже переведённых в этой транзакции и возвращённых обратно: " + updated);
                    }
                    ps.setInt(1, s.getId());
                    ps.executeUpdate();
                    updated++;
                }
            }
            return updated;
        });
    }

    private Student map(ResultSet rs) throws SQLException {
        return new Student(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("group_name"),
                rs.getInt("course"),
                rs.getString("email"),
                rs.getDouble("paid_total"));
    }
}
