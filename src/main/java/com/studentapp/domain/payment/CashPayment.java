package com.studentapp.domain.payment;

// Оплата наличными
public class CashPayment implements PaymentStrategy {
    private final double cash;
    private String message = "";

    public CashPayment(double cash) {
        this.cash = cash;
    }

    public boolean pay(double amount) {
        if (cash < amount) {
            message = "Недостаточно наличных: дали " + cash + " тг, нужно " + amount + " тг";
            System.out.println(message);
            return false;
        }
        message = "Оплата наличными: " + amount + " тг, сдача " + (cash - amount) + " тг";
        System.out.println(message);
        return true;
    }

    public String getName() {
        return "Наличные";
    }

    public String getMessage() {
        return message;
    }
}
