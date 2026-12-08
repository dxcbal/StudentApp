package com.studentapp.infrastructure.export;

import com.studentapp.application.dto.StudentDto;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

// Фоновый экспорт списка студентов в CSV (Runnable)
public class ExportTask implements Runnable {
    private final List<StudentDto> students;
    private final File file;
    private final Executor uiExecutor;
    private final IntConsumer onProgress;
    private final Consumer<String> onFinish;

    public ExportTask(List<StudentDto> students, File file, Executor uiExecutor,
                      IntConsumer onProgress, Consumer<String> onFinish) {
        this.students = students;
        this.file = file;
        this.uiExecutor = uiExecutor;
        this.onProgress = onProgress;
        this.onFinish = onFinish;
    }

    @Override
    public void run() {
        try (PrintWriter out = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(file), StandardCharsets.UTF_8))) {
            out.print('﻿'); // чтобы Excel правильно показал русский текст
            out.println("ID;ФИО;Группа;Курс;Email;Оплачено");
            int total = students.size();
            for (int i = 0; i < total; i++) {
                StudentDto s = students.get(i);
                out.println(s.id + ";" + s.name + ";" + s.groupName
                        + ";" + s.course + ";" + s.email + ";" + s.paidTotal);
                int percent = (i + 1) * 100 / total;
                uiExecutor.execute(() -> onProgress.accept(percent)); // GUI обновляем только в его потоке
                Thread.sleep(100); // имитация долгой операции, чтобы был виден прогресс
            }
            uiExecutor.execute(() -> onFinish.accept("Экспортировано " + total + " записей в " + file.getName()));
        } catch (Exception e) {
            uiExecutor.execute(() -> onFinish.accept("Ошибка экспорта: " + e.getMessage()));
        }
    }
}
