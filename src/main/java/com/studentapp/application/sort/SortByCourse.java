package com.studentapp.application.sort;

import com.studentapp.domain.entity.Student;

import java.util.Comparator;
import java.util.List;

public class SortByCourse implements SortStrategy {
    public String getName() { return "По курсу"; }

    public void sort(List<Student> students) {
        students.sort(Comparator.comparingInt(Student::getCourse).thenComparing(Student::getName));
    }
}
