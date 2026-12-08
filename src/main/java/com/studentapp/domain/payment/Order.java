package com.studentapp.domain.payment;

import com.studentapp.domain.entity.Student;
import com.studentapp.domain.exception.DomainException;

// Заказ (из первого проекта): раньше — абонемент в фитнес-клуб, теперь — оплата студента
// (обучение, общежитие, абонемент в спортзал и т.д.)
public class Order {
    private final Student client;
    private final String purpose;
    private final double price;
    private PaymentStrategy paymentStrategy; // зависимость от интерфейса (DIP)

    public Order(Student client, String purpose, double price) {
        this.client = client;
        this.purpose = purpose;
        this.price = price;
    }

    public void setPaymentStrategy(PaymentStrategy paymentStrategy) {
        this.paymentStrategy = paymentStrategy;
    }

    // Бизнес-правила заказа + вызов выбранной стратегии.
    // Order не знает, какая именно стратегия пришла (OCP: новый способ оплаты = новый класс)
    public void checkout() throws DomainException {
        if (client == null) {
            throw new DomainException("Выберите студента");
        }
        if (purpose == null || purpose.isBlank()) {
            throw new DomainException("Укажите назначение платежа");
        }
        if (price <= 0) {
            throw new DomainException("Сумма должна быть больше нуля");
        }
        if (paymentStrategy == null) {
            throw new DomainException("Выберите способ оплаты");
        }
        System.out.println("Клиент: " + client.getName() + " | Назначение: " + purpose + " | Цена: " + price + " тг");
        System.out.println("Способ оплаты: " + paymentStrategy.getName());
        boolean paid = paymentStrategy.pay(price);
        if (!paid) {
            System.out.println("Статус: оплата не прошла");
            throw new DomainException(paymentStrategy.getMessage());
        }
        System.out.println("Статус: оплачено");
    }

    public Student getClient() { return client; }
    public String getPurpose() { return purpose; }
    public double getPrice() { return price; }
    public PaymentStrategy getPaymentStrategy() { return paymentStrategy; }
}
