package library.model;

/**
 * Abstract base class for all domain entities — demonstrates ABSTRACTION.
 *
 * OOP Concepts demonstrated here:
 *   Abstraction    — Cannot instantiate BaseEntity directly; subclasses must implement
 *                    getDisplayName() and validate().
 *   Encapsulation  — 'id' is private; accessed only via protected getter/setter.
 *   Constructor    — Both default and parameterized constructors provided.
 *   Inheritance    — Book, User, BorrowRecord all extend this class.
 */
public abstract class BaseEntity {

    // Encapsulated field — private, only accessible via getter/setter
    private int id;

    /** Default constructor */
    public BaseEntity() {
        this.id = 0;
    }

    /** Parameterized constructor */
    public BaseEntity(int id) {
        this.id = id;
    }

    // Getter and setter (Encapsulation)
    public int getId()       { return id; }
    public void setId(int id){ this.id = id; }

    /**
     * Abstract method — every entity must be able to describe itself.
     * Forces subclasses to implement (Abstraction + Polymorphism via overriding).
     */
    public abstract String getDisplayName();

    /**
     * Abstract method — every entity must validate its own fields.
     * Returns empty string if valid, error message if not.
     * Subclasses override this with their own logic (Polymorphism).
     */
    public abstract String validate();

    /**
     * Concrete method available to all subclasses — returns whether
     * the entity has been persisted (id > 0) or is new (id == 0).
     */
    public boolean isPersisted() {
        return id > 0;
    }

    /**
     * toString() override — demonstrates method overriding (Polymorphism).
     * Subclasses will further override this.
     */
    @Override
    public String toString() {
        return getClass().getSimpleName() + "[id=" + id + ", name=" + getDisplayName() + "]";
    }
}