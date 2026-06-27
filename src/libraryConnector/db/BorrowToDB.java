package libraryConnector.db;

import library.model.BorrowRecord;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// Borrow a book for a user. Decrements available copies.
public class BorrowToDB {

    public String borrowBook(int bookId, String username, Date dueDate) {
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null)
            return "No database connection.";

        try {
            conn.setAutoCommit(false);

            // Check available copies
            String checkSql = "SELECT copies_available, title FROM books WHERE id = ? FOR UPDATE";
            try (PreparedStatement ps = conn.prepareStatement(checkSql)) {
                ps.setInt(1, bookId);
                ResultSet rs = ps.executeQuery();
                if (!rs.next()) {
                    conn.rollback();
                    return "Book not found.";
                }
                if (rs.getInt("copies_available") < 1) {
                    conn.rollback();
                    return "No copies available for \"" + rs.getString("title") + "\".";
                }
            }

            // Check user hasn't already borrowed the same book and not returned it
            String dupSql = "SELECT id FROM borrow_records WHERE book_id=? AND username=? AND status='borrowed'";
            try (PreparedStatement ps = conn.prepareStatement(dupSql)) {
                ps.setInt(1, bookId);
                ps.setString(2, username);
                if (ps.executeQuery().next()) {
                    conn.rollback();
                    return "You already have this book borrowed.";
                }
            }

            // Insert borrow record
            String insertSql = "INSERT INTO borrow_records (book_id, username, borrow_date, due_date, status) " +
                    "VALUES (?, ?, CURDATE(), ?, 'borrowed')";
            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                ps.setInt(1, bookId);
                ps.setString(2, username);
                ps.setDate(3, dueDate);
                ps.executeUpdate();
            }

            // Decrement available copies
            String updSql = "UPDATE books SET copies_available = copies_available - 1 WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(updSql)) {
                ps.setInt(1, bookId);
                ps.executeUpdate();
            }

            conn.commit();
            return "";

        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
            }
            return "Borrow failed: " + e.getMessage();
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException ignored) {
            }
        }
    }

    // Return a borrowed book. Increments available copies.

    public String returnBook(int recordId) {
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null)
            return "No database connection.";

        try {
            conn.setAutoCommit(false);

            // Get the book_id from the record
            String getSql = "SELECT book_id FROM borrow_records WHERE id = ? AND status = 'borrowed'";
            int bookId;
            try (PreparedStatement ps = conn.prepareStatement(getSql)) {
                ps.setInt(1, recordId);
                ResultSet rs = ps.executeQuery();
                if (!rs.next()) {
                    conn.rollback();
                    return "Record not found or book already returned.";
                }
                bookId = rs.getInt("book_id");
            }

            // Mark returned
            String retSql = "UPDATE borrow_records SET return_date=CURDATE(), status='returned' WHERE id=?";
            try (PreparedStatement ps = conn.prepareStatement(retSql)) {
                ps.setInt(1, recordId);
                ps.executeUpdate();
            }

            // Increment available copies
            String updSql = "UPDATE books SET copies_available = copies_available + 1 WHERE id=?";
            try (PreparedStatement ps = conn.prepareStatement(updSql)) {
                ps.setInt(1, bookId);
                ps.executeUpdate();
            }

            conn.commit();
            return "";

        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
            }
            return "Return failed: " + e.getMessage();
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException ignored) {
            }
        }
    }

    // Get all borrow records (admin) or records for a specific user.
    public List<BorrowRecord> getRecords(String usernameFilter) throws SQLException {
        List<BorrowRecord> list = new ArrayList<>();
        boolean adminAll = (usernameFilter == null || usernameFilter.isEmpty());

        String sql = "SELECT br.id, br.book_id, b.title, br.username, " +
                "br.borrow_date, br.due_date, br.return_date, " +
                "CASE WHEN br.status='borrowed' AND br.due_date < CURDATE() " +
                "     THEN 'overdue' ELSE br.status END AS status " +
                "FROM borrow_records br " +
                "JOIN books b ON br.book_id = b.id " +
                (adminAll ? "" : "WHERE br.username = ? ") +
                "ORDER BY br.borrow_date DESC";

        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            if (!adminAll)
                ps.setString(1, usernameFilter);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                BorrowRecord r = new BorrowRecord(
                        rs.getInt("id"),
                        rs.getInt("book_id"),
                        rs.getString("title"),
                        rs.getString("username"),
                        rs.getDate("borrow_date"),
                        rs.getDate("due_date"),
                        rs.getDate("return_date"),
                        rs.getString("status"));
                list.add(r);
            }
        }
        return list;
    }

    // Mark all overdue records
    public void syncOverdueStatuses() {
        String sql = "UPDATE borrow_records SET status='overdue' " +
                "WHERE status='borrowed' AND due_date < CURDATE()";
        try (Connection conn = DatabaseConnection.getConnection();
                Statement st = conn.createStatement()) {
            st.executeUpdate(sql);
        } catch (SQLException e) {
            System.err.println("Overdue sync error: " + e.getMessage());
        }
    }
}
