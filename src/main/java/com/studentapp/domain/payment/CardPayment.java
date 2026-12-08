package com.studentapp.domain.payment;

// Оплата банковской картой
public class CardPayment implements PaymentStrategy {
    private final String cardNumber;
    private String message = "";

    public CardPayment(String cardNumber) {
        this.cardNumber = cardNumber == null ? "" : cardNumber.replaceAll("\\s", "");
    }

    public boolean pay(double amount) {
        if (!cardNumber.matches("\\d{16}")) {
            message = "Номер карты должен состоять из 16 цифр";
            return false;
        }
        String last4 = cardNumber.substring(cardNumber.length() - 4);
        message = "Оплата картой **** " + last4 + ": " + amount + " тг";
        System.out.println(message);
        return true;
    }

    public String getName() {
        return "Банковская карта";
    }

    public String getMessage() {
        return message;
    }
}
