package library.ui;

import library.model.Book;
import library.model.User;
import libraryConnector.db.BookToDB;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class ViewBooksPanel extends JPanel { // view books display upon login 

    private final BookToDB  bookDAO  = new BookToDB();
    private final User user;
    private JTable table;
    private DefaultTableModel model;
    private JLabel countLabel;

    private static final String[] COLUMNS = {
        "ID", "ISBN", "Title", "Author", "Genre", "Publisher", "Year", "Total", "Available", "Added By"
    };
    
    // create panel 
    public ViewBooksPanel(User user) {
        this.user = user;
        setLayout(new BorderLayout(10, 10));
        setBackground(Theme.BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        add(buildToolbar(), BorderLayout.NORTH);
        add(buildTable(),   BorderLayout.CENTER);

        loadData();
    }

    private JPanel buildToolbar() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Theme.BG_DARK);

        countLabel = SetUIClass.label("Loading…");
        countLabel.setFont(Theme.FONT_BODY);
        p.add(countLabel, BorderLayout.WEST);

        JButton refresh = SetUIClass.primaryBtn("Refresh");
        refresh.addActionListener(e -> loadData());
        p.add(refresh, BorderLayout.EAST);
        return p;
    }
    
    // create table
    private JScrollPane buildTable() {
        model = new DefaultTableModel(COLUMNS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        SetUIClass.styleTable(table);

        // Column widths
        int[] widths = {40, 130, 200, 140, 90, 130, 55, 55, 70, 80};
        for (int i = 0; i < widths.length; i++)
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        return SetUIClass.scrollPane(table);
    }
    
    // load data
    private void loadData() {
        model.setRowCount(0);
        try {
            List<Book> books = bookDAO.getAllBooks();
            for (Book b : books) {
                model.addRow(new Object[]{
                    b.getId(), b.getIsbn(), b.getTitle(), b.getAuthor(),
                    b.getGenre(), b.getPublisher(), b.getYearPublished(),
                    b.getCopiesTotal(), b.getCopiesAvailable(), b.getAddedBy()
                });
            }
            countLabel.setText("Total records: " + books.size());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading books: " + ex.getMessage(),
                "DB Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
