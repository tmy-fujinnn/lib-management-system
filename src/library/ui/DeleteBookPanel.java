package library.ui;

import library.db.BookToDB;
import library.model.Book;
import library.model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class DeleteBookPanel extends JPanel {

    private final BookToDB bookDAO = new BookToDB();
    private final User user;

    private JTextField searchField;
    private JTable table;
    private DefaultTableModel model;
    private JLabel statusLabel;

    private static final String[] COLS = {
            "ID", "ISBN", "Title", "Author", "Genre", "Year", "Total Copies", "Available"
    };

    public DeleteBookPanel(User user) {
        this.user = user;
        setLayout(new BorderLayout(10, 10));
        setBackground(Theme.BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        add(buildTopBar(), BorderLayout.NORTH);
        add(buildTable(), BorderLayout.CENTER);
        add(buildBottom(), BorderLayout.SOUTH);

        loadAll();
    }

    private JPanel buildTopBar() {
        JPanel p = new JPanel(new BorderLayout(10, 6));
        p.setBackground(Theme.BG_DARK);

        JLabel heading = SetUIClass.heading("Delete Book");
        heading.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0));

        JPanel bar = new JPanel(new BorderLayout(8, 0));
        bar.setBackground(Theme.BG_DARK);
        searchField = SetUIClass.textField(25);
        JButton searchBtn = SetUIClass.primaryBtn("Search");
        JButton showAllBtn = SetUIClass.neutralBtn("Show All");
        searchBtn.addActionListener(e -> doSearch());
        showAllBtn.addActionListener(e -> {
            searchField.setText("");
            loadAll();
        });
        searchField.addActionListener(e -> doSearch());

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnPanel.setBackground(Theme.BG_DARK);
        btnPanel.add(searchBtn);
        btnPanel.add(showAllBtn);

        bar.add(searchField, BorderLayout.CENTER);
        bar.add(btnPanel, BorderLayout.EAST);

        p.add(heading, BorderLayout.NORTH);
        p.add(bar, BorderLayout.CENTER);
        return p;
    }

    private JScrollPane buildTable() {
        model = new DefaultTableModel(COLS, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        table = new JTable(model);
        SetUIClass.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        int[] widths = { 40, 130, 220, 140, 90, 55, 90, 80 };
        for (int i = 0; i < widths.length; i++)
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        return SetUIClass.scrollPane(table);
    }

    private JPanel buildBottom() {
        JPanel p = new JPanel(new BorderLayout(10, 0));
        p.setBackground(Theme.BG_DARK);
        p.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        statusLabel = new JLabel(" ");
        statusLabel.setFont(Theme.FONT_SMALL);
        statusLabel.setForeground(Theme.DANGER);

        JButton deleteBtn = SetUIClass.dangerBtn("Delete Selected Book");
        deleteBtn.addActionListener(e -> doDelete());

        // Warning notice
        JLabel warn = SetUIClass.label("Deletion is permanent and cannot be undone.");
        warn.setForeground(Theme.WARNING);
        warn.setFont(Theme.FONT_SMALL);

        JPanel left = new JPanel(new GridLayout(2, 1, 0, 2));
        left.setBackground(Theme.BG_DARK);
        left.add(warn);
        left.add(statusLabel);

        p.add(left, BorderLayout.CENTER);
        p.add(deleteBtn, BorderLayout.EAST);
        return p;
    }

    private void loadAll() {
        model.setRowCount(0);
        try {
            List<Book> books = bookDAO.getAllBooks();
            populate(books);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading books: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void doSearch() {
        String kw = searchField.getText().trim();
        if (kw.isEmpty()) {
            loadAll();
            return;
        }
        model.setRowCount(0);
        try {
            populate(bookDAO.searchBooks(kw));
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Search error: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void populate(List<Book> books) {
        model.setRowCount(0);
        for (Book b : books)
            model.addRow(new Object[] {
                    b.getId(), b.getIsbn(), b.getTitle(), b.getAuthor(),
                    b.getGenre(), b.getYearPublished(),
                    b.getCopiesTotal(), b.getCopiesAvailable()
            });
    }

    private void doDelete() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a book to delete.",
                    "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id = (int) model.getValueAt(row, 0);
        String title = (String) model.getValueAt(row, 2);

        int confirm = JOptionPane.showConfirmDialog(this,
                "<html>Are you sure you want to permanently delete:<br><b>" + title + "</b>?<br>" +
                        "<small>This action cannot be undone.</small></html>",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm != JOptionPane.YES_OPTION)
            return;

        // Double-confirm for admin safety
        // Second, harder-to-misclick gate: the admin must type the exact title rather
        // than
        // just clicking a button, which guards against an accidental delete on the
        // wrong row.
        String typed = JOptionPane.showInputDialog(this,
                "Type the book title to confirm deletion:", "Final Confirmation", JOptionPane.WARNING_MESSAGE);
        if (typed == null || !typed.trim().equalsIgnoreCase(title.trim())) {
            statusLabel.setText("Deletion cancelled — title did not match.");
            statusLabel.setForeground(Theme.WARNING);
            return;
        }

        String result = bookDAO.deleteBook(id);
        if (result.isEmpty()) {
            statusLabel.setText("\"" + title + "\" deleted successfully.");
            statusLabel.setForeground(Theme.SUCCESS);
            loadAll();
        } else {
            statusLabel.setText(result);
            statusLabel.setForeground(Theme.DANGER);
        }
    }
}