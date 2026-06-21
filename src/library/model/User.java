package library.model;

public class User extends BaseEntity {          // 1. Extend BaseEntity

    // 'id' REMOVED — inherited from BaseEntity
    private String username;
    private String role;

    /** Default constructor */
    public User() {
        super();
    }

    /** Parameterized constructor — passes id up to BaseEntity */
    public User(int id, String username, String role) {
        super(id);                              // 2. Let BaseEntity manage id
        this.username = username;
        this.role     = role;
    }

    // -------------------------------------------------------------------------
    // Abstract method implementations (required by BaseEntity)
    // -------------------------------------------------------------------------

    /**
     * 3. MUST implement — returns the username as the display name.
     */
    @Override
    public String getDisplayName() {
        return username;
    }

    /**
     * 4. MUST implement — validates required fields.
     * Returns "" if valid, or an error message if not.
     */
    @Override
    public String validate() {
        if (username == null || username.isBlank()) return "Username is required.";
        if (role == null || role.isBlank())         return "Role is required.";
        if (!role.equalsIgnoreCase("admin") &&
            !role.equalsIgnoreCase("member"))       return "Role must be 'admin' or 'member'.";
        return "";  // valid
    }

    // -------------------------------------------------------------------------
    // Getters — getId() REMOVED (inherited from BaseEntity)
    // -------------------------------------------------------------------------
    public String  getUsername() { return username; }
    public String  getRole()     { return role; }
    public boolean isAdmin()     { return "admin".equalsIgnoreCase(role); }

    // -------------------------------------------------------------------------
    // Setters — setId() REMOVED (inherited from BaseEntity)
    // -------------------------------------------------------------------------
    public void setUsername(String username) { this.username = username; }
    public void setRole(String role)         { this.role = role; }

    // -------------------------------------------------------------------------
    // Optional: override toString() for cleaner output
    // -------------------------------------------------------------------------
    @Override
    public String toString() {
        return String.format("User[id=%d, username=%s, role=%s]",
                getId(), username, role);
    }
}