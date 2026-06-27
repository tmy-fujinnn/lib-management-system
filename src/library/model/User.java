package library.model;

public class User extends BaseModel {

    private String username;
    private String role;

    public User() {
        super();
    }

    public User(int id, String username, String role) {
        super(id);
        this.username = username;
        this.role = role;
    }

    @Override
    public String getDisplayName() {
        return username;
    }

    @Override
    public String validate() {
        if (username == null || username.isBlank())
            return "Username is required.";
        if (role == null || role.isBlank())
            return "Role is required.";
        // Role is a closed set — only these two values are recognized elsewhere in the
        // app
        // (e.g. for admin-only UI gating), so anything else is rejected here.
        if (!role.equalsIgnoreCase("admin") &&
                !role.equalsIgnoreCase("member"))
            return "Role must be 'admin' or 'member'.";
        return ""; // valid
    }

    public String getUsername() {
        return username;
    }

    public String getRole() {
        return role;
    }

    public boolean isAdmin() {
        return "admin".equalsIgnoreCase(role);
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setRole(String role) {
        this.role = role;
    }

    @Override
    public String toString() {
        return String.format("User[id=%d, username=%s, role=%s]",
                getId(), username, role);
    }
}