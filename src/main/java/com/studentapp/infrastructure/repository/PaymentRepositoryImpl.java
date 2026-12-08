package com.studentapp.infrastructure.repository;

import com.studentapp.domain.entity.Payment;
import com.studentapp.domain.exception.DomainException;
import com.studentapp.domain.repository.PaymentRepository;
import com.studentapp.infrastructure.datasource.DatabaseConfig;
import com.studentapp.infrastructure.datasource.TransactionManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// Реализация репозитория платежей для MySQL
public class PaymentRepositoryImpl implements PaymentRepository {

    private final DatabaseConfig config;
    private final TransactionManager tx;

    public PaymentRepositoryImpl(DatabaseConfig config, TransactionManager tx) {
        this.config = config;
        this.tx = tx;
    }

    @Override
    public List<Payment> findAll() throws SQLException {
        List<Payment> list = new ArrayList<>();
        String sql = "SELECT p.*, s.name AS student_name FROM payments p "
                + "JOIN students s ON s.id = p.student_id ORDER BY p.id DESC";
        try (Connection conn = config.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Payment(
                        rs.getInt("id"),
                        rs.getInt("student_id"),
                        rs.getString("student_name"),
                        rs.getString("purpose"),
                        rs.getDouble("amount"),
                        rs.getString("method"),
                        rs.getTimestamp("created_at").toLocalDateTime()));
            }
        }
        return list;
    }

    // Два изменения, которые должны произойти вместе:
    //   1) запись платежа в payments
    //   2) увеличение paid_total у студента
    // Если упадёт любой шаг — откатятся оба (Atomicity).
    // SELECT ... FOR UPDATE блокирует строку студента: параллельные оплаты ждут друг друга
    // и не затирают сумму (Isolation, без «потерянного обновления»).
    @Override
    public void saveWithBalance(Payment p) throws Exception {
        tx.inTransaction(conn -> {
            double current;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT paid_total FROM students WHERE id = ? FOR UPDATE")) {
                ps.setInt(1, p.getStudentId());
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new DomainException("Студент не найден в базе");
                    }
                    current = rs.getDouble(1);
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO payments (student_id, purpose, amount, method, created_at) VALUES (?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, p.getStudentId());
                ps.setString(2, p.getPurpose());
                ps.setDouble(3, p.getAmount());
                ps.setString(4, p.getMethod());
                ps.setTimestamp(5, Timestamp.valueOf(p.getCreatedAt()));
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        p.setId(keys.getInt(1));
                    }
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE students SET paid_total = ? WHERE id = ?")) {
                ps.setDouble(1, current + p.getAmount());
                ps.setInt(2, p.getStudentId());
                ps.executeUpdate();
            }
            return null;
        });
    }
}
