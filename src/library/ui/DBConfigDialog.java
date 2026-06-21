package library.ui;

import library.db.DatabaseConnection;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.io.*;
import java.util.Properties;

/**
 * Shown on first launch (or if config is missing/invalid).
 * Saves DB credentials to a local config.properties file so
 * the user doesn't have to re-enter them every time.
 */
public class DBConfigDialog extends JDialog {

    private static final String CONFIG_FILE = "db_config.properties";

    private JTextField hostField;
    private JTextField portField;
    private JTextField dbField;
    private JTextField userField;
    private JPasswordField passField;
    private JLabel statusLabel;

    private boolean connected = false;

    public DBConfigDialog(Frame parent) {
        super(parent, "Database Connection Setup", true);
        setSize(460, 440);
        setResizable(false);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        getContentPane().setBackground(Theme.BG_DARK);
        setLayout(new BorderLayout());

        add(buildHeader(), BorderLayout.NORTH);
        add(buildForm(),   BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);
    }

    private JPanel buildHeader() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Theme.BG_DARK);
        p.setBorder(BorderFactory.createEmptyBorder(24, 24, 8, 24));

        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0; gc.gridy = 0; gc.anchor = GridBagConstraints.CENTER;

        JLabel icon  = new JLabel("🗄️");
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));
        p.add(icon, gc);

        gc.gridy = 1; gc.insets = new Insets(6, 0, 2, 0);
        JLabel title = UIFactory.heading("MySQL Connection Setup");
        title.setForeground(Theme.ACCENT);
        p.add(title, gc);

        gc.gridy = 2;
        JLabel sub = UIFactory.label("Enter your database credentials below");
        p.add(sub, gc);
        return p;
    }

    private JPanel buildForm() {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(Theme.BG_DARK);
        outer.setBorder(BorderFactory.createEmptyBorder(0, 24, 0, 24));

        JPanel card = UIFactory.card();
        card.setLayout(new GridBagLayout());

        // Load saved config if it exists
        Properties saved = loadConfig();

        hostField = UIFactory.textField(16);
        portField = UIFactory.textField(6);
        dbField   = UIFactory.textField(16);
        userField = UIFactory.textField(16);
        passField = UIFactory.passwordField(16);

        // Pre-fill from saved config or sensible defaults
        hostField.setText(saved.getProperty("db.host",     "localhost"));
        portField.setText(saved.getProperty("db.port",     "3306"));
        dbField.setText(  saved.getProperty("db.name",     "library_ms"));
        userField.setText( saved.getProperty("db.user",    "root"));

        GridBagConstraints gc = new GridBagConstraints();
        gc.insets  = new Insets(7, 8, 7, 8);
        gc.fill    = GridBagConstraints.HORIZONTAL;
        gc.anchor  = GridBagConstraints.WEST;

        // Host + Port on same row
        gc.gridy = 0; gc.gridx = 0; gc.weightx = 0; card.add(UIFactory.label("Host"), gc);
        gc.gridx = 1; gc.weightx = 2; card.add(hostField, gc);
        gc.gridx = 2; gc.weightx = 0; card.add(UIFactory.label("Port"), gc);
        gc.gridx = 3; gc.weightx = 0.5; card.add(portField, gc);

        // Database name
        addFormRow(card, gc, 1, "Database Name", dbField);

        // Username
        addFormRow(card, gc, 2, "MySQL Username", userField);

        // Password
        addFormRow(card, gc, 3, "MySQL Password", passField);

        // Remember checkbox
        JCheckBox rememberBox = new JCheckBox("Save credentials for future sessions");
        rememberBox.setFont(Theme.FONT_SMALL);
        rememberBox.setForeground(Theme.TEXT_MUTED);
        rememberBox.setBackground(Theme.BG_CARD);
        rememberBox.setSelected(true);

        gc.gridy = 4; gc.gridx = 0; gc.gridwidth = 4; gc.weightx = 1;
        gc.insets = new Insets(10, 8, 4, 8);
        card.add(rememberBox, gc);

        // Connect button
        JButton connectBtn = UIFactory.successBtn("🔌  Connect to Database");
        connectBtn.setPreferredSize(new Dimension(220, 38));
        gc.gridy = 5; gc.insets = new Insets(10, 8, 6, 8);
        card.add(connectBtn, gc);

        statusLabel = new JLabel(" ");
        statusLabel.setFont(Theme.FONT_SMALL);
        gc.gridy = 6; gc.insets = new Insets(2, 12, 8, 8);
        card.add(statusLabel, gc);

        connectBtn.addActionListener(e -> {
            if (validateAndConnect()) {
                if (rememberBox.isSelected()) saveConfig();
                connected = true;
                dispose();
            }
        });

        // Allow Enter key in password field
        passField.addActionListener(e -> connectBtn.doClick());

        outer.add(card);
        return outer;
    }

    private void addFormRow(JPanel card, GridBagConstraints gc, int row, String labelText, JComponent field) {
        gc.gridy = row; gc.gridwidth = 1;
        gc.gridx = 0; gc.weightx = 0; gc.insets = new Insets(7, 8, 7, 8);
        card.add(UIFactory.label(labelText), gc);
        gc.gridx = 1; gc.gridwidth = 3; gc.weightx = 1;
        card.add(field, gc);
        gc.gridwidth = 1;
    }

    private JPanel buildFooter() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER));
        p.setBackground(Theme.BG_DARK);
        p.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));
        JLabel hint = UIFactory.label("Credentials are stored locally in db_config.properties");
        hint.setFont(Theme.FONT_SMALL);
        p.add(hint);
        return p;
    }

    // ── CONNECTION ────────────────────────────────────────────────────────────
    private boolean validateAndConnect() {
        String host = hostField.getText().trim();
        String port = portField.getText().trim();
        String db   = dbField.getText().trim();
        String user = userField.getText().trim();
        String pass = new String(passField.getPassword());

        if (host.isEmpty() || port.isEmpty() || db.isEmpty() || user.isEmpty()) {
            showStatus("All fields except password are required.", false);
            return false;
        }
        try {
            Integer.parseInt(port);
        } catch (NumberFormatException e) {
            showStatus("Port must be a number (e.g. 3306).", false);
            return false;
        }

        showStatus("Connecting…", true);
        repaint();

        String url = "jdbc:mysql://" + host + ":" + port + "/" + db +
                     "?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
        boolean ok = DatabaseConnection.configure(url, user, pass);
        if (ok) {
            showStatus("✔  Connected successfully!", true);
            return true;
        } else {
            showStatus("✖  Connection failed. Check your credentials and that MySQL is running.", false);
            return false;
        }
    }

    // ── CONFIG FILE ───────────────────────────────────────────────────────────
    private Properties loadConfig() {
        Properties p = new Properties();
        File f = new File(CONFIG_FILE);
        if (f.exists()) {
            try (FileInputStream fis = new FileInputStream(f)) {
                p.load(fis);
            } catch (IOException ignored) {}
        }
        return p;
    }

    private void saveConfig() {
        Properties p = new Properties();
        p.setProperty("db.host", hostField.getText().trim());
        p.setProperty("db.port", portField.getText().trim());
        p.setProperty("db.name", dbField.getText().trim());
        p.setProperty("db.user", userField.getText().trim());
        // NOTE: password is intentionally NOT saved for basic security
        try (FileOutputStream fos = new FileOutputStream(CONFIG_FILE)) {
            p.store(fos, "Library MS - Database Configuration (password not saved)");
        } catch (IOException e) {
            System.err.println("Could not save config: " + e.getMessage());
        }
    }

    private void showStatus(String msg, boolean ok) {
        statusLabel.setForeground(ok ? Theme.SUCCESS : Theme.DANGER);
        statusLabel.setText(msg);
    }

    public boolean isConnected() { return connected; }
}
