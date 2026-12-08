package com.studentapp.domain.repository;

import com.studentapp.domain.entity.Payment;

import java.util.List;

// Отдельный маленький интерфейс для платежей (ISP): кому нужны только студенты — не видят платежи
public interface PaymentRepository {
    List<Payment> findAll() throws Exception;

    // Сохраняет платёж и увеличивает сумму оплат студента в ОДНОЙ транзакции (ACID)
    void saveWithBalance(Payment payment) throws Exception;
}
