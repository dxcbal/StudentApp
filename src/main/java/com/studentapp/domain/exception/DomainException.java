package com.studentapp.domain.exception;

// Ошибка бизнес-правила (как ClubException в проекте фитнес-клуба)
public class DomainException extends Exception {
    public DomainException(String message) {
        super(message);
    }
}
