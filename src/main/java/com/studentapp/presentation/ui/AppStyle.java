package com.studentapp.presentation.ui;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.JTableHeader;
import java.awt.*;

// Единое оформление всего приложения
public class AppStyle {

    // Цвета
    public static final Color BACKGROUND = new Color(244, 246, 250);
    public static final Color PRIMARY = new Color(52, 101, 235);
    public static final Color PRIMARY_DARK = new Color(38, 78, 190);
    public static final Color DANGER = new Color(220, 70, 70);
    public static final Color TEXT = new Color(33, 37, 41);
    public static final Color TEXT_LIGHT = new Color(120, 126, 140);
    public static final Color SIDEBAR = new Color(28, 35, 51);
    public static final Color SIDEBAR_HOVER = new Color(45, 55, 78);
    public static final Color CARD = Color.WHITE;
    public static final Color BORDER = new Color(222, 226, 233);

    // Шрифты
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.BOLD, 15);
    public static final Font FONT_TEXT = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 12);

    private static Border fieldBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(6, 8, 6, 8));
    }

    // Заголовки и подписи
    public static void styleTitle(JLabel label) {
        label.setFont(FONT_TITLE);
        label.setForeground(TEXT);
    }

    public static void styleLabel(JLabel label) {
        label.setFont(FONT_TEXT);
        label.setForeground(TEXT);
    }

    // Кнопки
    public static void styleButton(JButton button) {
        styleButton(button, PRIMARY);
    }

    public static void styleDangerButton(JButton button) {
        styleButton(button, DANGER);
    }

    private static void styleButton(JButton button, Color color) {
        button.setFont(FONT_TEXT);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
    }

    public static void styleSidebarButton(JButton button) {
        button.setFont(FONT_TEXT);
        button.setForeground(Color.WHITE);
        button.setBackground(SIDEBAR);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
    }

    public static void setSidebarActive(JButton button, boolean active) {
        button.setBackground(active ? SIDEBAR_HOVER : SIDEBAR);
    }

    // Панели
    public static void styleSidebar(JPanel panel) {
        panel.setBackground(SIDEBAR);
        panel.setPreferredSize(new Dimension(200, 0));
    }

    public static void stylePage(JPanel panel) {
        panel.setBackground(BACKGROUND);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
    }

    public static void styleCard(JPanel panel) {
        panel.setBackground(CARD);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)));
    }

    // Таблица
    public static void styleTable(JTable table) {
        table.setFont(FONT_TEXT);
        table.setForeground(TEXT);
        table.setRowHeight(30);
        table.setGridColor(BORDER);
        table.setShowVerticalLines(false);
        table.setSelectionBackground(new Color(220, 230, 252));
        table.setSelectionForeground(TEXT);
        styleTableHeader(table.getTableHeader());
    }

    public static void styleTableHeader(JTableHeader header) {
        header.setFont(FONT_SUBTITLE);
        header.setBackground(PRIMARY);
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(0, 34));
        header.setReorderingAllowed(false);
    }

    // Поля ввода
    public static void styleTextField(JTextField field) {
        field.setFont(FONT_TEXT);
        field.setForeground(TEXT);
        field.setBorder(fieldBorder());
    }

    public static void styleComboBox(JComboBox<?> comboBox) {
        comboBox.setFont(FONT_TEXT);
        comboBox.setBackground(Color.WHITE);
        comboBox.setForeground(TEXT);
    }

    public static void styleCheckBox(JCheckBox checkBox) {
        checkBox.setFont(FONT_TEXT);
        checkBox.setForeground(TEXT);
        checkBox.setOpaque(false);
        checkBox.setFocusPainted(false);
    }

    public static void styleRadioButton(JRadioButton radio) {
        radio.setFont(FONT_TEXT);
        radio.setForeground(TEXT);
        radio.setOpaque(false);
        radio.setFocusPainted(false);
    }

    public static void styleSpinner(JSpinner spinner) {
        spinner.setFont(FONT_TEXT);
        spinner.setBorder(BorderFactory.createLineBorder(BORDER));
        spinner.setPreferredSize(new Dimension(80, 30));
        JComponent editor = spinner.getEditor();
        if (editor instanceof JSpinner.DefaultEditor) {
            ((JSpinner.DefaultEditor) editor).getTextField().setFont(FONT_TEXT);
        }
    }

    public static void styleTextArea(JTextArea area) {
        area.setFont(FONT_TEXT);
        area.setForeground(TEXT);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
    }

    public static void styleProgressBar(JProgressBar bar) {
        bar.setFont(FONT_SMALL);
        bar.setForeground(PRIMARY);
        bar.setBackground(BORDER);
        bar.setBorderPainted(false);
        bar.setStringPainted(true);
        bar.setPreferredSize(new Dimension(0, 22));
    }

    // Вкладки и прокрутка
    public static void styleTabbedPane(JTabbedPane tabs) {
        tabs.setFont(FONT_SUBTITLE);
        tabs.setBackground(CARD);
        tabs.setForeground(TEXT);
    }

    public static void styleScrollPane(JScrollPane scroll) {
        scroll.setBorder(BorderFactory.createLineBorder(BORDER));
        scroll.getViewport().setBackground(CARD);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
    }
}
