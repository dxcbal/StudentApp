package db;

import model.Student;

import java.sql.SQLException;
import java.util.List;

// Абстракция хранилища: остальной код не знает, что внутри MySQL
public interface StudentRepository {
    List<Student> findAll() throws SQLException;
    void insert(Student student) throws SQLException;
    void update(Student student) throws SQLException;
    void delete(int id) throws SQLException;
}
