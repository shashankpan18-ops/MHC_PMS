package com.mhcpms.util;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;

public final class Theme {
    // Apollo Hospitals Inspired Color Palette
    public static final Color PRIMARY_TEAL = new Color(0x00, 0x7C, 0x9D);
    public static final Color PRIMARY_TEAL_DARK = new Color(0x00, 0x5B, 0x74);
    public static final Color PRIMARY_TEAL_LIGHT = new Color(0xE6, 0xF4, 0xF7);
    public static final Color ACCENT_GOLD = new Color(0xFD, 0xB9, 0x13);
    public static final Color ACCENT_GOLD_DARK = new Color(0xE0, 0x9F, 0x05);

    public static final Color BG_WHITE = Color.WHITE;
    public static final Color BG_SOFT_GRAY = new Color(0xF4, 0xF7, 0xF9);
    public static final Color TEXT_SLATE = new Color(0x1E, 0x29, 0x3B);
    public static final Color TEXT_MUTED = new Color(0x64, 0x74, 0x8B);
    public static final Color BORDER_LIGHT = new Color(0xCB, 0xD5, 0xE1);

    public static final Color STATUS_SUCCESS = new Color(0x15, 0x80, 0x3D);
    public static final Color STATUS_WARNING = new Color(0xB4, 0x53, 0x09);
    public static final Color STATUS_DANGER = new Color(0xB9, 0x1C, 0x1C);
    public static final Color DANGER_BG = new Color(0xFE, 0xE2, 0xE2);

    // Typography
    private static final String FONT_FAMILY = "Segoe UI";
    public static final Font FONT_HERO = new Font(FONT_FAMILY, Font.BOLD, 26);
    public static final Font FONT_TITLE = new Font(FONT_FAMILY, Font.BOLD, 20);
    public static final Font FONT_SUBTITLE = new Font(FONT_FAMILY, Font.BOLD, 15);
    public static final Font FONT_BODY = new Font(FONT_FAMILY, Font.PLAIN, 13);
    public static final Font FONT_BOLD = new Font(FONT_FAMILY, Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font(FONT_FAMILY, Font.PLAIN, 12);

    private Theme() {
    }

    public static Border createPaddedFieldBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_LIGHT, 1, true),
                BorderFactory.createEmptyBorder(7, 10, 7, 10)
        );
    }

    public static JTextField createTextField(int columns) {
        JTextField field = new JTextField(columns);
        field.setFont(FONT_BODY);
        field.setForeground(TEXT_SLATE);
        field.setBackground(BG_WHITE);
        field.setBorder(createPaddedFieldBorder());
        return field;
    }

    public static JPasswordField createPasswordField(int columns) {
        JPasswordField field = new JPasswordField(columns);
        field.setFont(FONT_BODY);
        field.setForeground(TEXT_SLATE);
        field.setBackground(BG_WHITE);
        field.setBorder(createPaddedFieldBorder());
        return field;
    }

    public static JTextArea createTextArea(int rows, int cols) {
        JTextArea area = new JTextArea(rows, cols);
        area.setFont(FONT_BODY);
        area.setForeground(TEXT_SLATE);
        area.setBackground(BG_WHITE);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        return area;
    }

    public static <T> JComboBox<T> createComboBox() {
        JComboBox<T> combo = new JComboBox<>();
        combo.setFont(FONT_BODY);
        combo.setForeground(TEXT_SLATE);
        combo.setBackground(BG_WHITE);
        return combo;
    }

    public static JButton createPrimaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BOLD);
        btn.setBackground(ACCENT_GOLD);
        btn.setForeground(TEXT_SLATE);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
        btn.setOpaque(true);
        return btn;
    }

    public static JButton createTealButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BOLD);
        btn.setBackground(PRIMARY_TEAL);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
        btn.setOpaque(true);
        return btn;
    }

    public static JButton createOutlineButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BOLD);
        btn.setBackground(BG_WHITE);
        btn.setForeground(PRIMARY_TEAL);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PRIMARY_TEAL, 1, true),
                BorderFactory.createEmptyBorder(8, 16, 8, 16)
        ));
        btn.setOpaque(true);
        return btn;
    }

    public static JButton createDangerButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BOLD);
        btn.setBackground(STATUS_DANGER);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        btn.setOpaque(true);
        return btn;
    }

    public static JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_BOLD);
        label.setForeground(TEXT_SLATE);
        return label;
    }

    public static JLabel createMutedLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_SMALL);
        label.setForeground(TEXT_MUTED);
        return label;
    }

    public static void styleTable(JTable table) {
        table.setFont(FONT_BODY);
        table.setForeground(TEXT_SLATE);
        table.setRowHeight(32);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(0xE2, 0xE8, 0xF0));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setSelectionBackground(PRIMARY_TEAL_LIGHT);
        table.setSelectionForeground(TEXT_SLATE);
        table.setIntercellSpacing(new Dimension(8, 0));

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_BOLD);
        header.setBackground(PRIMARY_TEAL);
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(header.getWidth(), 36));
        header.setReorderingAllowed(false);

        DefaultTableCellRenderer alternatingRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? BG_WHITE : BG_SOFT_GRAY);
                    c.setForeground(TEXT_SLATE);
                } else {
                    c.setBackground(PRIMARY_TEAL_LIGHT);
                    c.setForeground(PRIMARY_TEAL_DARK);
                }
                return c;
            }
        };
        table.setDefaultRenderer(Object.class, alternatingRenderer);
    }
}
