package library.model;

import java.sql.Date;

public class BorrowRecord extends BaseEntity {      // 1. Extend BaseEntity

    // 'id' REMOVED — inherited from BaseEntity
    private int    bookId;
    private String bookTitle;
    private String username;
    private Date   borrowDate;
    private Date   dueDate;
    private Date   returnDate;
    private String status;

    /** Default constructor */
    public BorrowRecord() {
        super();
    }

    /** Parameterized constructor — passes id up to BaseEntity */
    public BorrowRecord(int id, int bookId, String bookTitle, String username,
                        Date borrowDate, Date dueDate, Date returnDate, String status) {
        super(id);                                  // 2. Let BaseEntity manage id
        this.bookId     = bookId;
        this.bookTitle  = bookTitle;
        this.username   = username;
        this.borrowDate = borrowDate;
        this.dueDate    = dueDate;
        this.returnDate = returnDate;
        this.status     = status;
    }

    // -------------------------------------------------------------------------
    // Abstract method implementations (required by BaseEntity)
    // -------------------------------------------------------------------------

    /**
     * 3. MUST implement — describes this record in a human-readable way.
     */
    @Override
    public String getDisplayName() {
        return username + " → " + bookTitle;
    }

    /**
     * 4. MUST implement — validates required fields.
     * Returns "" if valid, or an error message if not.
     */
    @Override
    public String validate() {
        if (bookId <= 0)                            return "A valid Book ID is required.";
        if (username == null || username.isBlank()) return "Username is required.";
        if (bookTitle == null || bookTitle.isBlank()) return "Book title is required.";
        if (borrowDate == null)                     return "Borrow date is required.";
        if (dueDate == null)                        return "Due date is required.";
        if (dueDate.before(borrowDate))             return "Due date cannot be before borrow date.";
        if (status == null || status.isBlank())     return "Status is required.";
        if (!status.equalsIgnoreCase("borrowed") &&
            !status.equalsIgnoreCase("returned") &&
            !status.equalsIgnoreCase("overdue"))    return "Status must be 'borrowed', 'returned', or 'overdue'.";
        return "";  // valid
    }

    // -------------------------------------------------------------------------
    // Convenience method — business logic specific to BorrowRecord
    // -------------------------------------------------------------------------

    /** Returns true if the book has been returned. */
    public boolean isReturned() {
        return "returned".equalsIgnoreCase(status);
    }

    /** Returns true if the record is overdue (past due date and not returned). */
    public boolean isOverdue() {
        if (isReturned()) return false;
        Date today = new Date(System.currentTimeMillis());
        return dueDate != null && today.after(dueDate);
    }

    // -------------------------------------------------------------------------
    // Getters — getId() and setId() REMOVED (inherited from BaseEntity)
    // -------------------------------------------------------------------------
    public int    getBookId()      { return bookId; }
    public String getBookTitle()   { return bookTitle; }
    public String getUsername()    { return username; }
    public Date   getBorrowDate()  { return borrowDate; }
    public Date   getDueDate()     { return dueDate; }
    public Date   getReturnDate()  { return returnDate; }
    public String getStatus()      { return status; }

    // -------------------------------------------------------------------------
    // Setters
    // -------------------------------------------------------------------------
    public void setBookId(int bookId)             { this.bookId = bookId; }
    public void setBookTitle(String t)            { this.bookTitle = t; }
    public void setUsername(String u)             { this.username = u; }
    public void setBorrowDate(Date d)             { this.borrowDate = d; }
    public void setDueDate(Date d)                { this.dueDate = d; }
    public void setReturnDate(Date d)             { this.returnDate = d; }
    public void setStatus(String s)               { this.status = s; }

    // -------------------------------------------------------------------------
    // Optional: override toString() for cleaner output
    // -------------------------------------------------------------------------
    @Override
    public String toString() {
        return String.format("BorrowRecord[id=%d, user=%s, book=%s, status=%s, due=%s]",
                getId(), username, bookTitle, status, dueDate);
    }
}