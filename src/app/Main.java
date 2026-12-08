package app;

import db.DAO;
import db.DBConnection;
import db.StudentRepository;
import service.Controller;
import service.StudentService;
import ui.Dashboard;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                DBConnection.getInstance().init();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null,
                        "Не удалось подключиться к MySQL:\n" + e.getMessage()
                                + "\n\nПроверь файл db.properties",
                        "Ошибка БД", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Собираем зависимости в одном месте (DIP)
            StudentRepository repository = new DAO();
            StudentService service = new StudentService();
            Controller controller = new Controller(repository, service);

            Dashboard dashboard = new Dashboard(controller, service);
            dashboard.setVisible(true);
            controller.load();
        });
    }
}
