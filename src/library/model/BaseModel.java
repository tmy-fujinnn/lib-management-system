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
    public int getId()       { return id; }
    public void setId(int id){ this.id = id; }
    
    // abstract methods
    public abstract String getDisplayName();
    public abstract String validate();

    public boolean isPersisted() {
        return id > 0;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "[id=" + id + ", name=" + getDisplayName() + "]";
    }
}