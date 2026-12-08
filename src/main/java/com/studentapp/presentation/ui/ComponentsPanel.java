package com.studentapp.presentation.ui;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

// Страница с компонентами Swing, открывается через боковое меню
public class ComponentsPanel extends JPanel {

    private final JComboBox<String> facultyBox = new JComboBox<>(
            new String[]{"Информационные технологии", "Экономика", "Юриспруденция", "Дизайн"});
    private final JRadioButton fullTime = new JRadioButton("Очная", true);
    private final JRadioButton partTime = new JRadioButton("Заочная");
    private final JCheckBox javaBox = new JCheckBox("Java");
    private final JCheckBox pythonBox = new JCheckBox("Python");
    private final JCheckBox dbBox = new JCheckBox("Базы данных");
    private final JCheckBox webBox = new JCheckBox("Веб-разработка");
    private final JSpinner courseSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 4, 1));
    private final JTextArea commentArea = new JTextArea(8, 30);
    private final JProgressBar progressBar = new JProgressBar(0, 100);

    public ComponentsPanel() {
        setLayout(new BorderLayout(0, 15));
        AppStyle.stylePage(this);

        JLabel title = new JLabel("Компоненты Swing");
        AppStyle.styleTitle(title);
        add(title, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        AppStyle.styleTabbedPane(tabs);
        tabs.addTab("Анкета", createFormTab());
        tabs.addTab("Комментарий", createCommentTab());
        add(tabs, BorderLayout.CENTER);

        add(createBottom(), BorderLayout.SOUTH);

        addListeners();
        updateProgress();
    }

    private JPanel createFormTab() {
        JPanel panel = new JPanel(new GridBagLayout());
        AppStyle.styleCard(panel);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);
        c.anchor = GridBagConstraints.WEST;

        AppStyle.styleComboBox(facultyBox);
        addRow(panel, c, 0, "Факультет (JComboBox):", facultyBox);

        ButtonGroup group = new ButtonGroup();
        group.add(fullTime);
        group.add(partTime);
        AppStyle.styleRadioButton(fullTime);
        AppStyle.styleRadioButton(partTime);
        JPanel radios = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        radios.setOpaque(false);
        radios.add(fullTime);
        radios.add(partTime);
        addRow(panel, c, 1, "Форма обучения (JRadioButton):", radios);

        JPanel checks = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        checks.setOpaque(false);
        for (JCheckBox box : new JCheckBox[]{javaBox, pythonBox, dbBox, webBox}) {
            AppStyle.styleCheckBox(box);
            checks.add(box);
        }
        addRow(panel, c, 2, "Интересы (JCheckBox):", checks);

        AppStyle.styleSpinner(courseSpinner);
        addRow(panel, c, 3, "Курс (JSpinner):", courseSpinner);

        // Пустое место снизу, чтобы элементы были прижаты вверх
        c.gridy = 4;
        c.weighty = 1;
        panel.add(Box.createGlue(), c);
        return panel;
    }

    private void addRow(JPanel panel, GridBagConstraints c, int row, String text, JComponent comp) {
        JLabel label = new JLabel(text);
        AppStyle.styleLabel(label);
        c.gridx = 0;
        c.gridy = row;
        c.weightx = 0;
        panel.add(label, c);
        c.gridx = 1;
        c.weightx = 1;
        panel.add(comp, c);
    }

    private JPanel createCommentTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        AppStyle.styleCard(panel);
        JLabel label = new JLabel("Комментарий (JTextArea):");
        AppStyle.styleLabel(label);
        AppStyle.styleTextArea(commentArea);
        JScrollPane scroll = new JScrollPane(commentArea);
        AppStyle.styleScrollPane(scroll);
        panel.add(label, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createBottom() {
        JPanel bottom = new JPanel(new BorderLayout(15, 0));
        AppStyle.styleCard(bottom);

        JLabel label = new JLabel("Заполнение анкеты (JProgressBar):");
        AppStyle.styleLabel(label);
        AppStyle.styleProgressBar(progressBar);

        JButton submit = new JButton("Submit");
        AppStyle.styleButton(submit);
        submit.addActionListener(e -> onSubmit());

        bottom.add(label, BorderLayout.WEST);
        bottom.add(progressBar, BorderLayout.CENTER);
        bottom.add(submit, BorderLayout.EAST);
        return bottom;
    }

    private void addListeners() {
        javaBox.addActionListener(e -> updateProgress());
        pythonBox.addActionListener(e -> updateProgress());
        dbBox.addActionListener(e -> updateProgress());
        webBox.addActionListener(e -> updateProgress());
        commentArea.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { updateProgress(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { updateProgress(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { updateProgress(); }
        });
    }

    // Факультет, форма и курс выбраны всегда (50%), интересы +25%, комментарий +25%
    private void updateProgress() {
        int value = 50;
        if (!getInterests().isEmpty()) value += 25;
        if (!commentArea.getText().trim().isEmpty()) value += 25;
        progressBar.setValue(value);
    }

    private List<String> getInterests() {
        List<String> list = new ArrayList<>();
        if (javaBox.isSelected()) list.add("Java");
        if (pythonBox.isSelected()) list.add("Python");
        if (dbBox.isSelected()) list.add("Базы данных");
        if (webBox.isSelected()) list.add("Веб-разработка");
        return list;
    }

    private void onSubmit() {
        List<String> interests = getInterests();
        String comment = commentArea.getText().trim();

        String result = "Факультет: " + facultyBox.getSelectedItem()
                + "\nФорма обучения: " + (fullTime.isSelected() ? "Очная" : "Заочная")
                + "\nИнтересы: " + (interests.isEmpty() ? "не выбраны" : String.join(", ", interests))
                + "\nКурс: " + courseSpinner.getValue()
                + "\nКомментарий: " + (comment.isEmpty() ? "нет" : comment)
                + "\nЗаполнено: " + progressBar.getValue() + "%";

        JOptionPane.showMessageDialog(this, result, "Введённые данные", JOptionPane.INFORMATION_MESSAGE);
    }
}
