package library.model;

import java.sql.Date;

public class BorrowRecord extends BaseModel {

    private int bookId;
    private String bookTitle;
    private String username;
    private Date borrowDate;
    private Date dueDate;
    private Date returnDate;
    private String status;

    public BorrowRecord() {
        super();
    }

    public BorrowRecord(int id, int bookId, String bookTitle, String username,
            Date borrowDate, Date dueDate, Date returnDate, String status) {
        super(id);
        this.bookId = bookId;
        this.bookTitle = bookTitle;
        this.username = username;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.status = status;
    }

    @Override
    public String getDisplayName() {
        return username + " → " + bookTitle;
    }

    @Override
    public String validate() {
        if (bookId <= 0)
            return "A valid Book ID is required.";
        if (username == null || username.isBlank())
            return "Username is required.";
        if (bookTitle == null || bookTitle.isBlank())
            return "Book title is required.";
        if (borrowDate == null)
            return "Borrow date is required.";
        if (dueDate == null)
            return "Due date is required.";
        // A loan can't be due before it was even taken out.
        if (dueDate.before(borrowDate))
            return "Due date cannot be before borrow date.";
        if (status == null || status.isBlank())
            return "Status is required.";
        if (!status.equalsIgnoreCase("borrowed") &&
                !status.equalsIgnoreCase("returned") &&
                !status.equalsIgnoreCase("overdue"))
            return "Status must be 'borrowed', 'returned', or 'overdue'.";
        return ""; // valid
    }

    public boolean isReturned() {
        return "returned".equalsIgnoreCase(status);
    }

    // Computed independently of the stored "status" column: a returned book is
    // never overdue
    // regardless of date, and otherwise overdue is simply "today is past the due
    // date".
    public boolean isOverdue() {
        if (isReturned())
            return false;
        Date today = new Date(System.currentTimeMillis());
        return dueDate != null && today.after(dueDate);
    }

    // Getters & Setters
    public int getBookId() {
        return bookId;
    }

    public String getBookTitle() {
        return bookTitle;
    }

    public String getUsername() {
        return username;
    }

    public Date getBorrowDate() {
        return borrowDate;
    }

    public Date getDueDate() {
        return dueDate;
    }

    public Date getReturnDate() {
        return returnDate;
    }

    public String getStatus() {
        return status;
    }

    public void setBookId(int bookId) {
        this.bookId = bookId;
    }

    public void setBookTitle(String t) {
        this.bookTitle = t;
    }

    public void setUsername(String u) {
        this.username = u;
    }

    public void setBorrowDate(Date d) {
        this.borrowDate = d;
    }

    public void setDueDate(Date d) {
        this.dueDate = d;
    }

    public void setReturnDate(Date d) {
        this.returnDate = d;
    }

    public void setStatus(String s) {
        this.status = s;
    }

    @Override
    public String toString() {
        return String.format("BorrowRecord[id=%d, user=%s, book=%s, status=%s, due=%s]",
                getId(), username, bookTitle, status, dueDate);
    }
}