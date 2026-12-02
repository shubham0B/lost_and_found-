package ui.figma;

import model.User;
import service.AuthService;
import ui.components.PlaceholderPasswordField;
import ui.components.PlaceholderTextField;
import util.SessionManager;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Screen: Figma 2-Column Split Login Screen
 * Left: Deep Navy storytelling panel with concentric orbital circles and floating cards.
 * Right: Clean form with email, password, role toggle, and registration triggers.
 */
public class FigmaLoginFrame extends JFrame {

    private final AuthService authService;
    private PlaceholderTextField emailField;
    private PlaceholderPasswordField passwordField;
    private JRadioButton studentRadio;
    private JRadioButton adminRadio;
    private boolean passwordVisible = false;

    public FigmaLoginFrame() {
        this("STUDENT");
    }

    public FigmaLoginFrame(String initialRole) {
        super("Sign in to FindIt • Campus Lost & Found");
        this.authService = new AuthService();
        initComponents(initialRole != null ? initialRole : "STUDENT");
    }

    private void initComponents(String initialRole) {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1040, 680);
        setMinimumSize(new Dimension(960, 620));
        setLocationRelativeTo(null);
        setLayout(new GridLayout(1, 2));

        // =====================================================================
        // Left Column: The Figma Story Panel (Deep Navy #172554)
        // =====================================================================
        JPanel leftStory = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Deep Navy Background
                g2.setColor(FigmaTheme.NAVY);
                g2.fillRect(0, 0, getWidth(), getHeight());

                // Large soft ambient glow
                g2.setColor(new Color(0x25, 0x63, 0xEB, 0x1A));
                g2.fillOval(-100, 180, 400, 400);
                g2.fillOval(getWidth() - 250, getHeight() - 250, 450, 450);

                // Orbital dashed and solid rings
                g2.setColor(new Color(255, 255, 255, 25));
                g2.drawOval(110, 260, 260, 260);
                g2.setColor(new Color(255, 255, 255, 40));
                g2.drawOval(150, 300, 180, 180);

