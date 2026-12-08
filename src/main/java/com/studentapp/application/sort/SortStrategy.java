package com.studentapp.application.sort;

import com.studentapp.domain.entity.Student;

import java.util.List;

// Strategy: разные способы сортировки списка студентов
public interface SortStrategy {
    String getName();
    void sort(List<Student> students);
}
