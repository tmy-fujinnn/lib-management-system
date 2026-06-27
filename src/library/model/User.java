package library.model;

public class User extends BaseModel { // holds user records        

    private String username;
    private String role;

    public User() {
        super(); // from BaseModel
    }

    public User(int id, String username, String role) {
        super(id);                              
        this.username = username;
        this.role = role;
    }

    @Override // returns user name
    public String getDisplayName() {
        return username;
    }

    @Override // validates inputs
    public String validate() {
        if (username == null || username.isBlank()) return "Username is required.";
        if (role == null || role.isBlank())         return "Role is required.";
        if (!role.equalsIgnoreCase("admin") &&
            !role.equalsIgnoreCase("member"))       return "Role must be 'admin' or 'member'.";
        return "";  // valid
    }
    
    // gtter and setter
    public String getUsername() { return username; }
    public String getRole() { return role; }
    public boolean isAdmin() { return "admin".equalsIgnoreCase(role); }
    public void setUsername(String username) { this.username = username; }
    public void setRole(String role) { this.role = role; }

    @Override
    public String toString() {
        return String.format("User[id=%d, username=%s, role=%s]",
                getId(), username, role);
    }
}