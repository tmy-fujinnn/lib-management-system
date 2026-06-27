package library.ui;

import library.db.BookToDB;
import library.model.User;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class ReportsPanel extends JPanel {

    private final BookToDB bookDAO = new BookToDB();
    private final User user;

    public ReportsPanel(User user) {
        this.user = user;
        setLayout(new BorderLayout(12, 12));
        setBackground(Theme.BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildContent(), BorderLayout.CENTER);
    }

    private JPanel buildHeader() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Theme.BG_DARK);
        JLabel heading = SetUIClass.heading("Library Reports & Summary");
        JLabel date = SetUIClass.label("Generated: " + new SimpleDateFormat("MMMM dd, yyyy  HH:mm").format(new Date()));
        p.add(heading, BorderLayout.WEST);
        p.add(date, BorderLayout.EAST);
        return p;
    }

    private JPanel buildContent() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Theme.BG_DARK);

        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.BOTH;
        gc.insets = new Insets(8, 8, 8, 8);
        gc.weightx = 1;

        // Row 0 – stat cards
        gc.gridy = 0;
        gc.weighty = 0;
        gc.gridx = 0;
        p.add(buildStatCards(), gc);

        // Row 1 – genre breakdown + top borrowed side by side
        gc.gridy = 1;
        gc.weighty = 1;
        gc.gridx = 0;
        p.add(buildTwoTables(), gc);

        return p;
    }

    // STAT CARDS
    private JPanel buildStatCards() {
        JPanel row = new JPanel(new GridLayout(1, 5, 12, 0));
        row.setBackground(Theme.BG_DARK);

        try {
            int totalBooks = bookDAO.getTotalBooks();
            int totalCopies = bookDAO.getTotalCopies();
            int totalAvailable = bookDAO.getTotalAvailable();
            int totalBorrowed = bookDAO.getTotalBorrowed();
            int overdue = bookDAO.getOverdueCount();

            row.add(statCard("", "Titles", String.valueOf(totalBooks), Theme.ACCENT));
            row.add(statCard("", "Total Copies", String.valueOf(totalCopies), new Color(129, 140, 248)));
            row.add(statCard("", "Available", String.valueOf(totalAvailable), Theme.SUCCESS));
            row.add(statCard("", "Borrowed", String.valueOf(totalBorrowed), Theme.WARNING));
            row.add(statCard("", "Overdue", String.valueOf(overdue), Theme.DANGER));
        } catch (SQLException ex) {
            row.add(new JLabel("Error loading stats: " + ex.getMessage()));
        }
        return row;
    }

    private JPanel statCard(String icon, String label, String value, Color accent) {
        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Theme.BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, accent),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)));

        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1;
        gc.gridx = 0;

        JLabel iconLabel = new JLabel(icon + "  " + label);
        iconLabel.setFont(Theme.FONT_SMALL);
        iconLabel.setForeground(Theme.TEXT_MUTED);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        valueLabel.setForeground(accent);

        gc.gridy = 0;
        card.add(iconLabel, gc);
        gc.gridy = 1;
        card.add(valueLabel, gc);
        return card;
    }

    // Tables
    private JPanel buildTwoTables() {
        JPanel p = new JPanel(new GridLayout(1, 2, 14, 0));
        p.setBackground(Theme.BG_DARK);
        p.add(buildGenreTable());
        p.add(buildTopBorrowedTable());
        return p;
    }

    private JPanel buildGenreTable() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBackground(Theme.BG_DARK);
        p.add(SetUIClass.heading("Books by Genre"), BorderLayout.NORTH);

        String[] cols = { "Genre", "Titles", "Total Copies" };
        DefaultTableModel m = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable t = new JTable(m);
        SetUIClass.styleTable(t);

        try {
            for (Object[] row : bookDAO.getGenreBreakdown())
                m.addRow(row);
        } catch (SQLException ex) {
            m.addRow(new Object[] { "Error", "-", ex.getMessage() });
        }

        p.add(SetUIClass.scrollPane(t), BorderLayout.CENTER);
        p.add(buildExportBtn(m, "genre_report"), BorderLayout.SOUTH);
        return p;
    }

    private JPanel buildTopBorrowedTable() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBackground(Theme.BG_DARK);
        p.add(SetUIClass.heading("Most Borrowed Books (Top 10)"), BorderLayout.NORTH);

        String[] cols = { "Title", "Author", "Times Borrowed" };
        DefaultTableModel m = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable t = new JTable(m);
        SetUIClass.styleTable(t);

        try {
            for (Object[] row : bookDAO.getTopBorrowed())
                m.addRow(row);
        } catch (SQLException ex) {
            m.addRow(new Object[] { "Error", "-", ex.getMessage() });
        }

        p.add(SetUIClass.scrollPane(t), BorderLayout.CENTER);
        p.add(buildExportBtn(m, "top_borrowed"), BorderLayout.SOUTH);
        return p;
    }

    // EXPORT TO CSV
    private JButton buildExportBtn(DefaultTableModel m, String filename) {
        JButton btn = SetUIClass.neutralBtn("Export CSV");
        btn.addActionListener(e -> exportCSV(m, filename));
        return btn;
    }

    private void exportCSV(DefaultTableModel m, String filename) {
        JFileChooser fc = new JFileChooser();
        // Suggested filename includes a timestamp so repeated exports don't silently
        // overwrite each other by default.
        fc.setSelectedFile(new java.io.File(filename + "_" +
                new SimpleDateFormat("yyyyMMdd_HHmm").format(new Date()) + ".csv"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION)
            return;

        try (java.io.PrintWriter pw = new java.io.PrintWriter(fc.getSelectedFile())) {
            // Header
            StringBuilder sb = new StringBuilder();
            for (int c = 0; c < m.getColumnCount(); c++) {
                if (c > 0)
                    sb.append(",");
                sb.append(quote(m.getColumnName(c)));
            }
            pw.println(sb);
            // Rows
            for (int r = 0; r < m.getRowCount(); r++) {
                sb = new StringBuilder();
                for (int c = 0; c < m.getColumnCount(); c++) {
                    if (c > 0)
                        sb.append(",");
                    Object v = m.getValueAt(r, c);
                    sb.append(v != null ? quote(v.toString()) : "");
                }
                pw.println(sb);
            }
            JOptionPane.showMessageDialog(this, "Exported to: " + fc.getSelectedFile().getName(),
                    "Export Successful", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Export failed: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Wraps a value in quotes and escapes any embedded quote as "" per standard CSV
    // rules,
    // so commas or quotes inside genre/title text don't break the column structure.
    private String quote(String s) {
        return "\"" + s.replace("\"", "\"\"") + "\"";
    }
}