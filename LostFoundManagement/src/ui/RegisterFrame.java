package ui;

import service.AuthService;
import ui.components.PlaceholderPasswordField;
import ui.components.PlaceholderTextField;
import ui.components.RoundedPanel;
import util.UITheme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Screen 3: Registration Screen
 * Allows students to create a verified college profile.
 */
public class RegisterFrame extends JFrame {

    private final AuthService authService;
    private PlaceholderTextField nameField;
    private PlaceholderTextField studentIdField;
    private PlaceholderTextField emailField;
    private PlaceholderTextField phoneField;
    private JComboBox<String> deptCombo;
    private JComboBox<String> semCombo;
    private PlaceholderPasswordField passField;
    private PlaceholderPasswordField confirmPassField;

    public RegisterFrame() {
        super("Student Registration • Campus Lost & Found");
        this.authService = new AuthService();
        initComponents();
    }

    private void initComponents() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(580, 720);
        setMinimumSize(new Dimension(520, 650));
        setLocationRelativeTo(null);
        getContentPane().setBackground(UITheme.BG_MAIN);
        setLayout(new BorderLayout());

        // Center scrollable content
        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        RoundedPanel card = new RoundedPanel(20, Color.WHITE, UITheme.BORDER, 1);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(30, 36, 30, 36));
        card.setPreferredSize(new Dimension(500, 630));

        // Title Header
        JLabel title = new JLabel("Student Registration");
        title.setFont(UITheme.FONT_HEADER);
        title.setForeground(UITheme.NAVY_DARK);
        card.add(title);
        card.add(Box.createVerticalStrut(4));

        JLabel subtitle = new JLabel("Fill in your official college details to register");
        subtitle.setFont(UITheme.FONT_BODY);
        subtitle.setForeground(UITheme.TEXT_MUTED);
        card.add(subtitle);
        card.add(Box.createVerticalStrut(20));

        // Form Fields (Two-column layout where appropriate)
        nameField = new PlaceholderTextField("e.g. Rahul Sharma");
        studentIdField = new PlaceholderTextField("e.g. CS2024001");
        emailField = new PlaceholderTextField("e.g. rahul.sharma@college.edu");
        phoneField = new PlaceholderTextField("e.g. 9876543210");

        String[] departments = {
                "Computer Science & Engineering",
                "Information Technology",
                "Electronics & Communication",
                "Electrical Engineering",
                "Mechanical Engineering",
                "Civil Engineering",
                "Biotechnology",
                "Management & Commerce",
                "Basic Sciences",
                "Other Department"
        };
        deptCombo = new JComboBox<>(departments);
        UITheme.styleComboBox(deptCombo);

        String[] semesters = {
                "1st Semester", "2nd Semester", "3rd Semester", "4th Semester",
                "5th Semester", "6th Semester", "7th Semester", "8th Semester", "Postgraduate"
        };
        semCombo = new JComboBox<>(semesters);
        UITheme.styleComboBox(semCombo);

        passField = new PlaceholderPasswordField("Min 6 characters");
        confirmPassField = new PlaceholderPasswordField("Re-type password");

        // Add fields to card
        card.add(createFieldRow("Full Name", nameField, "Student ID", studentIdField));
        card.add(Box.createVerticalStrut(12));
        card.add(createFieldRow("College Email", emailField, "Phone Number", phoneField));
        card.add(Box.createVerticalStrut(12));
        card.add(createFieldRow("Department", deptCombo, "Year / Semester", semCombo));
        card.add(Box.createVerticalStrut(12));
        card.add(createFieldRow("Password", passField, "Confirm Password", confirmPassField));
        card.add(Box.createVerticalStrut(24));

        // Register Button
        JButton registerBtn = UITheme.createPrimaryButton("Create Account");
        registerBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        registerBtn.setAlignmentX(LEFT_ALIGNMENT);
        registerBtn.addActionListener(e -> handleRegister());
        card.add(registerBtn);
        card.add(Box.createVerticalStrut(16));

        // Login Link
        JPanel linkPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        linkPanel.setOpaque(false);
        JLabel hasAcc = new JLabel("Already registered?");
        hasAcc.setFont(UITheme.FONT_BODY);
        hasAcc.setForeground(UITheme.TEXT_MUTED);

        JLabel loginLink = new JLabel("Sign In here");
        loginLink.setFont(UITheme.FONT_BODY_BOLD);
        loginLink.setForeground(UITheme.ACCENT_BLUE);
        loginLink.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginLink.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                new LoginFrame().setVisible(true);
                dispose();
            }
        });

        linkPanel.add(hasAcc);
        linkPanel.add(loginLink);
        linkPanel.setAlignmentX(LEFT_ALIGNMENT);
        card.add(linkPanel);

        centerWrapper.add(card, gbc);
        add(new JScrollPane(centerWrapper), BorderLayout.CENTER);
    }

    private JPanel createFieldRow(String label1, javax.swing.JComponent comp1, String label2, javax.swing.JComponent comp2) {
        JPanel row = new JPanel(new GridLayout(1, 2, 14, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 65));

        JPanel p1 = new JPanel(new BorderLayout(0, 4));
        p1.setOpaque(false);
        JLabel lbl1 = new JLabel(label1);
        lbl1.setFont(UITheme.FONT_BODY_BOLD);
        lbl1.setForeground(UITheme.TEXT_MAIN);
        p1.add(lbl1, BorderLayout.NORTH);
        p1.add(comp1, BorderLayout.CENTER);

        JPanel p2 = new JPanel(new BorderLayout(0, 4));
        p2.setOpaque(false);
        JLabel lbl2 = new JLabel(label2);
        lbl2.setFont(UITheme.FONT_BODY_BOLD);
        lbl2.setForeground(UITheme.TEXT_MAIN);
        p2.add(lbl2, BorderLayout.NORTH);
        p2.add(comp2, BorderLayout.CENTER);

        row.add(p1);
        row.add(p2);
        return row;
    }

    private void handleRegister() {
        String name = nameField.getText();
        String studentId = studentIdField.getText();
        String email = emailField.getText();
        String phone = phoneField.getText();
        String dept = (String) deptCombo.getSelectedItem();
        String sem = (String) semCombo.getSelectedItem();
        String pass = new String(passField.getPassword());
        String confirm = new String(confirmPassField.getPassword());

        try {
            boolean success = authService.registerStudent(name, studentId, email, phone, dept, sem, pass, confirm);
            if (success) {
                JOptionPane.showMessageDialog(this,
                        "Registration successful!\nYou can now sign in with your email and password.",
                        "Account Created", JOptionPane.INFORMATION_MESSAGE);
                new LoginFrame().setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Registration failed. Please try again.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Notice", JOptionPane.WARNING_MESSAGE);
        }
    }
}
