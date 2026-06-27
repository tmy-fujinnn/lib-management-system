package library.ui;

import library.model.User;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

public class MainFrame extends JFrame {

    private final User currentUser;
    private JPanel contentArea;
    private JLabel pageTitle;
    private JButton[] navButtons;

    public MainFrame(User user) {
        super("HIRAYA - Library Management System");
        this.currentUser = user;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1150, 720);
        setMinimumSize(new Dimension(950, 620));
        setLocationRelativeTo(null);
        getContentPane().setBackground(Theme.BG_DARK);
        setLayout(new BorderLayout(0, 0));

        add(buildSidebar(), BorderLayout.WEST);
        add(buildMainArea(), BorderLayout.CENTER);

        showPanel(new ViewBooksPanel(currentUser), 0);
        setVisible(true);
    }

    // SIDEBAR
    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(210, 0));
        sidebar.setBackground(Theme.BG_PANEL);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Theme.BORDER));

        // Logo
        JPanel logo = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 14));
        logo.setBackground(Theme.BG_PANEL);
        logo.setMaximumSize(new Dimension(210, 58));
        logo.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER));

        JLabel icon = new JLabel("📚");
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
        JLabel title = new JLabel("HIRAYA - Library MS");
        title.setFont(new Font("Segoe UI", Font.BOLD, 15));
        title.setForeground(Theme.ACCENT);
        logo.add(icon);
        logo.add(title);
        sidebar.add(logo);

        // ── Welcome Banner ──
        JPanel welcome = new JPanel(new GridLayout(3, 1, 0, 2));
        welcome.setBackground(Theme.BG_DARK);
        welcome.setMaximumSize(new Dimension(210, 74));
        welcome.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(10, 16, 10, 16)));

        JLabel wlabel = new JLabel("Welcome back,");
        wlabel.setFont(Theme.FONT_SMALL);
        wlabel.setForeground(Theme.TEXT_MUTED);

        JLabel wname = new JLabel(currentUser.getUsername());
        wname.setFont(new Font("Segoe UI", Font.BOLD, 14));
        wname.setForeground(Theme.ACCENT);

        JLabel wrole = new JLabel(currentUser.isAdmin() ? "Administrator" : "Member");
        wrole.setFont(Theme.FONT_SMALL);
        wrole.setForeground(currentUser.isAdmin() ? Theme.WARNING : Theme.SUCCESS);

        welcome.add(wlabel);
        welcome.add(wname);
        welcome.add(wrole);
        sidebar.add(welcome);

        // ── Nav Items ──
        // label, emoji, adminOnly
        Object[][] navDefs = {
                { "View Books", "", false },
                { "Add Book", "", true },
                { "Search", "", false },
                { "Update Book", "", true },
                { "Delete Book", "", true },
                { "Borrow / Return", "", false },
                { "Reports", "", false },
        };

        navButtons = new JButton[navDefs.length];
        for (int i = 0; i < navDefs.length; i++) {
            final int idx = i;
            String label = (String) navDefs[i][0];
            String emoji = (String) navDefs[i][1];
            boolean adminOnly = (boolean) navDefs[i][2];

            JButton btn = makeNavButton(emoji, label);
            navButtons[i] = btn;

            // Role-based access control: admin-only sections are visible but disabled for
            // regular members, rather than hidden, so they can see what exists.
            if (adminOnly && !currentUser.isAdmin()) {
                btn.setEnabled(false);
                btn.setToolTipText("Admin only");
                btn.setForeground(new Color(80, 90, 110));
            }

            btn.addActionListener(e -> {
                switch (idx) {
                    case 0:
                        showPanel(new ViewBooksPanel(currentUser), idx);
                        break;
                    case 1:
                        showPanel(new AddBookPanel(currentUser), idx);
                        break;
                    case 2:
                        showPanel(new SearchPanel(currentUser), idx);
                        break;
                    case 3:
                        showPanel(new UpdateBookPanel(currentUser), idx);
                        break;
                    case 4:
                        showPanel(new DeleteBookPanel(currentUser), idx);
                        break;
                    case 5:
                        showPanel(new BorrowPanel(currentUser), idx);
                        break;
                    case 6:
                        showPanel(new ReportsPanel(currentUser), idx);
                        break;
                }
            });
            sidebar.add(btn);
        }

        sidebar.add(Box.createVerticalGlue());

        // Separator
        JSeparator sep = SetUIClass.separator();
        sep.setMaximumSize(new Dimension(210, 1));
        sidebar.add(sep);

        // Logout
        JButton logout = makeNavButton("", "Logout");
        logout.addActionListener(e -> {
            int c = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION);
            if (c == JOptionPane.YES_OPTION) {
                dispose();
                new LoginFrame();
            }
        });
        sidebar.add(logout);
        sidebar.add(Box.createVerticalStrut(10));

        return sidebar;
    }

    private JButton makeNavButton(String emoji, String label) {
        JButton b = new JButton(emoji + "  " + label);
        b.setFont(Theme.FONT_LABEL);
        b.setForeground(Theme.TEXT_MUTED);
        b.setBackground(Theme.BG_PANEL);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setContentAreaFilled(true);
        b.setOpaque(true);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setMaximumSize(new Dimension(210, 44));
        b.setPreferredSize(new Dimension(210, 44));
        b.setBorder(BorderFactory.createEmptyBorder(0, 18, 0, 10));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    // Highlights whichever nav button corresponds to the currently-shown panel and
    // resets
    // the rest, skipping disabled (admin-only) buttons so they don't get a
    // misleading style.
    private void setNavActive(int activeIdx) {
        for (int i = 0; i < navButtons.length; i++) {
            if (!navButtons[i].isEnabled())
                continue;
            if (i == activeIdx) {
                navButtons[i].setBackground(Theme.BG_CARD);
                navButtons[i].setForeground(Theme.ACCENT);
            } else {
                navButtons[i].setBackground(Theme.BG_PANEL);
                navButtons[i].setForeground(Theme.TEXT_MUTED);
            }
        }
    }

    // Main Panel
    private JPanel buildMainArea() {
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(Theme.BG_DARK);

        // Top bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Theme.BG_PANEL);
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(12, 20, 12, 20)));

        pageTitle = new JLabel("View Books");
        pageTitle.setFont(Theme.FONT_HEADING);
        pageTitle.setForeground(Theme.TEXT_PRIMARY);
        topBar.add(pageTitle, BorderLayout.WEST);

        JLabel clock = new JLabel();
        clock.setFont(Theme.FONT_SMALL);
        clock.setForeground(Theme.TEXT_MUTED);
        Timer t = new Timer(1000, e -> clock.setText(new java.text.SimpleDateFormat("EEE, MMM d yyyy  HH:mm:ss")
                .format(new java.util.Date())));
        t.start();
        topBar.add(clock, BorderLayout.EAST);

        main.add(topBar, BorderLayout.NORTH);

        contentArea = new JPanel(new BorderLayout());
        contentArea.setBackground(Theme.BG_DARK);
        main.add(contentArea, BorderLayout.CENTER);

        return main;
    }

    // ── SHOW PANEL ────────────────────────────────────────────────────────────
    public void showPanel(JPanel panel, int navIdx) {
        setNavActive(navIdx);
        String[] titles = {
                "View All Books", "Add New Book", "Search Books",
                "Update Book", "Delete Book", "Borrow / Return", "Reports & Summary"
        };
        if (navIdx >= 0 && navIdx < titles.length)
            pageTitle.setText(titles[navIdx]);

        // Swap the visible content panel: clear whatever was there, drop in the new
        // one,
        // then force Swing to re-layout and repaint the now-changed container.
        contentArea.removeAll();
        contentArea.add(panel, BorderLayout.CENTER);
        contentArea.revalidate();
        contentArea.repaint();
    }
}