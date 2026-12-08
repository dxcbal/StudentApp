package com.studentapp.presentation.ui;

import com.studentapp.application.dto.StudentDto;
import com.studentapp.application.observer.StudentObserver;
import com.studentapp.application.sort.*;
import com.studentapp.presentation.controller.PaymentController;
import com.studentapp.presentation.controller.StudentController;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Главное окно (MainFrame): боковое меню, страницы «Студенты», «Оплаты», «Статистика», «Компоненты».
// Только интерфейс: все действия передаются контроллеру.
public class Dashboard extends JFrame implements StudentObserver {

    private static final String ALL_GROUPS = "Все группы";

    private final StudentController controller;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel content = new JPanel(cardLayout);
    private final Map<String, JButton> menuButtons = new LinkedHashMap<>();

    private final JTextField nameField = new JTextField(13);
    private final JTextField groupField = new JTextField(7);
    private final JTextField courseField = new JTextField(4);
    private final JTextField emailField = new JTextField(13);

    private final JTextField searchField = new JTextField(14);
    private final JComboBox<String> groupFilter = new JComboBox<>();
    private final JComboBox<String> sortBox = new JComboBox<>();
    private final Map<String, SortStrategy> sortStrategies = new LinkedHashMap<>();
    private boolean updatingFilter = false;

    private final JLabel statusLabel = new JLabel("Готово");
    private final JProgressBar progressBar = new JProgressBar(0, 100);

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"ID", "ФИО", "Группа", "Курс", "Email", "Оплачено, тг"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    public Dashboard(StudentController controller, PaymentController paymentController) {
        this.controller = controller;

        setTitle("Учёт студентов");
        setSize(1250, 720);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        StatsPanel statsPanel = new StatsPanel(controller);
        PaymentsPanel paymentsPanel = new PaymentsPanel(controller, paymentController);

        add(createSidebar(), BorderLayout.WEST);
        content.add(createStudentsPage(), "Студенты");
        content.add(paymentsPanel, "Оплаты");
        content.add(statsPanel, "Статистика");
        content.add(new ComponentsPanel(), "Компоненты");
        add(content, BorderLayout.CENTER);

        // Подписываемся на изменения данных (Observer)
        controller.addObserver(this);
        controller.addObserver(statsPanel);
        controller.addObserver(paymentsPanel);

        showPage("Студенты");
    }

    // ---------- Боковое меню ----------
    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        AppStyle.styleSidebar(sidebar);

        JLabel logo = new JLabel("  Dashboard");
        logo.setFont(AppStyle.FONT_TITLE);
        logo.setForeground(Color.WHITE);
        logo.setBorder(BorderFactory.createEmptyBorder(20, 10, 25, 10));
        sidebar.add(logo);

