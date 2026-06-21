package library.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.swing.JOptionPane;

/**
 * Singleton database connection manager.
 * Credentials are supplied at runtime via DBConfigDialog — no hardcoding needed.
 */
public class DatabaseConnection {

    private static String     dbUrl    = null;
    private static String     dbUser   = null;
    private static String     dbPass   = null;
    private static Connection connection = null;

    private DatabaseConnection() {}

    /**
     * Called by DBConfigDialog with the user-supplied credentials.
     * Returns true if a test connection succeeds.
     */
    public static boolean configure(String url, String user, String password) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            // Test the connection
            Connection test = DriverManager.getConnection(url, user, password);
            test.close();
            // If we get here the credentials are good — store them
            dbUrl  = url;
            dbUser = user;
            dbPass = password;
            connection = null; // reset so next getConnection() creates fresh one
            return true;
        } catch (ClassNotFoundException e) {
            JOptionPane.showMessageDialog(null,
                "MySQL JDBC Driver not found.\nAdd mysql-connector-java.jar to your build path.",
                "Driver Missing", JOptionPane.ERROR_MESSAGE);
            return false;
        } catch (SQLException e) {
            System.err.println("DB config test failed: " + e.getMessage());
            return false;
        }
    }

    /** Returns an open connection, creating one if needed. */
    public static Connection getConnection() {
        if (dbUrl == null) {
            JOptionPane.showMessageDialog(null,
                "Database not configured yet. Please restart the application.",
                "Not Configured", JOptionPane.ERROR_MESSAGE);
            return null;
        }
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(dbUrl, dbUser, dbPass);
            }
        } catch (ClassNotFoundException e) {
            JOptionPane.showMessageDialog(null,
                "MySQL JDBC Driver not found.\nAdd mysql-connector-java.jar to your build path.",
                "Driver Missing", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                "Database connection lost:\n" + e.getMessage(),
                "Connection Error", JOptionPane.ERROR_MESSAGE);
        }
        return connection;
    }

    public static boolean isConfigured() {
        return dbUrl != null;
    }

    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                connection = null;
            }
        } catch (SQLException e) {
            System.err.println("Error closing connection: " + e.getMessage());
        }
    }
}
