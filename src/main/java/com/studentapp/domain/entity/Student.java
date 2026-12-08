package com.studentapp.domain.entity;

import com.studentapp.domain.exception.DomainException;

// Сущность «Студент». Domain ни от кого не зависит: здесь только данные и бизнес-правила
public class Student {
    public static final int MIN_COURSE = 1;
    public static final int MAX_COURSE = 4;

    private int id;
    private final String name;
    private final String groupName;
    private final int course;
    private final String email;
    private final double paidTotal; // сколько студент всего оплатил (обновляется в транзакции)

    public Student(int id, String name, String groupName, int course, String email, double paidTotal) {
        this.id = id;
        this.name = name;
        this.groupName = groupName;
        this.course = course;
        this.email = email;
        this.paidTotal = paidTotal;
    }

    public Student(int id, String name, String groupName, int course, String email) {
        this(id, name, groupName, course, email, 0);
    }

    // Бизнес-правила студента
    public void validate() throws DomainException {
        if (name == null || name.isBlank()) {
            throw new DomainException("Введите ФИО");
        }
        if (course < MIN_COURSE || course > MAX_COURSE) {
            throw new DomainException("Курс должен быть от " + MIN_COURSE + " до " + MAX_COURSE);
        }
        if (email != null && !email.isEmpty() && !email.contains("@")) {
            throw new DomainException("Неверный email");
        }
    }

    public boolean canBePromoted() {
        return course < MAX_COURSE;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getGroupName() { return groupName; }
    public int getCourse() { return course; }
    public String getEmail() { return email; }
    public double getPaidTotal() { return paidTotal; }

    public void setId(int id) { this.id = id; }
}
