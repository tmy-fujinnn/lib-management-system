package LibraryMS.src.library;

import library.db.DatabaseConnection;
import library.ui.DBConfigDialog;
import library.ui.LoginFrame;
import library.ui.Theme;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.util.Properties;

/**
 * ═══════════════════════════════════════════════════════════════════
 *  Library Management System — Main Entry Point
 * ═══════════════════════════════════════════════════════════════════
 *
 *  HOW TO RUN IN ECLIPSE
 *  ─────────────────────
 *  1. File → New → Java Project  (name: LibraryMS)
 *  2. Copy all src/ folders into the project's src/ folder.
 *  3. Download mysql-connector-j-8.x.x.jar from:
 *       https://dev.mysql.com/downloads/connector/j/
 *  4. Right-click project → Build Path → Add External JARs → select the jar.
 *  5. Run database_setup.sql in MySQL Workbench (or the MySQL CLI).
 *  6. Right-click Main.java → Run As → Java Application.
 *  7. Enter your MySQL credentials in the dialog that appears.
 *
 *  DEFAULT ADMIN ACCOUNT
 *  ─────────────────────
 *  Username : admin
 *  Password : Admin@123
 * ═══════════════════════════════════════════════════════════════════
 */
public class Main {

    private static final String CONFIG_FILE = "db_config.properties";

    public static void main(String[] args) {
        // ── 1. Set look & feel ──────────────────────────────────────────────
        configureUI();

        // ── 2. Try to auto-connect from saved config ─────────────────────
        boolean autoConnected = tryAutoConnect();

        // ── 3. If auto-connect failed, show the config dialog ────────────
        if (!autoConnected) {
            boolean connected = showDBConfigDialog();
            if (!connected) {
                JOptionPane.showMessageDialog(null,
                    "Cannot start without a database connection.\n" +
                    "Please check your MySQL settings and try again.",
                    "Startup Failed", JOptionPane.ERROR_MESSAGE);
                System.exit(0);
            }
        }

        // ── 4. Launch login screen ───────────────────────────────────────
        SwingUtilities.invokeLater(LoginFrame::new);
    }

    // ── AUTO-CONNECT ─────────────────────────────────────────────────────────
    private static boolean tryAutoConnect() {
        File f = new File(CONFIG_FILE);
        if (!f.exists()) return false;

        Properties p = new Properties();
        try (FileInputStream fis = new FileInputStream(f)) {
            p.load(fis);
        } catch (IOException e) {
            return false;
        }

        String host = p.getProperty("db.host", "localhost");
        String port = p.getProperty("db.port", "3306");
        String name = p.getProperty("db.name", "library_ms");
        String user = p.getProperty("db.user", "root");

        // Password is NOT saved — so we can only try a passwordless connection
        // If that fails, we'll fall through to the dialog
        String url = "jdbc:mysql://" + host + ":" + port + "/" + name +
                     "?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";

        return DatabaseConnection.configure(url, user, "");
    }

    // ── CONFIG DIALOG ─────────────────────────────────────────────────────────
    private static boolean showDBConfigDialog() {
        // We need a parent frame but we haven't shown anything yet
        JFrame dummy = new JFrame();
        dummy.setUndecorated(true);
        dummy.setVisible(true);
        dummy.setLocationRelativeTo(null);

        DBConfigDialog dialog = new DBConfigDialog(dummy);
        dialog.setVisible(true);       // blocks until closed

        dummy.dispose();
        return dialog.isConnected();
    }

    // ── UI SETUP ─────────────────────────────────────────────────────────────
    private static void configureUI() {
        // Use the system look and feel as base, then override colours
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}

        // Global defaults that Swing respects
        UIManager.put("Panel.background",            Theme.BG_DARK);
        UIManager.put("OptionPane.background",        Theme.BG_PANEL);
        UIManager.put("OptionPane.messageForeground", Theme.TEXT_PRIMARY);
        UIManager.put("Button.background",            Theme.BG_CARD);
        UIManager.put("Button.foreground",            Theme.TEXT_PRIMARY);
        UIManager.put("TextField.background",         Theme.BG_CARD);
        UIManager.put("TextField.foreground",         Theme.TEXT_PRIMARY);
        UIManager.put("TextField.caretForeground",    Theme.ACCENT);
        UIManager.put("PasswordField.background",     Theme.BG_CARD);
        UIManager.put("PasswordField.foreground",     Theme.TEXT_PRIMARY);
        UIManager.put("ComboBox.background",          Theme.BG_CARD);
        UIManager.put("ComboBox.foreground",          Theme.TEXT_PRIMARY);
        UIManager.put("ScrollPane.background",        Theme.BG_DARK);
        UIManager.put("Viewport.background",          Theme.BG_DARK);
        UIManager.put("TabbedPane.background",        Theme.BG_PANEL);
        UIManager.put("TabbedPane.foreground",        Theme.TEXT_PRIMARY);
        UIManager.put("TabbedPane.selected",          Theme.BG_CARD);
        UIManager.put("SplitPane.background",         Theme.BG_DARK);
        UIManager.put("SplitPaneDivider.background",  Theme.BORDER);
        UIManager.put("Spinner.background",           Theme.BG_CARD);
        UIManager.put("Spinner.foreground",           Theme.TEXT_PRIMARY);
        UIManager.put("CheckBox.background",          Theme.BG_CARD);
        UIManager.put("CheckBox.foreground",          Theme.TEXT_PRIMARY);
        UIManager.put("Label.foreground",             Theme.TEXT_PRIMARY);

        // Anti-aliased fonts
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
    }
}
