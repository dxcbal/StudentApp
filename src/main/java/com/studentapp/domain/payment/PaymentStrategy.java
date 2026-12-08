package com.studentapp.domain.payment;

// Стратегия оплаты (общий интерфейс) — из первого проекта (Вариант 6. Strategy + OCP + DIP)
public interface PaymentStrategy {
    boolean pay(double amount);
    String getName();

    // Текст результата последней оплаты — чтобы показать его в окне, а не только в консоли
    String getMessage();
}
