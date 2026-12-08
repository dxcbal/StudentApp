package com.studentapp;

import com.studentapp.application.task.TaskRunner;
import com.studentapp.application.usecase.ExportUseCase;
import com.studentapp.application.usecase.PaymentService;
import com.studentapp.application.usecase.PaymentUseCase;
import com.studentapp.application.usecase.StudentService;
import com.studentapp.application.usecase.StudentUseCase;
import com.studentapp.domain.repository.PaymentRepository;
import com.studentapp.domain.repository.StudentRepository;
import com.studentapp.infrastructure.datasource.DatabaseConfig;
import com.studentapp.infrastructure.datasource.TransactionManager;
import com.studentapp.infrastructure.export.CsvExportService;
import com.studentapp.infrastructure.repository.PaymentRepositoryImpl;
import com.studentapp.infrastructure.repository.StudentRepositoryImpl;
import com.studentapp.presentation.controller.PaymentController;
import com.studentapp.presentation.controller.StudentController;
import com.studentapp.presentation.ui.Dashboard;

import javax.swing.*;
import java.util.concurrent.Executor;

// Точка входа и «композиция»: здесь и только здесь создаются конкретные классы
// и связываются через интерфейсы (DIP). Остальной код знает только абстракции.
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            DatabaseConfig config = DatabaseConfig.getInstance();
            try {
                config.init();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null,
                        "Не удалось подключиться к MySQL:\n" + e.getMessage()
                                + "\n\nПроверь файл db.properties",
                        "Ошибка БД", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Поток GUI: всё, что меняет Swing, выполняется здесь
            Executor uiExecutor = SwingUtilities::invokeLater;
            TaskRunner runner = new TaskRunner(4, uiExecutor);

            // Infrastructure
            TransactionManager tx = new TransactionManager(config);
            StudentRepository studentRepository = new StudentRepositoryImpl(config, tx);
            PaymentRepository paymentRepository = new PaymentRepositoryImpl(config, tx);
            ExportUseCase exporter = new CsvExportService(runner, uiExecutor);

            // Application
            StudentUseCase studentService = new StudentService(studentRepository, uiExecutor);
            PaymentUseCase paymentService = new PaymentService(paymentRepository, studentService);

            // Interface Adapters
            StudentController studentController =
                    new StudentController(studentService, paymentService, exporter, runner);
            PaymentController paymentController =
                    new PaymentController(studentService, paymentService, runner);

            Dashboard dashboard = new Dashboard(studentController, paymentController);
            dashboard.setVisible(true);
            studentController.load();
        });
    }
}
