package com.studentapp.application.task;

import com.studentapp.application.usecase.PaymentUseCase;
import com.studentapp.application.usecase.StudentUseCase;
import com.studentapp.domain.entity.Student;
import com.studentapp.domain.exception.DomainException;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

// Демонстрация потоков + ACID:
// N потоков одновременно оплачивают одного студента.
// Итоговая сумма должна вырасти ровно на N * amount — значит, транзакции изолированы
// и ни одно обновление не потерялось.
public class ParallelPaymentDemo implements Callable<String> {
    private final StudentUseCase students;
    private final PaymentUseCase payments;
    private final int studentId;
    private final int threads;
    private final double amount;

    public ParallelPaymentDemo(StudentUseCase students, PaymentUseCase payments,
                               int studentId, int threads, double amount) {
        this.students = students;
        this.payments = payments;
        this.studentId = studentId;
        this.threads = threads;
        this.amount = amount;
    }

    @Override
    public String call() throws Exception {
        Student before = students.findById(studentId);
        if (before == null) {
            throw new DomainException("Выберите студента");
        }
        double startTotal = before.getPaidTotal();

        AtomicInteger threadNo = new AtomicInteger(1);
        ExecutorService pool = Executors.newFixedThreadPool(threads,
                r -> new Thread(r, "pay-thread-" + threadNo.getAndIncrement()));
        CountDownLatch startSignal = new CountDownLatch(1);
        List<Future<String>> futures = new ArrayList<>();
        try {
            for (int i = 1; i <= threads; i++) {
                futures.add(pool.submit(new ParallelPaymentTask(payments, studentId, amount, i, startSignal)));
            }
            startSignal.countDown(); // старт для всех потоков одновременно

            StringBuilder log = new StringBuilder();
            for (Future<String> f : futures) {
                log.append("• ").append(f.get()).append('\n'); // ждём завершения каждого потока
            }

            students.reload();
            double endTotal = students.findById(studentId).getPaidTotal();
            double expected = startTotal + threads * amount;
            boolean ok = Math.abs(endTotal - expected) < 0.001;

            return threads + " потоков одновременно оплатили по " + amount + " тг студенту «"
                    + before.getName() + "»\n\n" + log
                    + "\nБыло оплачено: " + startTotal + " тг"
                    + "\nОжидается:     " + expected + " тг"
                    + "\nСтало:         " + endTotal + " тг"
                    + (ok ? "\n\n✔ Сумма сошлась — ни одна оплата не потерялась (транзакции + FOR UPDATE)"
                          : "\n\n✘ Сумма не сошлась!");
        } finally {
            pool.shutdown();
        }
    }
}
