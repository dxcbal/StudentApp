package com.studentapp.presentation.ui;

import com.studentapp.application.dto.PaymentDto;
import com.studentapp.application.dto.StudentDto;
import com.studentapp.application.observer.StudentObserver;
import com.studentapp.presentation.controller.PaymentController;
import com.studentapp.presentation.controller.StudentController;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

// Страница «Оплаты»: код первого проекта (Strategy: карта / Kaspi / наличные) в интерфейсе,
// сохранение в БД транзакцией и демонстрация параллельных оплат в нескольких потоках
public class PaymentsPanel extends JPanel implements StudentObserver {

    private final StudentController students;
    private final PaymentController payments;

    private final JComboBox<StudentDto> studentBox = new JComboBox<>();
    private final JComboBox<String> purposeBox = new JComboBox<>(new String[]{
            "Обучение (семестр)", "Общежитие", "Абонемент в спортзал", "Учебники"});
    private final JTextField amountField = new JTextField("15000", 8);
    private final JComboBox<String> methodBox = new JComboBox<>();
    private final JLabel detailLabel = new JLabel();
    private final JTextField detailField = new JTextField(16);
    private final JLabel paidLabel = new JLabel(" ");

    private final DefaultTableModel historyModel = new DefaultTableModel(
            new String[]{"№", "Студент", "Назначение", "Сумма, тг", "Способ", "Дата"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public PaymentsPanel(StudentController students, PaymentController payments) {
        this.students = students;
        this.payments = payments;

        setLayout(new BorderLayout(0, 12));
        AppStyle.stylePage(this);

        JLabel title = new JLabel("Оплаты");
        AppStyle.styleTitle(title);

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setOpaque(false);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(title);
        top.add(Box.createVerticalStrut(10));
        JPanel form = createForm();
        form.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(form);

        JTable table = new JTable(historyModel);
        AppStyle.styleTable(table);
        JScrollPane scroll = new JScrollPane(table);
        AppStyle.styleScrollPane(scroll);

        add(top, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }

    private JPanel createForm() {
        JPanel form = new JPanel(new GridLayout(3, 1, 0, 8));
        AppStyle.styleCard(form);

        for (String m : payments.getMethodNames()) {
            methodBox.addItem(m);
        }
        purposeBox.setEditable(true);
        AppStyle.styleComboBox(studentBox);
        AppStyle.styleComboBox(purposeBox);
        AppStyle.styleComboBox(methodBox);
        AppStyle.styleTextField(amountField);
        AppStyle.styleTextField(detailField);
        AppStyle.styleLabel(detailLabel);
        AppStyle.styleLabel(paidLabel);
        studentBox.setPreferredSize(new Dimension(300, studentBox.getPreferredSize().height));

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        row1.setOpaque(false);
        row1.add(label("Студент:"));
        row1.add(studentBox);
        row1.add(label("Назначение:"));
        row1.add(purposeBox);
        row1.add(label("Сумма:"));
        row1.add(amountField);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        row2.setOpaque(false);
        row2.add(label("Способ оплаты:"));
        row2.add(methodBox);
        row2.add(detailLabel);
        row2.add(detailField);
        row2.add(paidLabel);

        JPanel row3 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        row3.setOpaque(false);
        JButton payBtn = new JButton("Оплатить");
        JButton demoBtn = new JButton("Демо: 5 параллельных оплат (потоки + ACID)");
        AppStyle.styleButton(payBtn);
        AppStyle.styleButton(demoBtn);
        row3.add(payBtn);
        row3.add(demoBtn);

        methodBox.addActionListener(e -> updateDetailField());
        studentBox.addActionListener(e -> updatePaidLabel());
        payBtn.addActionListener(e -> onPay());
        demoBtn.addActionListener(e -> onDemo());
        updateDetailField();

        form.add(row1);
        form.add(row2);
        form.add(row3);
        form.setMaximumSize(new Dimension(Integer.MAX_VALUE, form.getPreferredSize().height));
        return form;
    }

    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        AppStyle.styleLabel(l);
        return l;
    }

    // Подсказка и пример данных под выбранную стратегию
    private void updateDetailField() {
        String method = (String) methodBox.getSelectedItem();
        detailLabel.setText(payments.getHint(method));
        switch (method) {
            case "Банковская карта": detailField.setText("4400 1234 5678 1234"); break;
            case "Kaspi": detailField.setText("+7 701 123 45 67"); break;
            default: detailField.setText("20000");
        }
    }

    private void updatePaidLabel() {
        StudentDto s = (StudentDto) studentBox.getSelectedItem();
        paidLabel.setText(s == null ? " " : String.format("   Оплачено студентом: %,.0f тг", s.paidTotal));
    }

    private void onPay() {
        StudentDto s = (StudentDto) studentBox.getSelectedItem();
        if (s == null) {
            JOptionPane.showMessageDialog(this, "Нет студентов");
            return;
        }
        payments.pay(s.id, String.valueOf(purposeBox.getEditor().getItem()).trim(), amountField.getText(),
                (String) methodBox.getSelectedItem(), detailField.getText(),
                p -> JOptionPane.showMessageDialog(this,
                        "Оплата прошла и сохранена в БД (COMMIT)\n\n" + p.studentName + "\n"
                                + p.purpose + ": " + p.amount + " тг (" + p.method + ")"),
                ex -> JOptionPane.showMessageDialog(this,
                        PaymentController.messageOf(ex) + "\n\nВ базу ничего не записано.",
                        "Оплата не прошла", JOptionPane.WARNING_MESSAGE));
    }

    private void onDemo() {
        StudentDto s = (StudentDto) studentBox.getSelectedItem();
        if (s == null) return;
        payments.runParallelDemo(s.id, 5, 1000,
                report -> JOptionPane.showMessageDialog(this, report, "Потоки + ACID",
                        JOptionPane.INFORMATION_MESSAGE),
                ex -> JOptionPane.showMessageDialog(this, PaymentController.messageOf(ex),
                        "Ошибка", JOptionPane.ERROR_MESSAGE));
    }

    // ---------- Observer ----------
    @Override
    public void onStudentsChanged() {
        Object selected = studentBox.getSelectedItem();
        int selectedId = selected == null ? -1 : ((StudentDto) selected).id;
        studentBox.removeAllItems();
        for (StudentDto s : students.getAll()) {
            studentBox.addItem(s);
            if (s.id == selectedId) {
                studentBox.setSelectedItem(s);
            }
        }
        updatePaidLabel();

        historyModel.setRowCount(0);
        for (PaymentDto p : payments.getHistory()) {
            historyModel.addRow(new Object[]{p.id, p.studentName, p.purpose,
                    String.format("%,.0f", p.amount), p.method, p.createdAt});
        }
    }
}
