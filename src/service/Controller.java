package service;

import db.StudentRepository;
import model.Student;
import task.ExportTask;
import task.LoadTask;

import java.io.File;
import java.sql.SQLException;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

// CRUD-логика: Dashboard вызывает эти методы, работа с БД идёт через репозиторий
public class Controller {
    private final StudentRepository repository;
    private final StudentService service;

    public Controller(StudentRepository repository, StudentService service) {
        this.repository = repository;
        this.service = service;
    }

    // Загрузка выполняется в отдельном потоке, чтобы окно не зависало
    public void load() {
        Thread thread = new Thread(new LoadTask(repository, service), "load-students");
        thread.start();
    }

    public void add(Student student) throws SQLException {
        validate(student);
        repository.insert(student);
        service.add(student);
        service.notifyStatus("Добавлен: " + student.getName());
    }

    public void edit(Student student) throws SQLException {
        validate(student);
        repository.update(student);
        service.update(student);
        service.notifyStatus("Изменён: " + student.getName());
    }

    public void delete(int id) throws SQLException {
        Student s = service.findById(id);
        repository.delete(id);
        service.remove(id);
        service.notifyStatus("Удалён: " + (s != null ? s.getName() : "id " + id));
    }

    // Экспорт в CSV тоже в отдельном потоке
    public void export(List<Student> students, File file, IntConsumer onProgress, Consumer<String> onFinish) {
        Thread thread = new Thread(new ExportTask(students, file, onProgress, onFinish), "export-csv");
        thread.start();
    }

    private void validate(Student s) {
        if (s.getName() == null || s.getName().isBlank()) {
            throw new IllegalArgumentException("Введите ФИО");
        }
        if (s.getCourse() < 1 || s.getCourse() > 4) {
            throw new IllegalArgumentException("Курс должен быть от 1 до 4");
        }
        if (s.getEmail() != null && !s.getEmail().isEmpty()) {
            if (!s.getEmail().contains("@")) {
                throw new IllegalArgumentException("Неверный email");
            }
            if (service.emailExists(s.getEmail(), s.getId())) {
                throw new IllegalArgumentException("Такой email уже есть");
            }
        }
    }
}
