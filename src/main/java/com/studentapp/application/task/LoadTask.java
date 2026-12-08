package com.studentapp.application.task;

import com.studentapp.application.usecase.PaymentUseCase;
import com.studentapp.application.usecase.StudentUseCase;

// Фоновая загрузка студентов и истории оплат из БД (Runnable)
public class LoadTask implements Runnable {
    private final StudentUseCase students;
    private final PaymentUseCase payments;

    public LoadTask(StudentUseCase students, PaymentUseCase payments) {
        this.students = students;
        this.payments = payments;
    }

    @Override
    public void run() {
        students.notifyStatus("Загрузка из базы... (поток " + Thread.currentThread().getName() + ")");
        try {
            payments.reloadHistory();
            students.reload(); // оповестит экраны через Observer
            students.notifyStatus("Загружено студентов: " + students.size());
        } catch (Exception e) {
            students.notifyStatus("Ошибка загрузки: " + e.getMessage());
        }
    }
}
