package library.model;

public abstract class BaseModel {

    // private id to be called in different classes
    private int id;

    // Constructors
    public BaseModel() {
        this.id = 0;
    }
 
    public BaseModel(int id) {
        this.id = id;
    }

    // Getter and setter
    public int getId() { return id; }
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