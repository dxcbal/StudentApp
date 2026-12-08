package com.studentapp.presentation.ui;

import com.studentapp.application.observer.StudentObserver;
import com.studentapp.presentation.controller.StudentController;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Map;

// Страница статистики — тоже наблюдатель, обновляется сама при изменении данных
public class StatsPanel extends JPanel implements StudentObserver {

    private final StudentController controller;

    private final JLabel totalValue = new JLabel("0");
    private final JLabel groupsValue = new JLabel("0");
    private final JLabel coursesValue = new JLabel("0");
    private final JLabel paidValue = new JLabel("0 тг");

    private final DefaultTableModel groupModel = new DefaultTableModel(new String[]{"Группа", "Студентов"}, 0);
    private final DefaultTableModel courseModel = new DefaultTableModel(new String[]{"Курс", "Студентов"}, 0);

    public StatsPanel(StudentController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(0, 15));
        AppStyle.stylePage(this);

        JLabel title = new JLabel("Статистика");
        AppStyle.styleTitle(title);
        add(title, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 15));
        center.setOpaque(false);

        JPanel cards = new JPanel(new GridLayout(1, 4, 15, 0));
        cards.setOpaque(false);
        cards.add(createCard("Всего студентов", totalValue));
        cards.add(createCard("Групп", groupsValue));
        cards.add(createCard("Курсов", coursesValue));
        cards.add(createCard("Оплачено всего", paidValue));
        center.add(cards, BorderLayout.NORTH);

        JPanel tables = new JPanel(new GridLayout(1, 2, 15, 0));
        tables.setOpaque(false);
        tables.add(createTable(groupModel));
        tables.add(createTable(courseModel));
        center.add(tables, BorderLayout.CENTER);

        add(center, BorderLayout.CENTER);
    }

    private JPanel createCard(String caption, JLabel value) {
        JPanel card = new JPanel(new BorderLayout(0, 5));
        AppStyle.styleCard(card);
        JLabel label = new JLabel(caption);
        label.setFont(AppStyle.FONT_TEXT);
        label.setForeground(AppStyle.TEXT_LIGHT);
        value.setFont(new Font("Segoe UI", Font.BOLD, 30));
        value.setForeground(AppStyle.PRIMARY);
        card.add(label, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        return card;
    }

    private JScrollPane createTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setEnabled(false);
        AppStyle.styleTable(table);
        JScrollPane scroll = new JScrollPane(table);
        AppStyle.styleScrollPane(scroll);
        return scroll;
    }

    @Override
    public void onStudentsChanged() {
        Map<String, Integer> byGroup = controller.getCountByGroup();
        Map<Integer, Integer> byCourse = controller.getCountByCourse();

        totalValue.setText(String.valueOf(controller.size()));
        groupsValue.setText(String.valueOf(controller.getGroups().size()));
        coursesValue.setText(String.valueOf(byCourse.size()));
        paidValue.setText(String.format("%,.0f тг", controller.getPaidTotal()));

        groupModel.setRowCount(0);
        for (Map.Entry<String, Integer> e : byGroup.entrySet()) {
            groupModel.addRow(new Object[]{e.getKey(), e.getValue()});
        }
        courseModel.setRowCount(0);
        for (Map.Entry<Integer, Integer> e : byCourse.entrySet()) {
            courseModel.addRow(new Object[]{e.getKey() + " курс", e.getValue()});
        }
    }
}
