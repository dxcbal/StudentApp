package com.studentapp.application.sort;

import com.studentapp.domain.entity.Student;

import java.util.Comparator;
import java.util.List;

public class SortById implements SortStrategy {
    public String getName() { return "По ID"; }

    public void sort(List<Student> students) {
        students.sort(Comparator.comparingInt(Student::getId));
    }
}
