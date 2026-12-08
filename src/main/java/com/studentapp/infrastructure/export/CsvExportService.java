package com.studentapp.infrastructure.export;

import com.studentapp.application.dto.StudentDto;
import com.studentapp.application.task.TaskRunner;
import com.studentapp.application.usecase.ExportUseCase;

import java.io.File;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

// Экспорт в CSV: запускает ExportTask в фоновом потоке
public class CsvExportService implements ExportUseCase {
    private final TaskRunner runner;
    private final Executor uiExecutor;

    public CsvExportService(TaskRunner runner, Executor uiExecutor) {
        this.runner = runner;
        this.uiExecutor = uiExecutor;
    }

    @Override
    public void export(List<StudentDto> students, File file, IntConsumer onProgress, Consumer<String> onFinish) {
        runner.execute(new ExportTask(students, file, uiExecutor, onProgress, onFinish));
    }
}
