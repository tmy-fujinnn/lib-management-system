package library.model;

public class Book extends BaseModel { // used to hold book records

    // inherits from BaseEntity
    private String isbn;
    private String title;
    private String author;
    private String genre;
    private String publisher;
    private int yearPublished;
    private int copiesTotal;
    private int copiesAvailable;
    private String addedBy;

    public Book() {
        super(); // Call parent default constructor
    }

    // constructor passes to BaseModel
    public Book(int id, String isbn, String title, String author, String genre, String publisher, int yearPublished,
            int copiesTotal, int copiesAvailable, String addedBy) {
        super(id); // Let BaseModel manage the id field
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.genre = genre;
        this.publisher = publisher;
        this.yearPublished = yearPublished;
        this.copiesTotal = copiesTotal;
        this.copiesAvailable = copiesAvailable;
        this.addedBy = addedBy;
    }

    @Override
    public String getDisplayName() {
        return title + " by " + author;
    }

    @Override
    public String validate() {
        if (isbn == null || isbn.isBlank())
            return "ISBN is required.";
        if (title == null || title.isBlank())
            return "Title is required.";
        if (author == null || author.isBlank())
            return "Author is required.";
        if (copiesTotal < 0)
            return "Copies total cannot be negative.";
        if (copiesAvailable < 0)
            return "Copies available cannot be negative.";
        if (copiesAvailable > copiesTotal)
            return "Available copies cannot exceed total.";
        return ""; // valid
    }

    // Getters and Setters from BaseModel
    public String getIsbn() {
        return isbn;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public String getGenre() {
        return genre;
    }

    public String getPublisher() {
        return publisher;
    }

    public int getYearPublished() {
        return yearPublished;
    }

    public int getCopiesTotal() {
        return copiesTotal;
    }

    public int getCopiesAvailable() {
        return copiesAvailable;
    }

    public String getAddedBy() {
        return addedBy;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public void setPublisher(String publisher) {
        this.publisher = publisher;
    }

    public void setYearPublished(int y) {
        this.yearPublished = y;
    }

    public void setCopiesTotal(int c) {
        this.copiesTotal = c;
    }

    public void setCopiesAvailable(int c) {
        this.copiesAvailable = c;
    }

    public void setAddedBy(String addedBy) {
        this.addedBy = addedBy;
    }

    @Override
    public String toString() {
        return String.format("Book[id=%d, isbn=%s, title=%s, author=%s, copies=%d/%d]",
                getId(), isbn, title, author, copiesAvailable, copiesTotal);
    }
}