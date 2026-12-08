package com.studentapp.application.task;

import com.studentapp.application.usecase.PaymentUseCase;
import com.studentapp.domain.payment.KaspiPayment;

import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;

// Одна из нескольких оплат, которые запускаются ОДНОВРЕМЕННО в разных потоках.
// Нужна для демонстрации: благодаря транзакции и блокировке строки (SELECT ... FOR UPDATE)
// сумма оплат студента считается правильно, ни одна оплата не теряется.
public class ParallelPaymentTask implements Callable<String> {
    private final PaymentUseCase payments;
    private final int studentId;
    private final double amount;
    private final int number;
    private final CountDownLatch startSignal;

    public ParallelPaymentTask(PaymentUseCase payments, int studentId, double amount,
                               int number, CountDownLatch startSignal) {
        this.payments = payments;
        this.studentId = studentId;
        this.amount = amount;
        this.number = number;
        this.startSignal = startSignal;
    }

    @Override
    public String call() throws Exception {
        startSignal.await(); // все потоки ждут общего старта, чтобы стартовать одновременно
        String thread = Thread.currentThread().getName();
        payments.pay(studentId, "Параллельная оплата №" + number, amount,
                new KaspiPayment("+7 700 000 00 0" + number));
        return "Оплата №" + number + " выполнена в потоке " + thread;
    }
}
