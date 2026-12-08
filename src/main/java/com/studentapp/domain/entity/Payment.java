package com.studentapp.domain.entity;

import java.time.LocalDateTime;

// Сущность «Платёж»: запись об успешной оплате студента
public class Payment {
    private int id;
    private final int studentId;
    private final String studentName;
    private final String purpose;
    private final double amount;
    private final String method;
    private final LocalDateTime createdAt;

    public Payment(int id, int studentId, String studentName, String purpose,
                   double amount, String method, LocalDateTime createdAt) {
        this.id = id;
        this.studentId = studentId;
        this.studentName = studentName;
        this.purpose = purpose;
        this.amount = amount;
        this.method = method;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public int getStudentId() { return studentId; }
    public String getStudentName() { return studentName; }
    public String getPurpose() { return purpose; }
    public double getAmount() { return amount; }
    public String getMethod() { return method; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public void setId(int id) { this.id = id; }
}
