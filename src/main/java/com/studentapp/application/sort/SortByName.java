package com.studentapp.application.sort;

import com.studentapp.domain.entity.Student;

import java.util.Comparator;
import java.util.List;

public class SortByName implements SortStrategy {
    public String getName() { return "По ФИО"; }

    public void sort(List<Student> students) {
        students.sort(Comparator.comparing(Student::getName, String.CASE_INSENSITIVE_ORDER));
    }
}
