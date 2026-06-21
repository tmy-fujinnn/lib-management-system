package library.ui;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.event.*;

/** Factory for consistently themed UI components. */
public class UIFactory {

    // ── LABELS ────────────────────────────────────────────────────────────────
    public static JLabel heading(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.FONT_HEADING);
        l.setForeground(Theme.TEXT_PRIMARY);
        return l;
    }

    public static JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.FONT_LABEL);
        l.setForeground(Theme.TEXT_MUTED);
        return l;
    }

    // ── TEXT FIELDS ───────────────────────────────────────────────────────────
    public static JTextField textField(int cols) {
        JTextField f = new JTextField(cols);
        styleField(f);
        return f;
    }

    public static JPasswordField passwordField(int cols) {
        JPasswordField f = new JPasswordField(cols);
        styleField(f);
        return f;
    }

    public static JTextArea textArea(int rows, int cols) {
        JTextArea a = new JTextArea(rows, cols);
        a.setFont(Theme.FONT_BODY);
        a.setBackground(Theme.BG_CARD);
        a.setForeground(Theme.TEXT_PRIMARY);
        a.setCaretColor(Theme.ACCENT);
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        a.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER, 1),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        return a;
    }

    private static void styleField(JTextComponent f) {
        f.setFont(Theme.FONT_BODY);
        f.setBackground(Theme.BG_CARD);
        f.setForeground(Theme.TEXT_PRIMARY);
        f.setCaretColor(Theme.ACCENT);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER, 1),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)));
    }

    // ── BUTTONS ───────────────────────────────────────────────────────────────
    public static JButton button(String text, Color bg) {
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), Theme.CORNER_RADIUS, Theme.CORNER_RADIUS);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(Theme.FONT_BTN);
        b.setForeground(Color.WHITE);
        b.setBackground(bg);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setOpaque(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setMargin(new Insets(8, 18, 8, 18));

        Color hover = bg.darker();
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { b.setBackground(hover); }
            public void mouseExited (MouseEvent e) { b.setBackground(bg); }
        });
        return b;
    }

    public static JButton primaryBtn(String text)  { return button(text, Theme.ACCENT); }
    public static JButton successBtn(String text)  { return button(text, Theme.SUCCESS); }
    public static JButton dangerBtn(String text)   { return button(text, Theme.DANGER); }
    public static JButton warningBtn(String text)  { return button(text, Theme.WARNING); }
    public static JButton neutralBtn(String text)  { return button(text, Theme.BG_CARD); }

    // ── PANELS ────────────────────────────────────────────────────────────────
    public static JPanel card() {
        JPanel p = new JPanel();
        p.setBackground(Theme.BG_CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER, 1),
            BorderFactory.createEmptyBorder(16, 20, 16, 20)));
        return p;
    }

    // ── TABLE ─────────────────────────────────────────────────────────────────
    public static void styleTable(JTable table) {
        table.setFont(Theme.FONT_BODY);
        table.setForeground(Theme.TEXT_PRIMARY);
        table.setBackground(Theme.BG_PANEL);
        table.setGridColor(Theme.BORDER);
        table.setRowHeight(28);
        table.setSelectionBackground(Theme.ACCENT.darker());
        table.setSelectionForeground(Color.WHITE);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        // Header
        JTableHeader header = table.getTableHeader();
        header.setFont(Theme.FONT_BTN);
        header.setBackground(Theme.TABLE_HEAD);
        header.setForeground(Theme.TEXT_PRIMARY);
        header.setReorderingAllowed(false);
        ((DefaultTableCellRenderer) header.getDefaultRenderer()).setHorizontalAlignment(JLabel.LEFT);

        // Alternating rows
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                setFont(Theme.FONT_BODY);
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                if (!sel) {
                    setBackground(row % 2 == 0 ? Theme.BG_PANEL : Theme.TABLE_ROW_ALT);
                    setForeground(Theme.TEXT_PRIMARY);
                }
                return this;
            }
        });
    }

    public static JScrollPane scrollPane(Component c) {
        JScrollPane sp = new JScrollPane(c);
        sp.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        sp.getViewport().setBackground(Theme.BG_PANEL);
        sp.getVerticalScrollBar().setBackground(Theme.BG_DARK);
        return sp;
    }

    // ── SEPARATOR ─────────────────────────────────────────────────────────────
    public static JSeparator separator() {
        JSeparator sep = new JSeparator();
        sep.setForeground(Theme.BORDER);
        sep.setBackground(Theme.BG_PANEL);
        return sep;
    }
}
