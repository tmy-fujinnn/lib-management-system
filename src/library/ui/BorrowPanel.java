package library.ui;

import library.db.BookToDB;
import library.db.BorrowToDB;
import library.model.Book;
import library.model.BorrowRecord;
import library.model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class BorrowPanel extends JPanel {

    private final BorrowToDB borrowDAO = new BorrowToDB();
    private final BookToDB bookDAO = new BookToDB();
    private final User user;

    // Borrow section
    private JTextField bookSearchField;
    private JTable bookTable;
    private DefaultTableModel bookModel;
    private JSpinner dueDaysSpinner;

    // Records section
    private JTable recordTable;
    private DefaultTableModel recordModel;
    private JLabel statusLabel;

    private static final String[] BOOK_COLS = { "ID", "Title", "Author", "Genre", "Available" };
    private static final String[] RECORD_COLS = { "Rec. ID", "Book Title", "Borrower", "Borrowed", "Due Date",
            "Returned", "Status" };

    public BorrowPanel(User user) {
        this.user = user;
        setLayout(new BorderLayout(10, 10));
        setBackground(Theme.BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                buildBorrowSection(), buildRecordsSection());
        split.setDividerLocation(300);
        split.setResizeWeight(0.45);
        split.setBorder(null);
        split.setBackground(Theme.BG_DARK);

        add(split, BorderLayout.CENTER);

        // Bring overdue flags up to date before the records table is first populated.
        borrowDAO.syncOverdueStatuses();
        loadRecords();
    }

    // Search Books and Borrow
    private JPanel buildBorrowSection() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBackground(Theme.BG_DARK);

        // Search bar
        JPanel bar = new JPanel(new BorderLayout(8, 4));
        bar.setBackground(Theme.BG_DARK);

        JLabel heading = SetUIClass.heading("Borrow a Book");
        bookSearchField = SetUIClass.textField(24);
        JButton searchBtn = SetUIClass.primaryBtn("Search");
        JButton showAllBtn = SetUIClass.neutralBtn("Show All");

        searchBtn.addActionListener(e -> searchBooks());
        showAllBtn.addActionListener(e -> loadAllBooks());
        bookSearchField.addActionListener(e -> searchBooks());

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        controls.setBackground(Theme.BG_DARK);
        controls.add(bookSearchField);
        controls.add(searchBtn);
        controls.add(showAllBtn);

        // Due days spinner
        JLabel dueLabel = SetUIClass.label("  Loan period (days):");
        // Bounds the loan period to a sane 1-90 day range, defaulting to a 14-day
        // checkout.
        SpinnerNumberModel spinModel = new SpinnerNumberModel(14, 1, 90, 1);
        dueDaysSpinner = new JSpinner(spinModel);
        dueDaysSpinner.setFont(Theme.FONT_BODY);
        dueDaysSpinner.setPreferredSize(new Dimension(70, 32));
        controls.add(dueLabel);
        controls.add(dueDaysSpinner);

        bar.add(heading, BorderLayout.NORTH);
        bar.add(controls, BorderLayout.CENTER);
        p.add(bar, BorderLayout.NORTH);

        // Book table
        bookModel = new DefaultTableModel(BOOK_COLS, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        bookTable = new JTable(bookModel);
        SetUIClass.styleTable(bookTable);
        bookTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        int[] bw = { 40, 240, 150, 100, 70 };
        for (int i = 0; i < bw.length; i++)
            bookTable.getColumnModel().getColumn(i).setPreferredWidth(bw[i]);

        p.add(SetUIClass.scrollPane(bookTable), BorderLayout.CENTER);

        JButton borrowBtn = SetUIClass.successBtn("Borrow Selected Book");
        borrowBtn.addActionListener(e -> doBorrow());
        p.add(borrowBtn, BorderLayout.SOUTH);

        loadAllBooks();
        return p;
    }

    // Borrow Records Display
    private JPanel buildRecordsSection() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBackground(Theme.BG_DARK);

        // Admins see every borrower's records; regular members only see their own.
        JLabel heading = SetUIClass.heading(
                user.isAdmin() ? "All Borrow Records" : "My Borrow Records");
        p.add(heading, BorderLayout.NORTH);

        recordModel = new DefaultTableModel(RECORD_COLS, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        recordTable = new JTable(recordModel);
        SetUIClass.styleTable(recordTable);
        recordTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Colour-code status column
        recordTable.getColumnModel().getColumn(6).setCellRenderer(
                new javax.swing.table.DefaultTableCellRenderer() {
                    @Override
                    public Component getTableCellRendererComponent(
                            JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                        super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                        String status = v == null ? "" : v.toString();
                        if (!sel) {
                            switch (status) {
                                case "borrowed":
                                    setForeground(Theme.ACCENT);
                                    break;
                                case "returned":
                                    setForeground(Theme.SUCCESS);
                                    break;
                                case "overdue":
                                    setForeground(Theme.DANGER);
                                    break;
                                default:
                                    setForeground(Theme.TEXT_MUTED);
                            }
                        }
                        setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                        return this;
                    }
                });

        int[] rw = { 65, 230, 100, 90, 90, 90, 80 };
        for (int i = 0; i < rw.length; i++)
            recordTable.getColumnModel().getColumn(i).setPreferredWidth(rw[i]);

        p.add(SetUIClass.scrollPane(recordTable), BorderLayout.CENTER);

        // Bottom bar
        JPanel bottom = new JPanel(new BorderLayout(10, 0));
        bottom.setBackground(Theme.BG_DARK);

        statusLabel = SetUIClass.label(" ");
        statusLabel.setFont(Theme.FONT_SMALL);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnRow.setBackground(Theme.BG_DARK);
        JButton returnBtn = SetUIClass.warningBtn("Return Selected Book");
        JButton refreshBtn = SetUIClass.primaryBtn("Refresh");
        returnBtn.addActionListener(e -> doReturn());
        refreshBtn.addActionListener(e -> {
            loadRecords();
            loadAllBooks();
        });
        btnRow.add(refreshBtn);
        btnRow.add(returnBtn);

        bottom.add(statusLabel, BorderLayout.CENTER);
        bottom.add(btnRow, BorderLayout.EAST);
        p.add(bottom, BorderLayout.SOUTH);

        return p;
    }

    // Data loaders
    private void loadAllBooks() {
        bookModel.setRowCount(0);
        try {
            for (Book b : bookDAO.getAllBooks())
                bookModel.addRow(new Object[] {
                        b.getId(), b.getTitle(), b.getAuthor(), b.getGenre(), b.getCopiesAvailable()
                });
        } catch (SQLException ex) {
            showStatus("Error loading books: " + ex.getMessage(), false);
        }
    }

    private void searchBooks() {
        String kw = bookSearchField.getText().trim();
        if (kw.isEmpty()) {
            loadAllBooks();
            return;
        }
        bookModel.setRowCount(0);
        try {
            for (Book b : bookDAO.searchBooks(kw))
                bookModel.addRow(new Object[] {
                        b.getId(), b.getTitle(), b.getAuthor(), b.getGenre(), b.getCopiesAvailable()
                });
        } catch (SQLException ex) {
            showStatus("Search error: " + ex.getMessage(), false);
        }
    }

    private void loadRecords() {
        recordModel.setRowCount(0);
        try {
            // null filter tells BorrowToDB to return records for all users (admin view).
            String filter = user.isAdmin() ? null : user.getUsername();
            for (BorrowRecord r : borrowDAO.getRecords(filter)) {
                recordModel.addRow(new Object[] {
                        r.getId(),
                        r.getBookTitle(),
                        r.getUsername(),
                        r.getBorrowDate(),
                        r.getDueDate(),
                        r.getReturnDate() != null ? r.getReturnDate() : "—",
                        r.getStatus()
                });
            }
        } catch (SQLException ex) {
            showStatus("Error loading records: " + ex.getMessage(), false);
        }
    }

    // Actions
    private void doBorrow() {
        int row = bookTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a book to borrow.", "No Selection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        int bookId = (int) bookModel.getValueAt(row, 0);
        String bookTitle = (String) bookModel.getValueAt(row, 1);
        int available = (int) bookModel.getValueAt(row, 4);

        // Quick client-side check using the last-loaded table data; the DAO still
        // re-checks
        // availability under a row lock, so this is just an early, friendlier
        // rejection.
        if (available < 1) {
            showStatus("No copies of \"" + bookTitle + "\" are currently available.", false);
            return;
        }

        int days = (int) dueDaysSpinner.getValue();
        Date due = Date.valueOf(LocalDate.now().plusDays(days));

        int confirm = JOptionPane.showConfirmDialog(this,
                "<html>Borrow <b>" + bookTitle + "</b>?<br>Due date: <b>" + due + "</b></html>",
                "Confirm Borrow", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION)
            return;

        String result = borrowDAO.borrowBook(bookId, user.getUsername(), due);
        if (result.isEmpty()) {
            showStatus("\"" + bookTitle + "\" borrowed. Due: " + due, true);
            loadAllBooks();
            loadRecords();
        } else {
            showStatus(result, false);
        }
    }

    private void doReturn() {
        int row = recordTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a borrow record to return.", "No Selection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        int recId = (int) recordModel.getValueAt(row, 0);
        String title = (String) recordModel.getValueAt(row, 1);
        String stat = (String) recordModel.getValueAt(row, 6);

        if ("returned".equals(stat)) {
            showStatus("This book has already been returned.", false);
            return;
        }
        // Non-admin users can only return their own records
        // Authorization check: a member can't return a book that was checked out by
        // someone
        // else, even though the row data is visible to them in the (filtered) table.
        if (!user.isAdmin()) {
            String recUser = (String) recordModel.getValueAt(row, 2);
            if (!recUser.equals(user.getUsername())) {
                showStatus("You can only return your own borrowed books.", false);
                return;
            }
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "<html>Return <b>" + title + "</b>?</html>",
                "Confirm Return", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION)
            return;

        String result = borrowDAO.returnBook(recId);
        if (result.isEmpty()) {
            showStatus(" \"" + title + "\" returned successfully.", true);
            loadAllBooks();
            loadRecords();
        } else {
            showStatus(result, false);
        }
    }

    private void showStatus(String msg, boolean ok) {
        statusLabel.setForeground(ok ? Theme.SUCCESS : Theme.DANGER);
        statusLabel.setText(msg);
    }
}