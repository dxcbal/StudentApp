package db;

import model.Student;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// Реализация репозитория для MySQL
public class DAO implements StudentRepository {

    private Connection connect() throws SQLException {
        return DBConnection.getInstance().getConnection();
    }

    @Override
    public List<Student> findAll() throws SQLException {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT * FROM students ORDER BY id";
        try (Connection conn = connect();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Student(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("group_name"),
                        rs.getInt("course"),
                        rs.getString("email")));
            }
        }
        return list;
    }

    @Override
    public void insert(Student s) throws SQLException {
        String sql = "INSERT INTO students (name, group_name, course, email) VALUES (?, ?, ?, ?)";
        try (Connection conn = connect();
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
        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getName());
            ps.setString(2, s.getGroupName());
            ps.setInt(3, s.getCourse());
            ps.setString(4, s.getEmail());
            ps.setInt(5, s.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM students WHERE id = ?";
        try (Connection conn = connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
