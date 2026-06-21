package library.ui;

import library.db.UserDAO;
import library.model.User;
import library.util.Validator;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.sql.SQLException;

public class LoginFrame extends JFrame {

    private final UserDAO userDAO = new UserDAO();

    // Login components
    private JTextField     loginUserField;
    private JPasswordField loginPassField;

    // Register components
    private JTextField     regUserField;
    private JPasswordField regPassField;
    private JPasswordField regConfirmField;

    private JTabbedPane tabs;

    public LoginFrame() {
        super("Library Management System – Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(440, 520);
        setLocationRelativeTo(null);
        setResizable(false);
        getContentPane().setBackground(Theme.BG_DARK);
        setLayout(new BorderLayout());

        add(buildHeader(), BorderLayout.NORTH);
        add(buildTabs(),   BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);

        setVisible(true);
    }

    // ── HEADER ────────────────────────────────────────────────────────────────
    private JPanel buildHeader() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Theme.BG_DARK);
        p.setBorder(BorderFactory.createEmptyBorder(30, 20, 10, 20));

        JLabel icon = new JLabel("📚");
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 40));

        JLabel title = new JLabel("Library MS");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.ACCENT);

        JLabel sub = new JLabel("Book Records & Management");
        sub.setFont(Theme.FONT_SMALL);
        sub.setForeground(Theme.TEXT_MUTED);

        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0; gc.gridy = 0; gc.insets = new Insets(0,0,6,0);
        p.add(icon, gc);
        gc.gridy = 1; gc.insets = new Insets(0,0,2,0);
        p.add(title, gc);
        gc.gridy = 2;
        p.add(sub, gc);
        return p;
    }

    // ── TABS ─────────────────────────────────────────────────────────────────
    private JTabbedPane buildTabs() {
        tabs = new JTabbedPane();
        tabs.setFont(Theme.FONT_BTN);
        tabs.setBackground(Theme.BG_PANEL);
        tabs.setForeground(Theme.TEXT_PRIMARY);
        tabs.addTab("  Login  ",    buildLoginPanel());
        tabs.addTab("  Register  ", buildRegisterPanel());
        tabs.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 16));
        return tabs;
    }

    // ── LOGIN PANEL ───────────────────────────────────────────────────────────
    private JPanel buildLoginPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Theme.BG_PANEL);
        p.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        loginUserField = UIFactory.textField(20);
        loginPassField = UIFactory.passwordField(20);
        JButton loginBtn = UIFactory.primaryBtn("Login");

        loginBtn.addActionListener(e -> doLogin());
        loginPassField.addActionListener(e -> doLogin());

        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(6, 0, 6, 0);

        gc.gridy = 0; gc.gridx = 0;
        p.add(UIFactory.label("Username"), gc);
        gc.gridy = 1;
        p.add(loginUserField, gc);
        gc.gridy = 2;
        p.add(UIFactory.label("Password"), gc);
        gc.gridy = 3;
        p.add(loginPassField, gc);
        gc.gridy = 4;
        gc.insets = new Insets(16, 0, 6, 0);
        p.add(loginBtn, gc);

        JLabel hint = UIFactory.label("Default admin: admin / Admin@123");
        hint.setFont(Theme.FONT_SMALL);
        gc.gridy = 5;
        gc.insets = new Insets(8, 0, 0, 0);
        p.add(hint, gc);

        return p;
    }

    // ── REGISTER PANEL ────────────────────────────────────────────────────────
    private JPanel buildRegisterPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Theme.BG_PANEL);
        p.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        regUserField    = UIFactory.textField(20);
        regPassField    = UIFactory.passwordField(20);
        regConfirmField = UIFactory.passwordField(20);
        JButton regBtn  = UIFactory.successBtn("Create Account");

        regBtn.addActionListener(e -> doRegister());

        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(6, 0, 6, 0);

        int row = 0;
        gc.gridy = row++;
        p.add(UIFactory.label("Choose a Username"), gc);
        gc.gridy = row++;
        p.add(regUserField, gc);
        gc.gridy = row++;
        p.add(UIFactory.label("Password (min 6 chars)"), gc);
        gc.gridy = row++;
        p.add(regPassField, gc);
        gc.gridy = row++;
        p.add(UIFactory.label("Confirm Password"), gc);
        gc.gridy = row++;
        p.add(regConfirmField, gc);
        gc.gridy = row;
        gc.insets = new Insets(16, 0, 6, 0);
        p.add(regBtn, gc);

        return p;
    }

    private JPanel buildFooter() {
        JPanel p = new JPanel();
        p.setBackground(Theme.BG_DARK);
        JLabel l = UIFactory.label("Library Management System v1.0");
        l.setFont(Theme.FONT_SMALL);
        p.add(l);
        p.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        return p;
    }

    // ── ACTIONS ───────────────────────────────────────────────────────────────
    private void doLogin() {
        String username = loginUserField.getText().trim();
        String password = new String(loginPassField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            showError("Please enter both username and password.");
            return;
        }

        try {
            User user = userDAO.login(username, password);
            if (user != null) {
                dispose();
                new MainFrame(user);
            } else {
                showError("Incorrect username or password.");
                loginPassField.setText("");
            }
        } catch (SQLException ex) {
            showError("Database error: " + ex.getMessage());
        }
    }

    private void doRegister() {
        String username = regUserField.getText().trim();
        String password = new String(regPassField.getPassword());
        String confirm  = new String(regConfirmField.getPassword());

        // Validate
        String err = Validator.validateUsername(username);
        if (!err.isEmpty()) { showError(err); return; }

        err = Validator.validatePassword(password);
        if (!err.isEmpty()) { showError(err); return; }

        if (!password.equals(confirm)) {
            showError("Passwords do not match.");
            return;
        }

        String result = userDAO.register(username, password);
        if (result.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Account created successfully!\nYou can now log in.",
                "Success", JOptionPane.INFORMATION_MESSAGE);
            regUserField.setText("");
            regPassField.setText("");
            regConfirmField.setText("");
            tabs.setSelectedIndex(0);
            loginUserField.setText(username);
        } else {
            showError(result);
        }
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
