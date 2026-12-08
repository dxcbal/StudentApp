package com.studentapp.presentation.controller;

import com.studentapp.application.dto.PaymentDto;
import com.studentapp.application.task.ParallelPaymentDemo;
import com.studentapp.application.task.TaskRunner;
import com.studentapp.application.usecase.PaymentUseCase;
import com.studentapp.application.usecase.StudentUseCase;
import com.studentapp.domain.entity.Payment;
import com.studentapp.domain.exception.DomainException;
import com.studentapp.domain.payment.CardPayment;
import com.studentapp.domain.payment.CashPayment;
import com.studentapp.domain.payment.KaspiPayment;
import com.studentapp.domain.payment.PaymentStrategy;
import com.studentapp.presentation.mapper.StudentMapper;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;

// Контроллер оплат: по выбору в GUI создаёт нужную стратегию из первого проекта
public class PaymentController {

    // Способы оплаты: название -> подпись поля и фабрика стратегии.
    // Новый способ оплаты = одна строка здесь + новый класс PaymentStrategy (OCP)
    private final Map<String, String> hints = new LinkedHashMap<>();
    private final Map<String, Function<String, PaymentStrategy>> factories = new LinkedHashMap<>();

    private final StudentUseCase students;
    private final PaymentUseCase payments;
    private final TaskRunner runner;

    public PaymentController(StudentUseCase students, PaymentUseCase payments, TaskRunner runner) {
        this.students = students;
        this.payments = payments;
        this.runner = runner;

        register("Банковская карта", "Номер карты:", CardPayment::new);
        register("Kaspi", "Телефон Kaspi:", KaspiPayment::new);
        register("Наличные", "Дали наличными:", text -> new CashPayment(parseMoney(text)));
    }

    private void register(String name, String hint, Function<String, PaymentStrategy> factory) {
        hints.put(name, hint);
        factories.put(name, factory);
    }

    public List<String> getMethodNames() {
        return new ArrayList<>(factories.keySet());
    }

    public String getHint(String method) {
        return hints.getOrDefault(method, "Данные:");
    }

    public void pay(int studentId, String purpose, String amountText, String method, String detail,
                    Consumer<PaymentDto> onSuccess, Consumer<Exception> onError) {
        runner.run(() -> {
            double amount = parseMoney(amountText);
            PaymentStrategy strategy = factories.get(method).apply(detail);
            Payment p = payments.pay(studentId, purpose, amount, strategy);
            return StudentMapper.toDto(p);
        }, onSuccess, onError);
    }

    public void runParallelDemo(int studentId, int threads, double amount,
                                Consumer<String> onDone, Consumer<Exception> onError) {
        runner.run(new ParallelPaymentDemo(students, payments, studentId, threads, amount), onDone, onError);
    }

    public List<PaymentDto> getHistory() {
        List<PaymentDto> list = new ArrayList<>();
        for (Payment p : payments.getHistory()) {
            list.add(StudentMapper.toDto(p));
        }
        return list;
    }

    private static double parseMoney(String text) {
        try {
            return Double.parseDouble(text.trim().replace(',', '.').replace(" ", ""));
        } catch (NumberFormatException | NullPointerException e) {
            throw new IllegalArgumentException("Сумма должна быть числом");
        }
    }

    // Для вывода ошибок пользователю
    public static String messageOf(Exception e) {
        if (e instanceof DomainException || e instanceof IllegalArgumentException) {
            return e.getMessage();
        }
        return "Ошибка БД: " + e.getMessage();
    }
}
