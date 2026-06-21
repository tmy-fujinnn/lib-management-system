package library.ui;

import library.db.BookDAO;
import library.model.Book;
import library.model.User;
import library.util.Validator;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class UpdateBookPanel extends JPanel {

    private final BookDAO bookDAO = new BookDAO();
    private final User user;

    // Search section
    private JTextField searchField;
    private JTable searchTable;
    private DefaultTableModel searchModel;

    // Edit section
    private JPanel editCard;
    private JTextField isbnField, titleField, authorField, genreField,
                       publisherField, yearField, totalField, availField;
    private JLabel statusLabel;
    private int selectedBookId = -1;

    private static final String[] COLS = {"ID", "ISBN", "Title", "Author", "Genre", "Year", "Total", "Avail."};

    public UpdateBookPanel(User user) {
        this.user = user;
        setLayout(new BorderLayout(10, 10));
        setBackground(Theme.BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
            buildSearchSection(), buildEditSection());
        split.setDividerLocation(260);
        split.setResizeWeight(0.4);
        split.setBorder(null);
        split.setBackground(Theme.BG_DARK);

        add(split, BorderLayout.CENTER);
    }

    // ── TOP: search & select ──────────────────────────────────────────────────
    private JPanel buildSearchSection() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBackground(Theme.BG_DARK);

        JPanel bar = new JPanel(new BorderLayout(8, 0));
        bar.setBackground(Theme.BG_DARK);
        searchField = UIFactory.textField(20);
        JButton btn = UIFactory.primaryBtn("Search");
        btn.addActionListener(e -> doSearch());
        searchField.addActionListener(e -> doSearch());
        bar.add(UIFactory.heading("1. Find the book to update"), BorderLayout.NORTH);
        bar.add(searchField, BorderLayout.CENTER);
        bar.add(btn, BorderLayout.EAST);
        p.add(bar, BorderLayout.NORTH);

        searchModel = new DefaultTableModel(COLS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        searchTable = new JTable(searchModel);
        UIFactory.styleTable(searchTable);
        searchTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JButton selectBtn = UIFactory.warningBtn("✏️  Load selected book into editor ↓");
        selectBtn.addActionListener(e -> loadSelectedBook());

        p.add(UIFactory.scrollPane(searchTable), BorderLayout.CENTER);
        p.add(selectBtn, BorderLayout.SOUTH);
        return p;
    }

    // ── BOTTOM: edit form ─────────────────────────────────────────────────────
    private JPanel buildEditSection() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(Theme.BG_DARK);

        editCard = UIFactory.card();
        editCard.setLayout(new GridBagLayout());

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 8, 6, 8);
        gc.fill   = GridBagConstraints.HORIZONTAL;
        gc.anchor = GridBagConstraints.WEST;

        isbnField      = UIFactory.textField(20);
        titleField     = UIFactory.textField(20);
        authorField    = UIFactory.textField(20);
        genreField     = UIFactory.textField(20);
        publisherField = UIFactory.textField(20);
        yearField      = UIFactory.textField(8);
        totalField     = UIFactory.textField(8);
        availField     = UIFactory.textField(8);

        JLabel heading = UIFactory.heading("2. Edit book details");
        gc.gridx = 0; gc.gridy = 0; gc.gridwidth = 4;
        gc.insets = new Insets(4, 8, 14, 8);
        editCard.add(heading, gc);
        gc.gridwidth = 1;
        gc.insets = new Insets(6, 8, 6, 8);

        addRow(editCard, gc, 1, "ISBN *",      isbnField,    "Title *",        titleField);
        addRow(editCard, gc, 2, "Author *",    authorField,  "Genre",          genreField);
        addRow(editCard, gc, 3, "Publisher",   publisherField,"Year *",        yearField);
        addRow(editCard, gc, 4, "Total Copies *", totalField,"Available Copies *", availField);

        JButton updateBtn = UIFactory.successBtn("💾  Save Changes");
        JButton resetBtn  = UIFactory.neutralBtn("Reset Fields");
        updateBtn.addActionListener(e -> doUpdate());
        resetBtn.addActionListener(e -> clearEdit());

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnRow.setBackground(Theme.BG_CARD);
        btnRow.add(updateBtn); btnRow.add(resetBtn);

        gc.gridx = 0; gc.gridy = 5; gc.gridwidth = 4;
        gc.insets = new Insets(14, 8, 4, 8);
        editCard.add(btnRow, gc);

        statusLabel = new JLabel(" ");
        statusLabel.setFont(Theme.FONT_SMALL);
        gc.gridy = 6; gc.insets = new Insets(2, 12, 6, 8);
        editCard.add(statusLabel, gc);

        outer.add(editCard, BorderLayout.NORTH);
        return outer;
    }

    private void addRow(JPanel p, GridBagConstraints gc,
                        int row, String l1, JComponent f1, String l2, JComponent f2) {
        gc.gridy = row; gc.gridwidth = 1;
        gc.gridx = 0; gc.weightx = 0; p.add(UIFactory.label(l1), gc);
        gc.gridx = 1; gc.weightx = 1; p.add(f1, gc);
        gc.gridx = 2; gc.weightx = 0; p.add(UIFactory.label(l2), gc);
        gc.gridx = 3; gc.weightx = 1; p.add(f2, gc);
    }

    private void doSearch() {
        String kw = searchField.getText().trim();
        searchModel.setRowCount(0);
        try {
            List<Book> books = kw.isEmpty() ? bookDAO.getAllBooks() : bookDAO.searchBooks(kw);
            for (Book b : books)
                searchModel.addRow(new Object[]{
                    b.getId(), b.getIsbn(), b.getTitle(), b.getAuthor(),
                    b.getGenre(), b.getYearPublished(), b.getCopiesTotal(), b.getCopiesAvailable()
                });
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadSelectedBook() {
        int row = searchTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a book from the table first.", "No Selection", JOptionPane.WARNING_MESSAGE); return; }
        selectedBookId = (int) searchModel.getValueAt(row, 0);
        isbnField.setText(searchModel.getValueAt(row, 1).toString());
        titleField.setText(searchModel.getValueAt(row, 2).toString());
        authorField.setText(searchModel.getValueAt(row, 3).toString());
        genreField.setText(searchModel.getValueAt(row, 4).toString());
        yearField.setText(searchModel.getValueAt(row, 5).toString());
        totalField.setText(searchModel.getValueAt(row, 6).toString());
        availField.setText(searchModel.getValueAt(row, 7).toString());
        statusLabel.setForeground(Theme.ACCENT);
        statusLabel.setText("Editing book ID " + selectedBookId + ". Make changes and click Save.");
    }

    private void doUpdate() {
        if (selectedBookId < 0) { JOptionPane.showMessageDialog(this, "Load a book first using the search above.", "No Book Loaded", JOptionPane.WARNING_MESSAGE); return; }

        String[] errs = {
            Validator.validateISBN(isbnField.getText()),
            Validator.validateTitle(titleField.getText()),
            Validator.validateAuthor(authorField.getText()),
            Validator.validateYear(yearField.getText()),
            Validator.validateCopies(totalField.getText()),
            Validator.validateCopies(availField.getText())
        };
        for (String e : errs) { if (!e.isEmpty()) { showStatus(e, false); return; } }

        int total = Integer.parseInt(totalField.getText().trim());
        int avail = Integer.parseInt(availField.getText().trim());
        if (avail > total) { showStatus("Available copies cannot exceed total copies.", false); return; }

        Book b = new Book(selectedBookId,
            isbnField.getText().trim(), titleField.getText().trim(),
            authorField.getText().trim(), genreField.getText().trim(),
            publisherField.getText().trim(),
            Integer.parseInt(yearField.getText().trim()),
            total, avail, user.getUsername());

        String result = bookDAO.updateBook(b);
        if (result.isEmpty()) {
            showStatus("✔  Book updated successfully!", true);
            doSearch();
        } else {
            showStatus(result, false);
        }
    }

    private void clearEdit() {
        isbnField.setText(""); titleField.setText(""); authorField.setText("");
        genreField.setText(""); publisherField.setText(""); yearField.setText("");
        totalField.setText(""); availField.setText("");
        selectedBookId = -1;
        statusLabel.setText(" ");
    }

    private void showStatus(String msg, boolean ok) {
        statusLabel.setForeground(ok ? Theme.SUCCESS : Theme.DANGER);
        statusLabel.setText(msg);
    }
}
