package com.studentapp.application.sort;

import com.studentapp.domain.entity.Student;

import java.util.Comparator;
import java.util.List;

public class SortByGroup implements SortStrategy {
    public String getName() { return "По группе"; }

    public void sort(List<Student> students) {
        students.sort(Comparator.comparing((Student s) -> s.getGroupName() == null ? "" : s.getGroupName())
                .thenComparing(Student::getName));
    }
}
