package com.studentapp.application.dto;

// DTO — простой объект для передачи данных студента в интерфейс (GUI не работает с Entity напрямую)
public class StudentDto {
    public final int id;
    public final String name;
    public final String groupName;
    public final int course;
    public final String email;
    public final double paidTotal;

    public StudentDto(int id, String name, String groupName, int course, String email, double paidTotal) {
        this.id = id;
        this.name = name;
        this.groupName = groupName;
        this.course = course;
        this.email = email;
        this.paidTotal = paidTotal;
    }

    @Override
    public String toString() {
        return name + " (" + groupName + ")"; // так студент показывается в выпадающем списке
    }
}
