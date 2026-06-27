package library.ui;

import library.db.BookToDB;
import library.model.Book;
import library.model.User;
import library.util.Validator;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

public class AddBookPanel extends JPanel {

    private final BookToDB bookDAO = new BookToDB();
    private final User user;

    private JTextField isbnField, titleField, authorField, genreField,
            publisherField, yearField, copiesField;
    private JLabel statusLabel;

    public AddBookPanel(User user) {
        this.user = user;
        setLayout(new BorderLayout());
        setBackground(Theme.BG_DARK);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        add(buildForm(), BorderLayout.CENTER);
    }

    private JPanel buildForm() {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(Theme.BG_DARK);

        JPanel card = SetUIClass.card();
        card.setLayout(new GridBagLayout());

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(7, 8, 7, 8);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.anchor = GridBagConstraints.WEST;

        isbnField = SetUIClass.textField(25);
        titleField = SetUIClass.textField(25);
        authorField = SetUIClass.textField(25);
        genreField = SetUIClass.textField(25);
        publisherField = SetUIClass.textField(25);
        yearField = SetUIClass.textField(8);
        copiesField = SetUIClass.textField(8);
        copiesField.setText("1");

        // Heading
        JLabel heading = SetUIClass.heading("Add New Book");
        gc.gridx = 0;
        gc.gridy = 0;
        gc.gridwidth = 4;
        gc.insets = new Insets(4, 8, 16, 8);
        card.add(heading, gc);
        gc.gridwidth = 1;
        gc.insets = new Insets(7, 8, 7, 8);

        // Row 1: ISBN | Title
        addRow(card, gc, 1, "ISBN *", isbnField, "Title *", titleField);
        // Row 2: Author | Genre
        addRow(card, gc, 2, "Author *", authorField, "Genre", genreField);
        // Row 3: Publisher | Year
        addRow(card, gc, 3, "Publisher", publisherField, "Year Published *", yearField);
        // Row 4: Copies
        gc.gridx = 0;
        gc.gridy = 4;
        card.add(SetUIClass.label("Total Copies *"), gc);
        gc.gridx = 1;
        card.add(copiesField, gc);

        // Buttons
        JButton saveBtn = SetUIClass.successBtn("Save Book");
        JButton clearBtn = SetUIClass.neutralBtn("Clear");

        saveBtn.addActionListener(e -> doSave());
        clearBtn.addActionListener(e -> clearFields());

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnRow.setBackground(Theme.BG_CARD);
        btnRow.add(saveBtn);
        btnRow.add(clearBtn);

        gc.gridx = 0;
        gc.gridy = 5;
        gc.gridwidth = 4;
        gc.insets = new Insets(18, 8, 6, 8);
        card.add(btnRow, gc);

        statusLabel = new JLabel(" ");
        statusLabel.setFont(Theme.FONT_SMALL);
        statusLabel.setForeground(Theme.SUCCESS);
        gc.gridy = 6;
        gc.insets = new Insets(2, 12, 8, 8);
        card.add(statusLabel, gc);

        outer.add(card);
        return outer;
    }

    // Shared two-field-per-row layout helper so each call site doesn't repeat the
    // same
    // four GridBagConstraints assignments.
    private void addRow(JPanel card, GridBagConstraints gc,
            int row, String l1, JComponent f1, String l2, JComponent f2) {
        gc.gridy = row;
        gc.gridwidth = 1;
        gc.weightx = 0;
        gc.gridx = 0;
        card.add(SetUIClass.label(l1), gc);
        gc.gridx = 1;
        gc.weightx = 1;
        card.add(f1, gc);
        gc.gridx = 2;
        gc.weightx = 0;
        card.add(SetUIClass.label(l2), gc);
        gc.gridx = 3;
        gc.weightx = 1;
        card.add(f2, gc);
    }

    private void doSave() {
        // Validate
        // Run every field validator up front and bail on the first failure, rather than
        // hitting the database with data that's already known to be invalid.
        String[] errs = {
                Validator.validateISBN(isbnField.getText()),
                Validator.validateTitle(titleField.getText()),
                Validator.validateAuthor(authorField.getText()),
                Validator.validateYear(yearField.getText()),
                Validator.validateCopies(copiesField.getText())
        };
        for (String e : errs) {
            if (!e.isEmpty()) {
                showStatus(e, false);
                return;
            }
        }

        int copies = Integer.parseInt(copiesField.getText().trim());
        int year = Integer.parseInt(yearField.getText().trim());

        // A brand-new book starts with all copies available (copiesAvailable ==
        // copiesTotal)
        // since none of them have been borrowed yet.
        Book book = new Book(0,
                isbnField.getText().trim(),
                titleField.getText().trim(),
                authorField.getText().trim(),
                genreField.getText().trim(),
                publisherField.getText().trim(),
                year, copies, copies,
                user.getUsername());

        String result = bookDAO.addBook(book);
        if (result.isEmpty()) {
            showStatus("Book added successfully!", true);
            clearFields();
        } else {
            showStatus(result, false);
        }
    }

    private void clearFields() {
        isbnField.setText("");
        titleField.setText("");
        authorField.setText("");
        genreField.setText("");
        publisherField.setText("");
        yearField.setText("");
        copiesField.setText("1");
        statusLabel.setText(" ");
        isbnField.requestFocus();
    }

    private void showStatus(String msg, boolean ok) {
        statusLabel.setForeground(ok ? Theme.SUCCESS : Theme.DANGER);
        statusLabel.setText(msg);
    }
}