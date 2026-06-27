package LibraryMS.src.library;

import library.db.DatabaseConnection;
import library.ui.DBConfigDialog;
import library.ui.LoginFrame;
import library.ui.Theme;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.util.Properties;

public class Main {

    private static final String CONFIG_FILE = "db_config.properties";

    public static void main(String[] args) {
        // set look and feel
        configureUI();

        // autoconnect
        boolean autoConnected = tryAutoConnect();

        // show config dialog if autoconnect failed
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

        // login screen
        SwingUtilities.invokeLater(LoginFrame::new);
    }

    // autoconnect
    private static boolean tryAutoConnect() {
        File f = new File(CONFIG_FILE);
        if (!f.exists())
            return false;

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

    private static boolean showDBConfigDialog() {
        // No main window exists yet at this point in startup, so a tiny invisible
        // JFrame is
        // created purely to act as a valid parent for the modal DBConfigDialog.
        JFrame dummy = new JFrame();
        dummy.setSize(1, 1);
        dummy.setLocationRelativeTo(null);
        dummy.setUndecorated(true);
        dummy.setVisible(true);

        DBConfigDialog dialog = new DBConfigDialog(dummy);
        dialog.pack();
        dialog.setMinimumSize(new Dimension(520, 500));
        dialog.setSize(560, 560);
        dialog.setLocationRelativeTo(null);
        dialog.setVisible(true);

        dummy.dispose();
        return dialog.isConnected();
    }

    // UI Setup
    private static void configureUI() {
        // Use the system look and feel as base, then override colours
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        // Global defaults that Swing respects
        UIManager.put("Panel.background", Theme.BG_DARK);
        UIManager.put("OptionPane.background", Theme.BG_PANEL);
        UIManager.put("OptionPane.messageForeground", Theme.TEXT_PRIMARY);
        UIManager.put("Button.background", Theme.BG_CARD);
        UIManager.put("Button.foreground", Theme.TEXT_PRIMARY);
        UIManager.put("TextField.background", Theme.BG_CARD);
        UIManager.put("TextField.foreground", Theme.TEXT_PRIMARY);
        UIManager.put("TextField.caretForeground", Theme.ACCENT);
        UIManager.put("PasswordField.background", Theme.BG_CARD);
        UIManager.put("PasswordField.foreground", Theme.TEXT_PRIMARY);
        UIManager.put("ComboBox.background", Theme.BG_CARD);
        UIManager.put("ComboBox.foreground", Theme.TEXT_PRIMARY);
        UIManager.put("ScrollPane.background", Theme.BG_DARK);
        UIManager.put("Viewport.background", Theme.BG_DARK);
        UIManager.put("TabbedPane.background", Theme.BG_PANEL);
        UIManager.put("TabbedPane.foreground", Theme.TEXT_PRIMARY);
        UIManager.put("TabbedPane.selected", Theme.BG_CARD);
        UIManager.put("SplitPane.background", Theme.BG_DARK);
        UIManager.put("SplitPaneDivider.background", Theme.BORDER);
        UIManager.put("Spinner.background", Theme.BG_CARD);
        UIManager.put("Spinner.foreground", Theme.TEXT_PRIMARY);
        UIManager.put("CheckBox.background", Theme.BG_CARD);
        UIManager.put("CheckBox.foreground", Theme.TEXT_PRIMARY);
        UIManager.put("Label.foreground", Theme.TEXT_PRIMARY);

        // Anti-aliased fonts
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
    }
}