package ui;

import service.AuthService;
import util.UITheme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;

/**
 * Screen 1: Welcome Screen
 * Modern landing page with university branding, feature highlights and quick actions.
 */
public class WelcomeFrame extends JFrame {

    private final AuthService authService;

    public WelcomeFrame() {
        super("Campus Lost & Found Management System");
        this.authService = new AuthService();
        initComponents();
    }

    private void initComponents() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(960, 640);
        setMinimumSize(new Dimension(850, 550));
        setLocationRelativeTo(null);
        getContentPane().setBackground(UITheme.BG_MAIN);
        setLayout(new BorderLayout());

        // Header Navigation Bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Color.WHITE);
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER),
                BorderFactory.createEmptyBorder(14, 30, 14, 30)
        ));

        JLabel brandLabel = new JLabel("CampusLost&Found");
        brandLabel.setFont(UITheme.FONT_SUBHEADER);
        brandLabel.setForeground(UITheme.NAVY_DARK);

        JPanel topActions = new JPanel();
        topActions.setOpaque(false);
        JButton adminBtn = UITheme.createSecondaryButton("Admin Access");
        adminBtn.addActionListener(e -> openAdminLogin());
        topActions.add(adminBtn);

        topBar.add(brandLabel, BorderLayout.WEST);
        topBar.add(topActions, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        // Center Hero Panel
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(10, 20, 10, 20);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.CENTER;

        // Hero Card
        JPanel heroCard = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.setColor(UITheme.BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
                g2.dispose();
            }
        };
        heroCard.setLayout(new BoxLayout(heroCard, BoxLayout.Y_AXIS));
        heroCard.setOpaque(false);
        heroCard.setBorder(BorderFactory.createEmptyBorder(40, 50, 40, 50));
        heroCard.setMaximumSize(new Dimension(720, 480));

        // Logo Icon Circle
        JPanel logoBadge = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UITheme.ACCENT_SOFT);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.setColor(UITheme.ACCENT_BLUE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 28));
                g2.drawString("L&F", 18, 44);
                g2.dispose();
            }
        };
        logoBadge.setPreferredSize(new Dimension(68, 68));
        logoBadge.setMaximumSize(new Dimension(68, 68));
        logoBadge.setAlignmentX(CENTER_ALIGNMENT);
        heroCard.add(logoBadge);
        heroCard.add(Box.createVerticalStrut(20));

        // Main Title
        JLabel title = new JLabel("College Lost & Found System");
        title.setFont(UITheme.FONT_HEADER_LARGE);
        title.setForeground(UITheme.NAVY_DARK);
        title.setAlignmentX(CENTER_ALIGNMENT);
        heroCard.add(title);
        heroCard.add(Box.createVerticalStrut(10));

        // Subtitle
        JLabel subtitle = new JLabel("<html><div style='text-align: center; color: #64748B; width: 480px;'>" +
                "Report misplaced belongings, browse recovered items across campus facilities, " +
                "and claim ownership through verified administrative handover." +
                "</div></html>");
        subtitle.setFont(UITheme.FONT_BODY);
        subtitle.setAlignmentX(CENTER_ALIGNMENT);
        heroCard.add(subtitle);
        heroCard.add(Box.createVerticalStrut(30));

        // Buttons Panel
        JPanel btnPanel = new JPanel();
        btnPanel.setOpaque(false);

        JButton loginBtn = UITheme.createPrimaryButton("Student Login");
        loginBtn.setPreferredSize(new Dimension(160, 44));
        loginBtn.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });

        JButton registerBtn = UITheme.createSecondaryButton("Create Account");
        registerBtn.setPreferredSize(new Dimension(160, 44));
        registerBtn.addActionListener(e -> {
            new RegisterFrame().setVisible(true);
            dispose();
        });

        btnPanel.add(loginBtn);
        btnPanel.add(Box.createHorizontalStrut(14));
        btnPanel.add(registerBtn);
        btnPanel.setAlignmentX(CENTER_ALIGNMENT);
        heroCard.add(btnPanel);
        heroCard.add(Box.createVerticalStrut(25));

        // Feature Highlights
        JPanel highlights = new JPanel();
        highlights.setOpaque(false);
        highlights.add(createPill("Role-Based Verification"));
        highlights.add(createPill("Smart Matching Engine"));
        highlights.add(createPill("Audit History Trail"));
        highlights.setAlignmentX(CENTER_ALIGNMENT);
        heroCard.add(highlights);

        centerPanel.add(heroCard, gbc);
        add(centerPanel, BorderLayout.CENTER);

        // Footer
        JLabel footer = new JLabel("Lost & Found Management System • Developed with Java Swing & MySQL", JLabel.CENTER);
        footer.setFont(UITheme.FONT_SMALL);
        footer.setForeground(UITheme.TEXT_MUTED);
        footer.setBorder(BorderFactory.createEmptyBorder(12, 10, 16, 10));
        add(footer, BorderLayout.SOUTH);
    }

    private JLabel createPill(String text) {
        JLabel pill = new JLabel(" " + text + " ");
        pill.setFont(UITheme.FONT_SMALL);
        pill.setForeground(UITheme.NAVY_LIGHT);
        pill.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER, 1),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)
        ));
        return pill;
    }

    private void openAdminLogin() {
        try {
            boolean hasAdmin = authService.adminExists();
            if (!hasAdmin) {
                int res = JOptionPane.showConfirmDialog(this,
                        "No Administrator account is currently registered in the database.\n" +
                        "Would you like to initialize the primary administrator account now?",
                        "Initial Admin Setup", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
                if (res == JOptionPane.YES_OPTION) {
                    new AdminSetupDialog(this).setVisible(true);
                    return;
                }
            }
            new LoginFrame("ADMIN").setVisible(true);
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Database check failed: " + ex.getMessage() +
                    "\nPlease ensure MySQL is running and configured.",
                    "Connection Notice", JOptionPane.WARNING_MESSAGE);
            new LoginFrame("ADMIN").setVisible(true);
            dispose();
        }
    }
}
