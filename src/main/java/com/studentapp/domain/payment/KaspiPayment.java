package com.studentapp.domain.payment;

// Оплата через Kaspi
public class KaspiPayment implements PaymentStrategy {
    private final String phone;
    private String message = "";

    public KaspiPayment(String phone) {
        this.phone = phone == null ? "" : phone.trim();
    }

    public boolean pay(double amount) {
        if (phone.replaceAll("\\D", "").length() < 10) {
            message = "Укажите номер телефона Kaspi";
            return false;
        }
        System.out.println("Счёт на " + amount + " тг отправлен в Kaspi на номер " + phone);
        message = "Оплата через Kaspi подтверждена (" + phone + "): " + amount + " тг";
        System.out.println(message);
        return true;
    }

    public String getName() {
        return "Kaspi";
    }

    public String getMessage() {
        return message;
    }
}
