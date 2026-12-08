package com.studentapp.application.usecase;

import com.studentapp.domain.entity.Payment;
import com.studentapp.domain.payment.PaymentStrategy;

import java.util.List;

// Сценарии оплаты
public interface PaymentUseCase {
    Payment pay(int studentId, String purpose, double amount, PaymentStrategy strategy) throws Exception;
    void reloadHistory() throws Exception;
    List<Payment> getHistory();
}
