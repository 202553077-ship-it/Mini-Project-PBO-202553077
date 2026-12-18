package com.klinik.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * Utility class untuk tema warna, tipografi, dan komponen UI modern berbasis Java Swing.
 */
public final class Theme {

    public static final Color PRIMARY = new Color(15, 118, 110);        // Teal 700
    public static final Color PRIMARY_HOVER = new Color(17, 94, 89);    // Teal 800
    public static final Color PRIMARY_SOFT = new Color(204, 251, 241);  // Teal 100

    public static final Color SIDEBAR_BG = new Color(15, 23, 42);       // Slate 900
    public static final Color SIDEBAR_HOVER = new Color(30, 41, 59);    // Slate 800
    public static final Color SIDEBAR_TEXT = new Color(203, 213, 225);  // Slate 300

    public static final Color BG_MAIN = new Color(241, 245, 249);       // Slate 100
    public static final Color CARD_BG = Color.WHITE;
    public static final Color BORDER = new Color(226, 232, 240);        // Slate 200
    public static final Color INPUT_BORDER = new Color(203, 213, 225);  // Slate 300

    public static final Color TEXT_PRIMARY = new Color(15, 23, 42);     // Slate 900
    public static final Color TEXT_SECONDARY = new Color(71, 85, 105);  // Slate 600
    public static final Color TEXT_MUTED = new Color(100, 116, 139);    // Slate 500

    public static final Color SUCCESS = new Color(5, 150, 105);         // Emerald 600
    public static final Color INFO = new Color(2, 132, 199);            // Sky 600
    public static final Color WARNING = new Color(217, 119, 6);         // Amber 600
    public static final Color DANGER = new Color(220, 38, 38);          // Red 600
    public static final Color PURPLE = new Color(124, 58, 237);         // Violet 600
    public static final Color SECONDARY = new Color(100, 116, 139);     // Slate 500

    public static final Color TABLE_ALT_ROW = new Color(248, 250, 252);
    public static final Color TABLE_SELECT_BG = new Color(204, 251, 241);

    public static final Font FONT_TITLE = new Font("SansSerif", Font.BOLD, 22);
    public static final Font FONT_SUBTITLE = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_SECTION = new Font("SansSerif", Font.BOLD, 15);
    public static final Font FONT_LABEL = new Font("SansSerif", Font.BOLD, 12);
    public static final Font FONT_BODY = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_BUTTON = new Font("SansSerif", Font.BOLD, 12);
    public static final Font FONT_KPI = new Font("SansSerif", Font.BOLD, 24);

    private static final NumberFormat RUPIAH_FORMAT =
        NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));

    private Theme() {
    }

    public static String formatRupiah(BigDecimal amount) {
        if (amount == null) {
            return "Rp 0";
        }
        RUPIAH_FORMAT.setMaximumFractionDigits(0);
        return RUPIAH_FORMAT.format(amount);
    }

    public static JPanel createCardPanel() {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD_BG);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.setColor(BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.dispose();
            }
        };
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(16, 18, 16, 18));
        return panel;
    }

    public static JButton createButton(String text, Color bgColor) {
        Color hoverColor = bgColor.darker();
        JButton button = new JButton(text) {
            private boolean hovered = false;

            {
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        hovered = true;
                        repaint();
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        hovered = false;
                        repaint();
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color fill = isEnabled() ? (hovered ? hoverColor : bgColor) : BORDER;
                g2.setColor(fill);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        button.setFont(FONT_BUTTON);
        button.setForeground(Color.WHITE);
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(new EmptyBorder(9, 16, 9, 16));
        return button;
    }

    public static JTextField createTextField() {
        JTextField field = new JTextField();
        styleInput(field);
        field.setPreferredSize(new Dimension(200, 34));
        return field;
    }

    public static JTextArea createTextArea(int rows) {
        JTextArea area = new JTextArea(rows, 20);
        area.setFont(FONT_BODY);
        area.setForeground(TEXT_PRIMARY);
        area.setBackground(Color.WHITE);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(new EmptyBorder(6, 8, 6, 8));
        return area;
    }

    public static JScrollPane wrapTextArea(JTextArea area) {
        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(new LineBorder(INPUT_BORDER, 1, true));
        return scroll;
    }

    public static <T> JComboBox<T> styleComboBox(JComboBox<T> combo) {
        combo.setFont(FONT_BODY);
        combo.setForeground(TEXT_PRIMARY);
        combo.setBackground(Color.WHITE);
        combo.setPreferredSize(new Dimension(200, 34));
        return combo;
    }

    public static void styleInput(JComponent comp) {
        comp.setFont(FONT_BODY);
        comp.setForeground(TEXT_PRIMARY);
        comp.setBackground(Color.WHITE);
        comp.setBorder(new CompoundBorder(
            new LineBorder(INPUT_BORDER, 1, true),
            new EmptyBorder(5, 10, 5, 10)
        ));
    }

    public static JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_LABEL);
        label.setForeground(TEXT_SECONDARY);
        return label;
    }

    public static void styleTable(JTable table) {
        table.setFont(FONT_BODY);
        table.setForeground(TEXT_PRIMARY);
        table.setRowHeight(32);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(BORDER);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(TABLE_SELECT_BG);
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_LABEL);
        header.setPreferredSize(new Dimension(header.getWidth(), 36));
        header.setReorderingAllowed(false);
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                lbl.setBackground(new Color(248, 250, 252));
                lbl.setForeground(TEXT_SECONDARY);
                lbl.setFont(FONT_LABEL);
                lbl.setHorizontalAlignment(SwingConstants.LEFT);
                lbl.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 2, 0, BORDER),
                    new EmptyBorder(0, 10, 0, 10)
                ));
                lbl.setOpaque(true);
                return lbl;
            }
        });

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                Component comp = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    comp.setBackground(row % 2 == 0 ? Color.WHITE : TABLE_ALT_ROW);
                    comp.setForeground(TEXT_PRIMARY);
                } else {
                    comp.setBackground(TABLE_SELECT_BG);
                    comp.setForeground(TEXT_PRIMARY);
                }
                if (comp instanceof JLabel) {
                    ((JLabel) comp).setBorder(new EmptyBorder(0, 10, 0, 10));
                }
                return comp;
            }
        });
    }

    public static JScrollPane wrapTable(JTable table) {
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new LineBorder(BORDER, 1, true));
        scroll.getViewport().setBackground(Color.WHITE);
        return scroll;
    }
}
