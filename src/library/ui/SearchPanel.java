package library.ui;

import library.db.BookToDB;
import library.model.Book;
import library.model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class SearchPanel extends JPanel {

    private final BookToDB bookDAO = new BookToDB();
    private final User user;

    private JTextField searchField;
    private JTable table;
    private DefaultTableModel model;
    private JLabel resultLabel;

    private static final String[] COLUMNS = {
            "ID", "ISBN", "Title", "Author", "Genre", "Publisher", "Year", "Copies", "Available"
    };

    public SearchPanel(User user) {
        this.user = user;
        setLayout(new BorderLayout(10, 10));
        setBackground(Theme.BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        add(buildSearchBar(), BorderLayout.NORTH);
        add(buildTable(), BorderLayout.CENTER);

        loadAll();
    }

    private JPanel buildSearchBar() {
        searchField = SetUIClass.textField(30);

        JButton searchBtn = SetUIClass.primaryBtn("Search");
        JButton clearBtn = SetUIClass.neutralBtn("Clear");

        searchBtn.addActionListener(e -> doSearch());
        searchField.addActionListener(e -> doSearch());
        clearBtn.addActionListener(e -> {
            searchField.setText("");
            loadAll();
        });

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnPanel.setBackground(Theme.BG_DARK);
        btnPanel.add(searchBtn);
        btnPanel.add(clearBtn);

        JPanel bar = new JPanel(new BorderLayout(8, 0));
        bar.setBackground(Theme.BG_DARK);
        bar.add(searchField, BorderLayout.CENTER);
        bar.add(btnPanel, BorderLayout.EAST);

        resultLabel = SetUIClass.label(" ");
        resultLabel.setFont(Theme.FONT_SMALL);

        JPanel wrapper = new JPanel(new BorderLayout(0, 8));
        wrapper.setBackground(Theme.BG_DARK);
        wrapper.add(SetUIClass.heading("Search Books"), BorderLayout.NORTH);
        wrapper.add(bar, BorderLayout.CENTER);
        wrapper.add(resultLabel, BorderLayout.SOUTH);
        return wrapper;
    }

    private JScrollPane buildTable() {
        model = new DefaultTableModel(COLUMNS, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        table = new JTable(model);
        SetUIClass.styleTable(table);

        int[] widths = { 40, 130, 210, 140, 90, 130, 55, 60, 70 };
        for (int i = 0; i < widths.length; i++)
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        return SetUIClass.scrollPane(table);
    }

    private void loadAll() {
        model.setRowCount(0);
        try {
            List<Book> books = bookDAO.getAllBooks();
            for (Book b : books) {
                model.addRow(new Object[] {
                        b.getId(), b.getIsbn(), b.getTitle(), b.getAuthor(),
                        b.getGenre(), b.getPublisher(), b.getYearPublished(),
                        b.getCopiesTotal(), b.getCopiesAvailable()
                });
            }
            resultLabel.setText("Showing all " + books.size() + " book(s). Type a keyword to filter.");
            resultLabel.setForeground(Theme.TEXT_MUTED);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading books: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void doSearch() {
        String kw = searchField.getText().trim();
        // Empty search box just falls back to showing everything, rather than returning
        // zero results for a "search" that wasn't really a search.
        if (kw.isEmpty()) {
            loadAll();
            return;
        }
        model.setRowCount(0);
        try {
            List<Book> books = bookDAO.searchBooks(kw);
            for (Book b : books) {
                model.addRow(new Object[] {
                        b.getId(), b.getIsbn(), b.getTitle(), b.getAuthor(),
                        b.getGenre(), b.getPublisher(), b.getYearPublished(),
                        b.getCopiesTotal(), b.getCopiesAvailable()
                });
            }
            if (books.isEmpty()) {
                resultLabel.setText("No results found for: " + kw);
                resultLabel.setForeground(Theme.WARNING);
            } else {
                resultLabel.setText(books.size() + " result(s) found for: " + kw);
                resultLabel.setForeground(Theme.SUCCESS);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Search error: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}