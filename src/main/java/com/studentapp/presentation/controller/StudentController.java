package com.studentapp.presentation.controller;

import com.studentapp.application.dto.StudentDto;
import com.studentapp.application.observer.StudentObserver;
import com.studentapp.application.sort.SortStrategy;
import com.studentapp.application.task.LoadTask;
import com.studentapp.application.task.TaskRunner;
import com.studentapp.application.usecase.ExportUseCase;
import com.studentapp.application.usecase.PaymentUseCase;
import com.studentapp.application.usecase.StudentUseCase;
import com.studentapp.domain.entity.Student;
import com.studentapp.presentation.mapper.StudentMapper;

import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

// Контроллер: принимает действия из GUI, вызывает use case в фоновом потоке
// и отдаёт интерфейсу DTO. В GUI нет ни SQL, ни бизнес-логики (SRP).
public class StudentController {
    private final StudentUseCase students;
    private final PaymentUseCase payments;
    private final ExportUseCase exporter;
    private final TaskRunner runner;

    public StudentController(StudentUseCase students, PaymentUseCase payments,
                             ExportUseCase exporter, TaskRunner runner) {
        this.students = students;
        this.payments = payments;
        this.exporter = exporter;
        this.runner = runner;
    }

    // Загрузка выполняется в отдельном потоке, чтобы окно не зависало
    public void load() {
        runner.execute(new LoadTask(students, payments));
    }

    public void add(StudentDto dto, Runnable onSuccess, Consumer<Exception> onError) {
        runner.run(() -> students.add(StudentMapper.toEntity(dto)), r -> onSuccess.run(), onError);
    }

    public void edit(StudentDto dto, Runnable onSuccess, Consumer<Exception> onError) {
        runner.run(() -> students.edit(StudentMapper.toEntity(dto)), r -> onSuccess.run(), onError);
    }

    public void delete(int id, Runnable onSuccess, Consumer<Exception> onError) {
        runner.run(() -> {
            students.delete(id);
            return null;
        }, r -> onSuccess.run(), onError);
    }

    public void promoteGroup(String group, Consumer<Integer> onSuccess, Consumer<Exception> onError) {
        runner.run(() -> students.promoteGroup(group), onSuccess, onError);
    }

    public void export(List<StudentDto> list, File file, IntConsumer onProgress, Consumer<String> onFinish) {
        exporter.export(list, file, onProgress, onFinish);
    }

    // ---------- Чтение данных для экранов ----------
    public List<StudentDto> search(String query, String group, SortStrategy strategy) {
        return StudentMapper.toDtoList(students.search(query, group, strategy));
    }

    public List<StudentDto> getAll() {
        return StudentMapper.toDtoList(students.getAll());
    }

    public StudentDto findById(int id) {
        Student s = students.findById(id);
        return s == null ? null : StudentMapper.toDto(s);
    }

    public Set<String> getGroups() { return students.getGroups(); }
    public Map<String, Integer> getCountByGroup() { return students.getCountByGroup(); }
    public Map<Integer, Integer> getCountByCourse() { return students.getCountByCourse(); }
    public double getPaidTotal() { return students.getPaidTotal(); }
    public int size() { return students.size(); }

    public void addObserver(StudentObserver observer) {
        students.addObserver(observer);
    }
}
