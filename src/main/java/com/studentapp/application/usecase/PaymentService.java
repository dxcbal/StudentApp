package com.studentapp.application.usecase;

import com.studentapp.domain.entity.Payment;
import com.studentapp.domain.entity.Student;
import com.studentapp.domain.exception.DomainException;
import com.studentapp.domain.payment.Order;
import com.studentapp.domain.payment.PaymentStrategy;
import com.studentapp.domain.repository.PaymentRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Оплата: использует Order и PaymentStrategy из первого проекта,
// а результат сохраняет в БД одной транзакцией через PaymentRepository
public class PaymentService implements PaymentUseCase {

    private final PaymentRepository paymentRepository;
    private final StudentUseCase students;
    private final List<Payment> history = new ArrayList<>();

    public PaymentService(PaymentRepository paymentRepository, StudentUseCase students) {
        this.paymentRepository = paymentRepository;
        this.students = students;
    }

    @Override
    public Payment pay(int studentId, String purpose, double amount, PaymentStrategy strategy) throws Exception {
        Student student = students.findById(studentId);
        if (student == null) {
            throw new DomainException("Студент не найден");
        }

        // 1. Бизнес-логика первого проекта: заказ + выбранная стратегия оплаты
        Order order = new Order(student, purpose, amount);
        order.setPaymentStrategy(strategy);
        order.checkout(); // если оплата не прошла — исключение, в БД ничего не пишется

        // 2. Сохранение: платёж + сумма оплат студента — атомарно (ACID)
        Payment payment = new Payment(0, student.getId(), student.getName(), purpose,
                amount, strategy.getName(), LocalDateTime.now());
        paymentRepository.saveWithBalance(payment);

        reloadHistory();
        students.reload(); // обновить «Оплачено» у студентов
        students.notifyStatus(strategy.getMessage());
        return payment;
    }

    @Override
    public void reloadHistory() throws Exception {
        List<Payment> list = paymentRepository.findAll();
        synchronized (this) {
            history.clear();
            history.addAll(list);
        }
    }

    @Override
    public synchronized List<Payment> getHistory() {
        return new ArrayList<>(history);
    }
}
