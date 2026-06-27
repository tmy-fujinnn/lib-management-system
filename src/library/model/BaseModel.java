package library.model;

public abstract class BaseModel {

    // Encapsulated field — private, only accessible via getter/setter
    private int id;

    // Default constructor
    public BaseModel() {
        this.id = 0;
    }

    // Parameterized constructor
    public BaseModel(int id) {
        this.id = id;
    }

    // Getter and setter
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    // abstract methods
    // Forces every subclass to define what "name" and "validity" mean for it, so
    // shared code
    // here (toString, isPersisted) can work polymorphically across all model types.
    public abstract String getDisplayName();

    public abstract String validate();

    // Convention: id == 0 means the entity hasn't been saved to the DB yet
    // (new/transient),
    // since real auto-increment primary keys start at 1.
    public boolean isPersisted() {
        return id > 0;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "[id=" + id + ", name=" + getDisplayName() + "]";
    }
}