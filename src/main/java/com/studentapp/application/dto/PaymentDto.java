package com.studentapp.application.dto;

// DTO платежа для таблицы «История оплат»
public class PaymentDto {
    public final int id;
    public final String studentName;
    public final String purpose;
    public final double amount;
    public final String method;
    public final String createdAt;

    public PaymentDto(int id, String studentName, String purpose, double amount, String method, String createdAt) {
        this.id = id;
        this.studentName = studentName;
        this.purpose = purpose;
        this.amount = amount;
        this.method = method;
        this.createdAt = createdAt;
    }
}
