package com.studentapp.presentation.mapper;

import com.studentapp.application.dto.PaymentDto;
import com.studentapp.application.dto.StudentDto;
import com.studentapp.domain.entity.Payment;
import com.studentapp.domain.entity.Student;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

// Преобразование Entity <-> DTO (слой Interface Adapters)
public final class StudentMapper {
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");

    private StudentMapper() {
    }

    public static StudentDto toDto(Student s) {
        return new StudentDto(s.getId(), s.getName(), s.getGroupName(), s.getCourse(), s.getEmail(), s.getPaidTotal());
    }

    public static Student toEntity(StudentDto d) {
        return new Student(d.id, d.name, d.groupName, d.course, d.email, d.paidTotal);
    }

    public static List<StudentDto> toDtoList(List<Student> list) {
        List<StudentDto> result = new ArrayList<>();
        for (Student s : list) {
            result.add(toDto(s));
        }
        return result;
    }

    public static PaymentDto toDto(Payment p) {
        return new PaymentDto(p.getId(), p.getStudentName(), p.getPurpose(), p.getAmount(),
                p.getMethod(), p.getCreatedAt().format(DATE));
    }
}