                g2.dispose();
            }
        };
        leftStory.setLayout(new BorderLayout());
        leftStory.setBorder(BorderFactory.createEmptyBorder(36, 44, 36, 44));

        // Top Logo
        JPanel leftTop = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        leftTop.setOpaque(false);
        leftTop.add(FigmaTheme.createLogo(true));
        leftStory.add(leftTop, BorderLayout.NORTH);

        // Center Copy & Floating Cards
        JPanel centerCopy = new JPanel();
        centerCopy.setLayout(new BoxLayout(centerCopy, BoxLayout.Y_AXIS));
        centerCopy.setOpaque(false);

        // Badge
        JLabel badge = new JLabel("  🛡️ CAMPUS-WIDE LOST & FOUND  ");
        badge.setFont(FigmaTheme.FONT_EYEBROW);
        badge.setForeground(new Color(0xBF, 0xDB, 0xFE));
        badge.setOpaque(true);
        badge.setBackground(new Color(255, 255, 255, 18));
        badge.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(255, 255, 255, 30), 1),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        centerCopy.add(badge);
        centerCopy.add(Box.createVerticalStrut(16));

        // Headline
        JLabel h1 = new JLabel("<html><span style='color:white; font-size:32px; font-weight:800; line-height:1.15;'>Lost something?<br><span style='color:#60A5FA;'>Find it here.</span></span></html>");
        h1.setFont(FigmaTheme.FONT_HERO);
        centerCopy.add(h1);
        centerCopy.add(Box.createVerticalStrut(14));

        JLabel desc = new JLabel("<html><div style='color:#CBD5E1; font-size:12px; line-height:1.6; max-width:380px;'>" +
                "A trusted space for our college community to report, discover, and return belongings safely." +
                "</div></html>");
        centerCopy.add(desc);
        centerCopy.add(Box.createVerticalStrut(28));

        // Floating Simulated Item Cards (Figma float-cards)
        JPanel floatStage = new JPanel(null);
        floatStage.setOpaque(false);
        floatStage.setPreferredSize(new Dimension(400, 160));

        JPanel fc1 = createGlassCard("🎒 Backpack", "Found nearby", true);
        fc1.setBounds(20, 10, 175, 52);

        JPanel fc2 = createGlassCard("📱 Smartphone", "Report matched", false);
        fc2.setBounds(180, 80, 185, 52);

        floatStage.add(fc1);
        floatStage.add(fc2);
        centerCopy.add(floatStage);

        leftStory.add(centerCopy, BorderLayout.CENTER);

        JLabel foot = new JLabel("Trusted by 4,200+ students across campus");
        foot.setFont(FigmaTheme.FONT_SMALL);
        foot.setForeground(new Color(0x82, 0x91, 0xAA));
        leftStory.add(foot, BorderLayout.SOUTH);

        add(leftStory);

        // =====================================================================
        // Right Column: The Sign In Form (#FFFFFF)
        // =====================================================================
        JPanel rightWrap = new JPanel(new GridBagLayout());
        rightWrap.setBackground(Color.WHITE);

        JPanel formCard = new JPanel();
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));
        formCard.setOpaque(false);
        formCard.setPreferredSize(new Dimension(380, 520));

        JLabel eye = new JLabel("WELCOME BACK");
        eye.setFont(FigmaTheme.FONT_EYEBROW);
        eye.setForeground(FigmaTheme.BLUE);
        formCard.add(eye);
        formCard.add(Box.createVerticalStrut(4));

        JLabel h2 = new JLabel("Sign in to FindIt");
        h2.setFont(new Font("Inter", Font.BOLD, 26));
        h2.setForeground(FigmaTheme.INK);
        formCard.add(h2);
        formCard.add(Box.createVerticalStrut(4));

        JLabel sub = new JLabel("Enter your college credentials to continue.");
        sub.setFont(FigmaTheme.FONT_BODY);
        sub.setForeground(FigmaTheme.MUTED);
        formCard.add(sub);
        formCard.add(Box.createVerticalStrut(18));

        // Role Selector Radio Buttons
        JPanel roleBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        roleBox.setOpaque(false);
        studentRadio = new JRadioButton("Student", "STUDENT".equalsIgnoreCase(initialRole));
        adminRadio = new JRadioButton("Administrator", "ADMIN".equalsIgnoreCase(initialRole));
        studentRadio.setFont(FigmaTheme.FONT_BODY_BOLD);
        adminRadio.setFont(FigmaTheme.FONT_BODY_BOLD);
        studentRadio.setOpaque(false);
        adminRadio.setOpaque(false);
        ButtonGroup bg = new ButtonGroup();
        bg.add(studentRadio);
        bg.add(adminRadio);
        roleBox.add(studentRadio);
        roleBox.add(Box.createHorizontalStrut(20));
        roleBox.add(adminRadio);
        formCard.add(roleBox);
        formCard.add(Box.createVerticalStrut(16));

        // Email Field
        formCard.add(createFieldLabel("College Email *"));
        formCard.add(Box.createVerticalStrut(5));
        emailField = new PlaceholderTextField("you@college.edu");
        FigmaTheme.styleField(emailField);
        emailField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        formCard.add(emailField);
        formCard.add(Box.createVerticalStrut(14));

        // Password Field with Eye Toggle
        formCard.add(createFieldLabel("Password *"));
        formCard.add(Box.createVerticalStrut(5));

        JPanel passRow = new JPanel(new BorderLayout());
        passRow.setOpaque(false);
        passRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        passwordField = new PlaceholderPasswordField("Enter your password");
        FigmaTheme.styleField(passwordField);

        JButton eyeBtn = new JButton("👁");
        eyeBtn.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
        eyeBtn.setFocusPainted(false);
        eyeBtn.setBorderPainted(false);
        eyeBtn.setContentAreaFilled(false);
        eyeBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        eyeBtn.addActionListener(e -> togglePasswordVisibility());

        passRow.add(passwordField, BorderLayout.CENTER);
        passRow.add(eyeBtn, BorderLayout.EAST);
        formCard.add(passRow);
        formCard.add(Box.createVerticalStrut(14));

        // Remember me & Forgot Password
        JPanel metaRow = new JPanel(new BorderLayout());
        metaRow.setOpaque(false);
        JCheckBox rememberBox = new JCheckBox("Remember me");
        rememberBox.setFont(FigmaTheme.FONT_SMALL);
        rememberBox.setForeground(FigmaTheme.MUTED);
        rememberBox.setOpaque(false);

        JLabel forgotLbl = new JLabel("Forgot password?");
        forgotLbl.setFont(FigmaTheme.FONT_SMALL);
        forgotLbl.setForeground(FigmaTheme.BLUE);
        forgotLbl.setCursor(new Cursor(Cursor.HAND_CURSOR));

        metaRow.add(rememberBox, BorderLayout.WEST);
        metaRow.add(forgotLbl, BorderLayout.EAST);
        formCard.add(metaRow);
        formCard.add(Box.createVerticalStrut(20));

        // Sign In Button
        JButton signInBtn = FigmaTheme.createButton("Sign in  ›", "primary");
        signInBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        signInBtn.addActionListener(e -> handleLogin());
        formCard.add(signInBtn);
        formCard.add(Box.createVerticalStrut(16));

        // Divider
        JPanel div = new JPanel(new GridBagLayout());
        div.setOpaque(false);
        JLabel divLabel = new JLabel("─── New to FindIt? ───");
        divLabel.setFont(FigmaTheme.FONT_SMALL);
        divLabel.setForeground(FigmaTheme.MUTED_LIGHT);
        div.add(divLabel);
        formCard.add(div);
        formCard.add(Box.createVerticalStrut(14));

        // Outline Create Account Button
        JButton createAccBtn = FigmaTheme.createButton("Create student account", "outline");
        createAccBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        createAccBtn.addActionListener(e -> {
            new FigmaRegisterFrame().setVisible(true);
            dispose();
        });
        formCard.add(createAccBtn);
        formCard.add(Box.createVerticalStrut(14));

        // Admin workspace link at bottom
        JLabel adminLink = new JLabel("🛡️ Switch to Administrator Workspace", JLabel.CENTER);
        adminLink.setFont(FigmaTheme.FONT_SMALL);
        adminLink.setForeground(FigmaTheme.MUTED);
        adminLink.setCursor(new Cursor(Cursor.HAND_CURSOR));
        adminLink.setAlignmentX(CENTER_ALIGNMENT);
        adminLink.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                adminRadio.setSelected(true);
                emailField.setText("admin@college.edu");
                passwordField.setText("admin123");
            }
        });
        formCard.add(adminLink);
        formCard.add(Box.createVerticalStrut(8));

        // DB Settings link
        JLabel dbLink = new JLabel("⚙️ MySQL Database Settings", JLabel.CENTER);
        dbLink.setFont(new Font("Inter", Font.PLAIN, 11));
        dbLink.setForeground(new Color(0x94, 0xA3, 0xB8));
        dbLink.setCursor(new Cursor(Cursor.HAND_CURSOR));
        dbLink.setAlignmentX(CENTER_ALIGNMENT);
        dbLink.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                showDatabaseConfigDialog();
            }
        });
        formCard.add(dbLink);

        rightWrap.add(formCard, new GridBagConstraints());
        add(rightWrap);

        passwordField.addActionListener(e -> handleLogin());
    }

    private JLabel createFieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FigmaTheme.FONT_BODY_BOLD);
        l.setForeground(new Color(0x33, 0x41, 0x55));
        return l;
    }

    private JPanel createGlassCard(String title, String subtitle, boolean checked) {
        JPanel p = new JPanel(new BorderLayout(10, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255, 255, 255, 24));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(new Color(255, 255, 255, 40));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        JPanel text = new JPanel();
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.setOpaque(false);

        JLabel t = new JLabel(title);
        t.setFont(new Font("Inter", Font.BOLD, 11));
        t.setForeground(Color.WHITE);

        JLabel s = new JLabel(subtitle);
        s.setFont(new Font("Inter", Font.PLAIN, 9));
        s.setForeground(new Color(0x94, 0xA3, 0xB8));

        text.add(t);
        text.add(s);
        p.add(text, BorderLayout.CENTER);

        if (checked) {
            JLabel chk = new JLabel("✓");
            chk.setFont(new Font("Inter", Font.BOLD, 12));
            chk.setForeground(new Color(0x22, 0xC5, 0x5E));
            p.add(chk, BorderLayout.EAST);
        }
        return p;
    }

    private void togglePasswordVisibility() {
        passwordVisible = !passwordVisible;
        if (passwordVisible) {
            passwordField.setEchoChar((char) 0);
        } else {
            passwordField.setEchoChar('•');
        }
    }

    private void handleLogin() {
        String email = emailField.getText();
        String pass = new String(passwordField.getPassword());
        boolean isAdmin = adminRadio.isSelected();

        if (email.trim().isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both email and password.", "Missing Fields", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            User user = authService.login(email, pass);

            if (isAdmin && !user.isAdmin()) {
                JOptionPane.showMessageDialog(this,
                        "This account does not have Administrator privileges.\nPlease select 'Student' role to sign in.",
                        "Access Denied", JOptionPane.ERROR_MESSAGE);
                SessionManager.logout();
                return;
            }

            if (!isAdmin && user.isAdmin()) {
                new FigmaAdminDashboard().setVisible(true);
            } else if (user.isAdmin()) {
                new FigmaAdminDashboard().setVisible(true);
            } else {
                new FigmaStudentDashboard().setVisible(true);
            }
            dispose();

        } catch (Exception ex) {
            String msg = ex.getMessage();
            if (msg != null && (msg.contains("Communications link failure") || msg.contains("Access denied") || msg.contains("Connection refused"))) {
                int res = JOptionPane.showConfirmDialog(this,
                        "Could not connect to MySQL database:\n" + msg + "\n\nWould you like to configure your database connection settings now?",
                        "MySQL Connection Error", JOptionPane.YES_NO_OPTION, JOptionPane.ERROR_MESSAGE);
                if (res == JOptionPane.YES_OPTION) {
                    showDatabaseConfigDialog();
                }
            } else {
                JOptionPane.showMessageDialog(this, msg, "Sign In Failed", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showDatabaseConfigDialog() {
        javax.swing.JTextField hostF = new javax.swing.JTextField(database.DBConnection.getHost());
        javax.swing.JTextField portF = new javax.swing.JTextField(database.DBConnection.getPort());
        javax.swing.JTextField dbF = new javax.swing.JTextField(database.DBConnection.getDbName());
        javax.swing.JTextField userF = new javax.swing.JTextField(database.DBConnection.getUser());
        javax.swing.JPasswordField passF = new javax.swing.JPasswordField(database.DBConnection.getPassword());

        JPanel p = new JPanel(new GridLayout(5, 2, 8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        p.add(new JLabel("MySQL Host:"));
        p.add(hostF);
        p.add(new JLabel("MySQL Port:"));
        p.add(portF);
        p.add(new JLabel("Database Name:"));
        p.add(dbF);
        p.add(new JLabel("Username:"));
        p.add(userF);
        p.add(new JLabel("Password:"));
        p.add(passF);

        int opt = JOptionPane.showConfirmDialog(this, p, "Configure MySQL Connection", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (opt == JOptionPane.OK_OPTION) {
            String u = userF.getText().trim();
            if (u.isEmpty()) u = "root";
            database.DBConnection.configure(
                    hostF.getText().trim(),
                    portF.getText().trim(),
                    dbF.getText().trim(),
                    u,
                    new String(passF.getPassword())
            );
            String testErr = database.DBConnection.testConnection();
            if (testErr == null) {
                JOptionPane.showMessageDialog(this, "Connected to MySQL database successfully!", "Connection Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Connection failed: " + testErr, "Connection Test Failed", JOptionPane.WARNING_MESSAGE);
            }
        }
    }
}
