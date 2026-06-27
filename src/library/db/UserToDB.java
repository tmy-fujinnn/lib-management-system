package library.db;

import library.model.User;
import library.util.PasswordUtil;
import library.util.Validator;

import java.sql.*;

public class UserToDB {

    // Returns User on success, null on failure.
    public User login(String username, String password) throws SQLException {
        // Password is hashed inside the query itself (SHA2(?, 256)) and compared
        // against the
        // stored hash by the DB, so the plaintext password is never compared or stored
        // in Java.
        String sql = "SELECT id, username, role FROM users WHERE username = ? AND password = SHA2(?, 256)";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new User(rs.getInt("id"), rs.getString("username"), rs.getString("role"));
            }
        }
        return null;
    }

    // Register a new regular user. Returns error message or empty string.
    public String register(String username, String password) {
        // Validate format first (cheap, no DB hit), then check uniqueness (needs a DB
        // round trip),
        // so obviously-invalid input never reaches the database.
        String err = Validator.validateUsername(username);
        if (!err.isEmpty())
            return err;
        err = Validator.validatePassword(password);
        if (!err.isEmpty())
            return err;

        if (usernameExists(username))
            return "Username already taken. Please choose another.";

        // New accounts always get role 'user' here — admin accounts are not
        // self-registrable.
        String sql = "INSERT INTO users (username, password, role) VALUES (?, SHA2(?, 256), 'user')";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            ps.setString(2, password);
            ps.executeUpdate();
            return "";
        } catch (SQLException e) {
            return "Registration failed: " + e.getMessage();
        }
    }

    public boolean usernameExists(String username) {
        String sql = "SELECT id FROM users WHERE username = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            return ps.executeQuery().next();
        } catch (SQLException e) {
            return false;
        }
    }
}