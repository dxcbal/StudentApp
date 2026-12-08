package task;

import model.Student;

import javax.swing.*;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

// Фоновый экспорт списка студентов в CSV (Runnable)
public class ExportTask implements Runnable {
    private final List<Student> students;
    private final File file;
    private final IntConsumer onProgress;
    private final Consumer<String> onFinish;

    public ExportTask(List<Student> students, File file, IntConsumer onProgress, Consumer<String> onFinish) {
        this.students = students;
        this.file = file;
        this.onProgress = onProgress;
        this.onFinish = onFinish;
    }

    @Override
    public void run() {
        try (PrintWriter out = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(file), StandardCharsets.UTF_8))) {
            out.print('﻿'); // чтобы Excel правильно показал русский текст
            out.println("ID;ФИО;Группа;Курс;Email");
            int total = students.size();
            for (int i = 0; i < total; i++) {
                Student s = students.get(i);
                out.println(s.getId() + ";" + s.getName() + ";" + s.getGroupName()
                        + ";" + s.getCourse() + ";" + s.getEmail());
                int percent = (i + 1) * 100 / total;
                SwingUtilities.invokeLater(() -> onProgress.accept(percent));
                Thread.sleep(100); // имитация долгой операции, чтобы был виден прогресс
            }
            SwingUtilities.invokeLater(() -> onFinish.accept("Экспортировано " + total + " записей в " + file.getName()));
        } catch (Exception e) {
            SwingUtilities.invokeLater(() -> onFinish.accept("Ошибка экспорта: " + e.getMessage()));
        }
    }
}
