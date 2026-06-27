package libraryConnector.db;

import library.model.User;
import library.util.PasswordUtil;
import library.util.Validator;

import java.sql.*;

public class UserToDB {

    // TEST FOR USER
    // Tests for the credentials then returns User on success
    public User login(String username, String password) throws SQLException {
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
        String err = Validator.validateUsername(username);
        if (!err.isEmpty())
            return err;
        err = Validator.validatePassword(password);
        if (!err.isEmpty())
            return err;

        if (usernameExists(username))
            return "Username already taken. Please choose another.";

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
