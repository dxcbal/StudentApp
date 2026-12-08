package task;

import db.StudentRepository;
import model.Student;
import service.StudentService;

import javax.swing.*;
import java.util.List;

// Фоновая загрузка студентов из БД (Runnable)
public class LoadTask implements Runnable {
    private final StudentRepository repository;
    private final StudentService service;

    public LoadTask(StudentRepository repository, StudentService service) {
        this.repository = repository;
        this.service = service;
    }

    @Override
    public void run() {
        SwingUtilities.invokeLater(() -> service.notifyStatus("Загрузка из базы..."));
        try {
            List<Student> list = repository.findAll();
            // Интерфейс Swing обновляем только в потоке GUI
            SwingUtilities.invokeLater(() -> {
                service.setAll(list);
                service.notifyStatus("Загружено студентов: " + list.size());
            });
        } catch (Exception e) {
            SwingUtilities.invokeLater(() -> service.notifyStatus("Ошибка загрузки: " + e.getMessage()));
        }
    }
}
