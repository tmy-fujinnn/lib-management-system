package library.model;

public class Book extends BaseEntity {          // 1. Extend BaseEntity

    // 'id' field REMOVED — inherited from BaseEntity
    private String isbn;
    private String title;
    private String author;
    private String genre;
    private String publisher;
    private int    yearPublished;
    private int    copiesTotal;
    private int    copiesAvailable;
    private String addedBy;

    /** Default constructor — calls BaseEntity() which sets id = 0 */
    public Book() {
        super();                                // 2. Call parent default constructor
    }

    /** Parameterized constructor — passes id up to BaseEntity */
    public Book(int id, String isbn, String title, String author, String genre,
                String publisher, int yearPublished, int copiesTotal,
                int copiesAvailable, String addedBy) {
        super(id);                              // 3. Let BaseEntity manage the id field
        this.isbn            = isbn;
        this.title           = title;
        this.author          = author;
        this.genre           = genre;
        this.publisher       = publisher;
        this.yearPublished   = yearPublished;
        this.copiesTotal     = copiesTotal;
        this.copiesAvailable = copiesAvailable;
        this.addedBy         = addedBy;
    }

    // -------------------------------------------------------------------------
    // Abstract method implementations (required by BaseEntity)
    // -------------------------------------------------------------------------

    /**
     * 4. MUST implement — returns a human-readable name for this entity.
     * Used by BaseEntity.toString() automatically.
     */
    @Override
    public String getDisplayName() {
        return title + " by " + author;
    }

    /**
     * 5. MUST implement — validates required fields.
     * Returns "" if valid, or an error message if not.
     */
    @Override
    public String validate() {
        if (isbn == null || isbn.isBlank())   return "ISBN is required.";
        if (title == null || title.isBlank()) return "Title is required.";
        if (author == null || author.isBlank()) return "Author is required.";
        if (copiesTotal < 0)                  return "Copies total cannot be negative.";
        if (copiesAvailable < 0)              return "Copies available cannot be negative.";
        if (copiesAvailable > copiesTotal)    return "Available copies cannot exceed total.";
        return "";  // valid
    }

    // -------------------------------------------------------------------------
    // Getters — id getter REMOVED (use inherited getId() from BaseEntity)
    // -------------------------------------------------------------------------
    public String getIsbn()            { return isbn; }
    public String getTitle()           { return title; }
    public String getAuthor()          { return author; }
    public String getGenre()           { return genre; }
    public String getPublisher()       { return publisher; }
    public int    getYearPublished()   { return yearPublished; }
    public int    getCopiesTotal()     { return copiesTotal; }
    public int    getCopiesAvailable() { return copiesAvailable; }
    public String getAddedBy()         { return addedBy; }

    // -------------------------------------------------------------------------
    // Setters — id setter REMOVED (use inherited setId() from BaseEntity)
    // -------------------------------------------------------------------------
    public void setIsbn(String isbn)                 { this.isbn = isbn; }
    public void setTitle(String title)               { this.title = title; }
    public void setAuthor(String author)             { this.author = author; }
    public void setGenre(String genre)               { this.genre = genre; }
    public void setPublisher(String publisher)       { this.publisher = publisher; }
    public void setYearPublished(int y)              { this.yearPublished = y; }
    public void setCopiesTotal(int c)                { this.copiesTotal = c; }
    public void setCopiesAvailable(int c)            { this.copiesAvailable = c; }
    public void setAddedBy(String addedBy)           { this.addedBy = addedBy; }

    // -------------------------------------------------------------------------
    // Optional: override toString() for richer output
    // -------------------------------------------------------------------------
    @Override
    public String toString() {
        return String.format("Book[id=%d, isbn=%s, title=%s, author=%s, copies=%d/%d]",
                getId(), isbn, title, author, copiesAvailable, copiesTotal);
    }
}