        for (String page : new String[]{"Студенты", "Оплаты", "Статистика", "Компоненты"}) {
            JButton btn = new JButton(page);
            AppStyle.styleSidebarButton(btn);
            btn.addActionListener(e -> showPage(page));
            menuButtons.put(page, btn);
            sidebar.add(btn);
        }
        return sidebar;
    }

    private void showPage(String name) {
        cardLayout.show(content, name);
        for (Map.Entry<String, JButton> entry : menuButtons.entrySet()) {
            AppStyle.setSidebarActive(entry.getValue(), entry.getKey().equals(name));
        }
    }

    // ---------- Страница студентов ----------
    private JPanel createStudentsPage() {
        JPanel page = new JPanel(new BorderLayout(0, 12));
        AppStyle.stylePage(page);

        JLabel title = new JLabel("Студенты");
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
        top.add(Box.createVerticalStrut(10));
        JPanel toolbar = createToolbar();
        toolbar.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(toolbar);

        AppStyle.styleTable(table);
        JScrollPane scroll = new JScrollPane(table);
        AppStyle.styleScrollPane(scroll);
        table.getSelectionModel().addListSelectionListener(e -> fillForm());

        page.add(top, BorderLayout.NORTH);
        page.add(scroll, BorderLayout.CENTER);
        page.add(createStatusBar(), BorderLayout.SOUTH);
        return page;
    }

    private JPanel createForm() {
        JPanel form = new JPanel(new GridLayout(2, 1, 0, 8));
        AppStyle.styleCard(form);

        JPanel fields = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        fields.setOpaque(false);
        addField(fields, "ФИО:", nameField);
        addField(fields, "Группа:", groupField);
        addField(fields, "Курс:", courseField);
        addField(fields, "Email:", emailField);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttons.setOpaque(false);
        JButton addBtn = new JButton("Добавить");
        JButton editBtn = new JButton("Изменить");
        JButton deleteBtn = new JButton("Удалить");
        JButton clearBtn = new JButton("Очистить");
        JButton refreshBtn = new JButton("Обновить из БД");
        JButton promoteBtn = new JButton("Перевести группу на курс выше");
        AppStyle.styleButton(addBtn);
        AppStyle.styleButton(editBtn);
        AppStyle.styleDangerButton(deleteBtn);
        AppStyle.styleButton(clearBtn);
        AppStyle.styleButton(refreshBtn);
        AppStyle.styleButton(promoteBtn);
        buttons.add(addBtn);
        buttons.add(editBtn);
        buttons.add(deleteBtn);
        buttons.add(clearBtn);
        buttons.add(refreshBtn);
        buttons.add(promoteBtn);

        // Обработчики только вызывают методы контроллера
        addBtn.addActionListener(e -> onAdd());
        editBtn.addActionListener(e -> onEdit());
        deleteBtn.addActionListener(e -> onDelete());
        clearBtn.addActionListener(e -> clearForm());
        refreshBtn.addActionListener(e -> controller.load());
        promoteBtn.addActionListener(e -> onPromote());

        form.add(fields);
        form.add(buttons);
        form.setMaximumSize(new Dimension(Integer.MAX_VALUE, form.getPreferredSize().height));
        return form;
    }

    private JPanel createToolbar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        AppStyle.styleCard(bar);

        addSortStrategy(new SortById());
        addSortStrategy(new SortByName());
        addSortStrategy(new SortByGroup());
        addSortStrategy(new SortByCourse());

        groupFilter.addItem(ALL_GROUPS);
        AppStyle.styleComboBox(groupFilter);
        AppStyle.styleComboBox(sortBox);

        JLabel searchLabel = new JLabel("Поиск:");
        JLabel groupLabel = new JLabel("Группа:");
        JLabel sortLabel = new JLabel("Сортировка:");
        AppStyle.styleLabel(searchLabel);
        AppStyle.styleLabel(groupLabel);
        AppStyle.styleLabel(sortLabel);
        AppStyle.styleTextField(searchField);

        JButton exportBtn = new JButton("Экспорт в CSV");
        AppStyle.styleButton(exportBtn);
        exportBtn.addActionListener(e -> onExport());

        bar.add(searchLabel);
        bar.add(searchField);
        bar.add(groupLabel);
        bar.add(groupFilter);
        bar.add(sortLabel);
        bar.add(sortBox);
        bar.add(exportBtn);

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { refreshTable(); }
            public void removeUpdate(DocumentEvent e) { refreshTable(); }
            public void changedUpdate(DocumentEvent e) { refreshTable(); }
        });
        groupFilter.addActionListener(e -> {
            if (!updatingFilter) refreshTable();
        });
        sortBox.addActionListener(e -> refreshTable());

        bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, bar.getPreferredSize().height));
        return bar;
    }

    private void addSortStrategy(SortStrategy strategy) {
        sortStrategies.put(strategy.getName(), strategy);
        sortBox.addItem(strategy.getName());
    }

    private JPanel createStatusBar() {
        JPanel bar = new JPanel(new BorderLayout(15, 0));
        AppStyle.styleCard(bar);
        AppStyle.styleLabel(statusLabel);
        AppStyle.styleProgressBar(progressBar);
        progressBar.setPreferredSize(new Dimension(250, 20));
        progressBar.setValue(0);
        bar.add(statusLabel, BorderLayout.CENTER);
        bar.add(progressBar, BorderLayout.EAST);
        return bar;
    }

    private void addField(JPanel panel, String text, JTextField field) {
        JLabel label = new JLabel(text);
        AppStyle.styleLabel(label);
        AppStyle.styleTextField(field);
        panel.add(label);
        panel.add(field);
    }

    // ---------- Observer ----------
    @Override
    public void onStudentsChanged() {
        updateGroupFilter();
        refreshTable();
    }

    @Override
    public void onStatus(String message) {
        statusLabel.setText(message);
    }

    private void updateGroupFilter() {
        updatingFilter = true;
        Object selected = groupFilter.getSelectedItem();
        groupFilter.removeAllItems();
        groupFilter.addItem(ALL_GROUPS);
        for (String g : controller.getGroups()) {
            groupFilter.addItem(g);
        }
        groupFilter.setSelectedItem(selected != null ? selected : ALL_GROUPS);
        if (groupFilter.getSelectedIndex() == -1) {
            groupFilter.setSelectedIndex(0);
        }
        updatingFilter = false;
    }

    private String selectedGroup() {
        String group = (String) groupFilter.getSelectedItem();
        return ALL_GROUPS.equals(group) ? null : group;
    }

    private List<StudentDto> visibleStudents() {
        return controller.search(searchField.getText(), selectedGroup(),
                sortStrategies.get((String) sortBox.getSelectedItem()));
    }

    private void refreshTable() {
        int selectedId = table.getSelectedRow() == -1 ? -1 : (int) tableModel.getValueAt(table.getSelectedRow(), 0);
        tableModel.setRowCount(0);
        for (StudentDto s : visibleStudents()) {
            tableModel.addRow(new Object[]{s.id, s.name, s.groupName, s.course, s.email,
                    String.format("%,.0f", s.paidTotal)});
        }
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            if ((int) tableModel.getValueAt(i, 0) == selectedId) {
                table.setRowSelectionInterval(i, i);
            }
        }
    }

    // ---------- Обработчики кнопок ----------
    private void onAdd() {
        StudentDto s = readForm(0);
        if (s == null) return;
        controller.add(s, this::clearForm, this::showError);
    }

    private void onEdit() {
        int id = getSelectedId();
        if (id == -1) return;
        StudentDto s = readForm(id);
        if (s == null) return;
        controller.edit(s, () -> { }, this::showError);
    }

    private void onDelete() {
        int id = getSelectedId();
        if (id == -1) return;
        int answer = JOptionPane.showConfirmDialog(this,
                "Удалить выбранного студента вместе с его оплатами?",
                "Подтверждение", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) return;
        controller.delete(id, this::clearForm, this::showError);
    }

    private void onPromote() {
        String group = selectedGroup();
        if (group == null) {
            JOptionPane.showMessageDialog(this, "Выберите группу в фильтре «Группа»");
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this,
                "Перевести всю группу " + group + " на следующий курс?\n"
                        + "Это одна транзакция: либо переводятся все, либо никто.",
                "Перевод группы", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) return;
        controller.promoteGroup(group,
                count -> JOptionPane.showMessageDialog(this,
                        "COMMIT: группа " + group + " переведена, студентов: " + count),
                ex -> JOptionPane.showMessageDialog(this, PaymentController.messageOf(ex),
                        "Транзакция отменена", JOptionPane.WARNING_MESSAGE));
    }

    private void onExport() {
        List<StudentDto> visible = visibleStudents();
        if (visible.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Нет данных для экспорта");
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("students.csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        progressBar.setValue(0);
        statusLabel.setText("Экспорт...");
        controller.export(visible, chooser.getSelectedFile(),
                percent -> progressBar.setValue(percent),
                message -> {
                    statusLabel.setText(message);
                    JOptionPane.showMessageDialog(this, message);
                });
    }

    private int getSelectedId() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Выберите студента в таблице");
            return -1;
        }
        return (int) tableModel.getValueAt(row, 0);
    }

    private StudentDto readForm(int id) {
        int course;
        try {
            course = Integer.parseInt(courseField.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Курс должен быть числом");
            return null;
        }
        return new StudentDto(id, nameField.getText().trim(), groupField.getText().trim(),
                course, emailField.getText().trim(), 0);
    }

    private void fillForm() {
        int row = table.getSelectedRow();
        if (row == -1) return;
        StudentDto s = controller.findById((int) tableModel.getValueAt(row, 0));
        if (s == null) return;
        nameField.setText(s.name);
        groupField.setText(s.groupName);
        courseField.setText(String.valueOf(s.course));
        emailField.setText(s.email);
    }

    private void clearForm() {
        nameField.setText("");
        groupField.setText("");
        courseField.setText("");
        emailField.setText("");
        table.clearSelection();
    }

    private void showError(Exception ex) {
        JOptionPane.showMessageDialog(this, PaymentController.messageOf(ex),
                "Ошибка", JOptionPane.ERROR_MESSAGE);
    }
}
