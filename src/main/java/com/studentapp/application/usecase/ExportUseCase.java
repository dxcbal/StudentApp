package com.studentapp.application.usecase;

import com.studentapp.application.dto.StudentDto;

import java.io.File;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

// Экспорт списка. Реализация (CSV-файл) находится в Infrastructure
public interface ExportUseCase {
    void export(List<StudentDto> students, File file, IntConsumer onProgress, Consumer<String> onFinish);
}
