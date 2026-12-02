package ui;

import model.User;
import service.AuthService;
import ui.components.PlaceholderPasswordField;
import ui.components.PlaceholderTextField;
import ui.components.RoundedPanel;
import util.SessionManager;
import util.UITheme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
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
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Screen 2: Login Screen
 * Secure role-aware login for Students and Administrators.
 */
public class LoginFrame extends JFrame {

    private final AuthService authService;
    private PlaceholderTextField emailField;
    private PlaceholderPasswordField passwordField;
    private JRadioButton studentRadio;
    private JRadioButton adminRadio;
    private String preferredRole = "STUDENT";

    public LoginFrame() {
        this("STUDENT");
    }

    public LoginFrame(String initialRole) {
        super("Sign In • Campus Lost & Found");
        this.preferredRole = initialRole != null ? initialRole : "STUDENT";
        this.authService = new AuthService();
        initComponents();
    }

    private void initComponents() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(520, 620);
        setMinimumSize(new Dimension(480, 560));
        setLocationRelativeTo(null);
        getContentPane().setBackground(UITheme.BG_MAIN);
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Card Panel
        RoundedPanel card = new RoundedPanel(20, Color.WHITE, UITheme.BORDER, 1);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(35, 40, 35, 40));
        card.setPreferredSize(new Dimension(440, 520));

        // Header
        JLabel title = new JLabel("Welcome Back");
        title.setFont(UITheme.FONT_HEADER);
        title.setForeground(UITheme.NAVY_DARK);
        title.setAlignmentX(LEFT_ALIGNMENT);
        card.add(title);
        card.add(Box.createVerticalStrut(4));

        JLabel subtitle = new JLabel("Sign in to your campus account to continue");
        subtitle.setFont(UITheme.FONT_BODY);
        subtitle.setForeground(UITheme.TEXT_MUTED);
        subtitle.setAlignmentX(LEFT_ALIGNMENT);
        card.add(subtitle);
        card.add(Box.createVerticalStrut(20));

        // Role Selector Radio Buttons
        JPanel rolePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        rolePanel.setOpaque(false);
        studentRadio = new JRadioButton("Student", "STUDENT".equalsIgnoreCase(preferredRole));
        adminRadio = new JRadioButton("Administrator", "ADMIN".equalsIgnoreCase(preferredRole));
        studentRadio.setFont(UITheme.FONT_BODY_BOLD);
        adminRadio.setFont(UITheme.FONT_BODY_BOLD);
        studentRadio.setOpaque(false);
        adminRadio.setOpaque(false);
        ButtonGroup group = new ButtonGroup();
        group.add(studentRadio);
        group.add(adminRadio);
        rolePanel.add(studentRadio);
        rolePanel.add(Box.createHorizontalStrut(20));
        rolePanel.add(adminRadio);
        rolePanel.setAlignmentX(LEFT_ALIGNMENT);
        card.add(rolePanel);
        card.add(Box.createVerticalStrut(20));

        // Email Field
        JLabel emailLabel = new JLabel("Email Address");
        emailLabel.setFont(UITheme.FONT_BODY_BOLD);
        emailLabel.setForeground(UITheme.TEXT_MAIN);
        emailLabel.setAlignmentX(LEFT_ALIGNMENT);
        card.add(emailLabel);
        card.add(Box.createVerticalStrut(6));

        emailField = new PlaceholderTextField("e.g. rahul.sharma@college.edu");
        emailField.setAlignmentX(LEFT_ALIGNMENT);
        emailField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        card.add(emailField);
        card.add(Box.createVerticalStrut(16));

        // Password Field
        JLabel passLabel = new JLabel("Password");
        passLabel.setFont(UITheme.FONT_BODY_BOLD);
        passLabel.setForeground(UITheme.TEXT_MAIN);
        passLabel.setAlignmentX(LEFT_ALIGNMENT);
        card.add(passLabel);
        card.add(Box.createVerticalStrut(6));

        passwordField = new PlaceholderPasswordField("Enter your password");
        passwordField.setAlignmentX(LEFT_ALIGNMENT);
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        card.add(passwordField);
        card.add(Box.createVerticalStrut(24));

        // Login Button
        JButton loginBtn = UITheme.createPrimaryButton("Sign In");
        loginBtn.setAlignmentX(LEFT_ALIGNMENT);
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        loginBtn.addActionListener(e -> handleLogin());
        card.add(loginBtn);
        card.add(Box.createVerticalStrut(18));

        // Register Link
        JPanel linkPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        linkPanel.setOpaque(false);
        JLabel noAcc = new JLabel("Don't have an account?");
        noAcc.setFont(UITheme.FONT_BODY);
        noAcc.setForeground(UITheme.TEXT_MUTED);

        JLabel regLink = new JLabel("Register here");
        regLink.setFont(UITheme.FONT_BODY_BOLD);
        regLink.setForeground(UITheme.ACCENT_BLUE);
        regLink.setCursor(new Cursor(Cursor.HAND_CURSOR));
        regLink.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                new RegisterFrame().setVisible(true);
                dispose();
            }
        });

        linkPanel.add(noAcc);
        linkPanel.add(regLink);
        linkPanel.setAlignmentX(LEFT_ALIGNMENT);
        card.add(linkPanel);
        card.add(Box.createVerticalStrut(12));

        // Back to Home Link
        JLabel backHome = new JLabel("← Back to Welcome Screen", JLabel.CENTER);
        backHome.setFont(UITheme.FONT_SMALL);
        backHome.setForeground(UITheme.TEXT_MUTED);
        backHome.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backHome.setAlignmentX(CENTER_ALIGNMENT);
        backHome.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                new WelcomeFrame().setVisible(true);
                dispose();
            }
        });
        card.add(backHome);

        add(card, gbc);

        // Allow pressing Enter in password field to login
        passwordField.addActionListener(e -> handleLogin());
    }

    private void handleLogin() {
        String email = emailField.getText();
        String pass = new String(passwordField.getPassword());
        boolean isAdminSelected = adminRadio.isSelected();

        if (email.trim().isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both email and password.", "Missing Fields", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            User user = authService.login(email, pass);

            // Verify role match
            if (isAdminSelected && !user.isAdmin()) {
                JOptionPane.showMessageDialog(this,
                        "This account does not have Administrator privileges.\nPlease select 'Student' role to login.",
                        "Access Denied", JOptionPane.ERROR_MESSAGE);
                SessionManager.logout();
                return;
            }

            if (!isAdminSelected && user.isAdmin()) {
                // If an admin logs in under student radio, politely redirect them to admin dashboard
                int res = JOptionPane.showConfirmDialog(this,
                        "You logged in with Administrator credentials.\nProceed to Administrator Dashboard?",
                        "Admin Account Detected", JOptionPane.YES_NO_OPTION);
                if (res == JOptionPane.YES_OPTION) {
                    new AdminDashboard().setVisible(true);
                    dispose();
                    return;
                }
            }

            // Route to respective dashboard
            if (user.isAdmin()) {
                new AdminDashboard().setVisible(true);
            } else {
                new StudentDashboard().setVisible(true);
            }
            dispose();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Login Failed", JOptionPane.ERROR_MESSAGE);
        }
    }
}
