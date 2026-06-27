package library.db;

import library.model.Book;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// Data Access Object for Book entities.
// Implements CRUDRepository demonstrating Abstraction and Polymorphism.

public class BookToDB implements BookOperations<Book> {

    // ADD 
    public String addBook(Book book) {
        String sql = "INSERT INTO books (isbn, title, author, genre, publisher, " +
                     "year_published, copies_total, copies_available, added_by) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, book.getIsbn().trim());
            ps.setString(2, book.getTitle().trim());
            ps.setString(3, book.getAuthor().trim());
            ps.setString(4, book.getGenre().trim());
            ps.setString(5, book.getPublisher().trim());
            ps.setInt   (6, book.getYearPublished());
            ps.setInt   (7, book.getCopiesTotal());
            ps.setInt   (8, book.getCopiesAvailable());
            ps.setString(9, book.getAddedBy());
            ps.executeUpdate();
            return "";
        } catch (SQLIntegrityConstraintViolationException e) {
            // Relies on a UNIQUE constraint on isbn in the DB schema rather than a pre-check query,
            // so this catch is the actual duplicate-ISBN guard.
            return "A book with this ISBN already exists.";
        } catch (SQLException e) {
            return "Error adding book: " + e.getMessage();
        }
    }

    // VIEW ALL 
    public List<Book> getAllBooks() throws SQLException {
        List<Book> list = new ArrayList<>();
        String sql = "SELECT * FROM books ORDER BY id";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    // SEARCH 
    public List<Book> searchBooks(String keyword) throws SQLException {
        List<Book> list = new ArrayList<>();
        // Single keyword matched against multiple columns via LIKE wildcards so a search box
        // can find a book by title, author, ISBN, or genre without separate search fields.
        String sql = "SELECT * FROM books WHERE " +
                     "title LIKE ? OR author LIKE ? OR isbn LIKE ? OR genre LIKE ? " +
                     "ORDER BY id";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String kw = "%" + keyword.trim() + "%";
            ps.setString(1, kw); ps.setString(2, kw);
            ps.setString(3, kw); ps.setString(4, kw);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    // UPDATE 
    public String updateBook(Book book) {
        String sql = "UPDATE books SET isbn=?, title=?, author=?, genre=?, publisher=?, " +
                     "year_published=?, copies_total=?, copies_available=? WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, book.getIsbn().trim());
            ps.setString(2, book.getTitle().trim());
            ps.setString(3, book.getAuthor().trim());
            ps.setString(4, book.getGenre().trim());
            ps.setString(5, book.getPublisher().trim());
            ps.setInt   (6, book.getYearPublished());
            ps.setInt   (7, book.getCopiesTotal());
            ps.setInt   (8, book.getCopiesAvailable());
            ps.setInt   (9, book.getId());
            ps.executeUpdate();
            return "";
        } catch (SQLIntegrityConstraintViolationException e) {
            // Same UNIQUE-constraint guard as addBook, but here it means the edited ISBN
            // now collides with a different existing book.
            return "ISBN conflict: another book has this ISBN.";
        } catch (SQLException e) {
            return "Error updating book: " + e.getMessage();
        }
    }

    // DELETE 
    public String deleteBook(int bookId) {
        String sql = "DELETE FROM books WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bookId);
            int rows = ps.executeUpdate();
            // executeUpdate() returning 0 means no row matched the id, so the caller is told
            // "not found" rather than silently treating it as a successful delete.
            return rows > 0 ? "" : "Book not found.";
        } catch (SQLException e) {
            return "Error deleting book: " + e.getMessage();
        }
    }

    // REPORT DATA 
    public int getTotalBooks() throws SQLException { return countQuery("SELECT COUNT(*) FROM books"); }
    public int getTotalCopies() throws SQLException { return countQuery("SELECT COALESCE(SUM(copies_total),0) FROM books"); }
    public int getTotalAvailable() throws SQLException { return countQuery("SELECT COALESCE(SUM(copies_available),0) FROM books"); }
    public int getTotalBorrowed() throws SQLException { return countQuery("SELECT COUNT(*) FROM borrow_records WHERE status='borrowed'"); }
    // Overdue is computed two ways combined: rows already flagged 'overdue' by the sync job,
    // plus rows still marked 'borrowed' whose due_date has already passed but haven't been
    // synced yet — keeps the count accurate even between sync runs.
    public int getOverdueCount() throws SQLException { return countQuery("SELECT COUNT(*) FROM borrow_records WHERE status='overdue' OR (status='borrowed' AND due_date < CURDATE())"); }

    // Genre breakdown: returns Object[][] for table model
    public Object[][] getGenreBreakdown() throws SQLException {
        String sql = "SELECT genre, COUNT(*) as cnt, SUM(copies_total) as total_copies " +
                     "FROM books GROUP BY genre ORDER BY cnt DESC";
        List<Object[]> rows = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next())
                rows.add(new Object[]{rs.getString("genre"), rs.getInt("cnt"), rs.getInt("total_copies")});
        }
        return rows.toArray(new Object[0][]);
    }

    // Top borrowed books 
    public Object[][] getTopBorrowed() throws SQLException {
        // LEFT JOIN (not INNER) so books with zero borrow_records still appear with a count of 0,
        // instead of being dropped from the ranking entirely.
        String sql = "SELECT b.title, b.author, COUNT(br.id) as times_borrowed " +
                     "FROM books b LEFT JOIN borrow_records br ON b.id = br.book_id " +
                     "GROUP BY b.id ORDER BY times_borrowed DESC LIMIT 10";
        List<Object[]> rows = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next())
                rows.add(new Object[]{rs.getString("title"), rs.getString("author"), rs.getInt("times_borrowed")});
        }
        return rows.toArray(new Object[0][]);
    }

    // HELPER 
    private int countQuery(String sql) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private Book mapRow(ResultSet rs) throws SQLException {
        return new Book(
            rs.getInt("id"),
            rs.getString("isbn"),
            rs.getString("title"),
            rs.getString("author"),
            rs.getString("genre"),
            rs.getString("publisher"),
            rs.getInt("year_published"),
            rs.getInt("copies_total"),
            rs.getInt("copies_available"),
            rs.getString("added_by")
        );
    }

    // CRUDRepository interface implementations (Polymorphism) 
    // These delegate to the named methods above, satisfying the interface contract.

    // CRUDRepository.add() 
    @Override
    public String add(Book book) { return addBook(book); }

    // CRUDRepository.getAll() 
    @Override
    public List<Book> getAll() throws SQLException { return getAllBooks(); }

    // CRUDRepository.search() 
    @Override
    public List<Book> search(String keyword) throws SQLException { return searchBooks(keyword); }

    // CRUDRepository.update() 
    @Override
    public String update(Book book) { return updateBook(book); }

    // CRUDRepository.delete() 
    @Override
    public String delete(int id) { return deleteBook(id); }
}