package library.db;

import library.model.BorrowRecord;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BorrowToDB {

     // Borrow a book for a user. Decrements available copies.
     // Returns empty string on success, error message on failure.
	
    public String borrowBook(int bookId, String username, Date dueDate) {
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) return "No database connection.";

        try {
            // Manual transaction: the availability check, duplicate-borrow check, insert, and
            // copy decrement must all succeed or all fail together — otherwise two users could
            // both pass the availability check and over-borrow the last copy of a book.
            conn.setAutoCommit(false);

            // Check available copies
            // FOR UPDATE locks this book's row until commit/rollback, so a concurrent borrow
            // request for the same book has to wait instead of reading a stale copies_available.
            String checkSql = "SELECT copies_available, title FROM books WHERE id = ? FOR UPDATE";
            try (PreparedStatement ps = conn.prepareStatement(checkSql)) {
                ps.setInt(1, bookId);
                ResultSet rs = ps.executeQuery();
                if (!rs.next())              { conn.rollback(); return "Book not found."; }
                if (rs.getInt("copies_available") < 1) {
                    conn.rollback();
                    return "No copies available for \"" + rs.getString("title") + "\".";
                }
            }

            // Check user hasn't already borrowed the same book and not returned it
            String dupSql = "SELECT id FROM borrow_records WHERE book_id=? AND username=? AND status='borrowed'";
            try (PreparedStatement ps = conn.prepareStatement(dupSql)) {
                ps.setInt(1, bookId); ps.setString(2, username);
                if (ps.executeQuery().next()) {
                    conn.rollback();
                    return "You already have this book borrowed.";
                }
            }

            // Insert borrow record
            String insertSql = "INSERT INTO borrow_records (book_id, username, borrow_date, due_date, status) " +
                               "VALUES (?, ?, CURDATE(), ?, 'borrowed')";
            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                ps.setInt(1, bookId); ps.setString(2, username); ps.setDate(3, dueDate);
                ps.executeUpdate();
            }

            // Decrement available copies
            String updSql = "UPDATE books SET copies_available = copies_available - 1 WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(updSql)) {
                ps.setInt(1, bookId);
                ps.executeUpdate();
            }

            // Only now do both writes become visible/permanent, and the row lock is released.
            conn.commit();
            return "";

        } catch (SQLException e) {
            // Undo any partial writes from this transaction if something failed mid-way.
            try { conn.rollback(); } catch (SQLException ignored) {}
            return "Borrow failed: " + e.getMessage();
        } finally {
            // Restore default auto-commit mode since this Connection is reused (singleton)
            // by other DAO calls that expect each statement to commit on its own.
            try { conn.setAutoCommit(true); } catch (SQLException ignored) {}
        }
    }


    // Return a borrowed book. Increments available copies.
    
    public String returnBook(int recordId) {
        Connection conn = DatabaseConnection.getConnection();
        if (conn == null) return "No database connection.";

        try {
            // Same all-or-nothing reasoning as borrowBook(): marking the record returned and
            // restoring the available copy count must happen as a single atomic operation.
            conn.setAutoCommit(false);

            // Get the book_id from the record
            // Filtering on status='borrowed' here doubles as a guard against returning the
            // same record twice — an already-returned record simply won't be found.
            String getSql = "SELECT book_id FROM borrow_records WHERE id = ? AND status = 'borrowed'";
            int bookId;
            try (PreparedStatement ps = conn.prepareStatement(getSql)) {
                ps.setInt(1, recordId);
                ResultSet rs = ps.executeQuery();
                if (!rs.next()) { conn.rollback(); return "Record not found or book already returned."; }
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
            try { conn.rollback(); } catch (SQLException ignored) {}
            return "Return failed: " + e.getMessage();
        } finally {
            try { conn.setAutoCommit(true); } catch (SQLException ignored) {}
        }
    }

    
    // Get all borrow records (admin) or records for a specific user.
    public List<BorrowRecord> getRecords(String usernameFilter) throws SQLException {
        List<BorrowRecord> list = new ArrayList<>();
        boolean adminAll = (usernameFilter == null || usernameFilter.isEmpty());

        // Status is recomputed on the fly with a CASE expression instead of trusting the stored
        // column, so a record shows as "overdue" the moment its due date passes even if the
        // syncOverdueStatuses() batch job hasn't run yet.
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
            if (!adminAll) ps.setString(1, usernameFilter);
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
                    rs.getString("status")
                );
                list.add(r);
            }
        }
        return list;
    }

    // Mark all overdue records (status update job).
    public void syncOverdueStatuses() {
        // Persists the "overdue" status for any record that's still flagged as 'borrowed' past
        // its due date, so reports relying on the stored status column (vs. the on-the-fly
        // CASE in getRecords) stay consistent.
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