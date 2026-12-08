package com.studentapp.domain.repository;

import com.studentapp.domain.entity.Student;

import java.util.List;

// Абстракция хранилища студентов (DIP): Application знает только этот интерфейс, а не MySQL
public interface StudentRepository {
    List<Student> findAll() throws Exception;
    void insert(Student student) throws Exception;
    void update(Student student) throws Exception;
    void delete(int id) throws Exception;

    // Перевод всей группы на следующий курс одной транзакцией:
    // либо переводятся все студенты группы, либо никто (атомарность)
    int promoteGroup(String groupName) throws Exception;
}
