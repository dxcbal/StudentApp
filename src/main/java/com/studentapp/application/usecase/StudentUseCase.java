package com.studentapp.application.usecase;

import com.studentapp.application.observer.StudentObserver;
import com.studentapp.application.sort.SortStrategy;
import com.studentapp.domain.entity.Student;

import java.util.List;
import java.util.Map;
import java.util.Set;

// Сценарии работы со студентами. Presentation зависит от этого интерфейса, а не от реализации (DIP)
public interface StudentUseCase {
    void reload() throws Exception;
    Student add(Student student) throws Exception;
    Student edit(Student student) throws Exception;
    void delete(int id) throws Exception;
    int promoteGroup(String groupName) throws Exception;

    List<Student> search(String query, String group, SortStrategy sortStrategy);
    Student findById(int id);
    List<Student> getAll();
    Set<String> getGroups();
    Map<String, Integer> getCountByGroup();
    Map<Integer, Integer> getCountByCourse();
    double getPaidTotal();
    int size();

    void addObserver(StudentObserver observer);
    void notifyStatus(String message);
}
