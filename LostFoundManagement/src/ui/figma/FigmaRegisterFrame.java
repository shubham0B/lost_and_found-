package ui.figma;

import service.AuthService;
import ui.components.PlaceholderPasswordField;
import ui.components.PlaceholderTextField;
import ui.components.RoundedPanel;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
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
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Screen: Figma Student Registration Page
 * Matches Figma's `register-page` and `register-card` with 2-column form grid.
 */
public class FigmaRegisterFrame extends JFrame {

    private final AuthService authService;
    private PlaceholderTextField nameField;
    private PlaceholderTextField studentIdField;
    private PlaceholderTextField emailField;
    private PlaceholderTextField phoneField;
    private JComboBox<String> deptCombo;
    private JComboBox<String> semCombo;
    private PlaceholderPasswordField passField;
    private PlaceholderPasswordField confirmPassField;

    public FigmaRegisterFrame() {
        super("Create your FindIt Account • Registration");
        this.authService = new AuthService();
        initComponents();
    }

    private void initComponents() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(920, 720);
        setMinimumSize(new Dimension(820, 640));
        setLocationRelativeTo(null);
        getContentPane().setBackground(FigmaTheme.BG);
        setLayout(new BorderLayout());

        // Top Navigation Bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Color.WHITE);
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, FigmaTheme.LINE),
                BorderFactory.createEmptyBorder(14, 36, 14, 36)
        ));

        topBar.add(FigmaTheme.createLogo(false), BorderLayout.WEST);

        JLabel backBtn = new JLabel("← Back to sign in");
        backBtn.setFont(FigmaTheme.FONT_BODY_BOLD);
        backBtn.setForeground(FigmaTheme.MUTED);
        backBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        backBtn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                new FigmaLoginFrame().setVisible(true);
                dispose();
            }
        });
        topBar.add(backBtn, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        // Center Scrollable Form Card
        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 20, 20, 20);

        RoundedPanel card = new RoundedPanel(18, Color.WHITE, FigmaTheme.LINE, 1);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(36, 44, 36, 44));
        card.setPreferredSize(new Dimension(740, 580));

        // Header
        JLabel eye = new JLabel("STUDENT REGISTRATION");
        eye.setFont(FigmaTheme.FONT_EYEBROW);
        eye.setForeground(FigmaTheme.BLUE);
        eye.setAlignmentX(CENTER_ALIGNMENT);
        card.add(eye);
        card.add(Box.createVerticalStrut(6));

        JLabel title = new JLabel("Create your FindIt account");
        title.setFont(new Font("Inter", Font.BOLD, 26));
        title.setForeground(FigmaTheme.INK);
        title.setAlignmentX(CENTER_ALIGNMENT);
        card.add(title);
        card.add(Box.createVerticalStrut(4));

        JLabel sub = new JLabel("Join your college community and help belongings find their way home.");
        sub.setFont(FigmaTheme.FONT_BODY);
        sub.setForeground(FigmaTheme.MUTED);
        sub.setAlignmentX(CENTER_ALIGNMENT);
        card.add(sub);
        card.add(Box.createVerticalStrut(24));

        // 2-Column Form Grid
        nameField = new PlaceholderTextField("e.g. Ananya Sharma");
        studentIdField = new PlaceholderTextField("e.g. CS2024038");
        emailField = new PlaceholderTextField("name@college.edu");
        phoneField = new PlaceholderTextField("+91 98765 43210");

        FigmaTheme.styleField(nameField);
        FigmaTheme.styleField(studentIdField);
        FigmaTheme.styleField(emailField);
        FigmaTheme.styleField(phoneField);

        String[] departments = {
                "Computer Science & Engineering",
                "Information Technology",
                "Electronics & Communication",
                "Mechanical Engineering",
                "Civil Engineering",
                "Electrical Engineering",
                "Biotechnology",
                "Management & Commerce"
        };
        deptCombo = new JComboBox<>(departments);
        FigmaTheme.styleSelect(deptCombo);

        String[] semesters = {
                "Semester 1", "Semester 2", "Semester 3", "Semester 4",
                "Semester 5", "Semester 6", "Semester 7", "Semester 8"
        };
        semCombo = new JComboBox<>(semesters);
        FigmaTheme.styleSelect(semCombo);

        passField = new PlaceholderPasswordField("Minimum 6 characters");
        confirmPassField = new PlaceholderPasswordField("Re-enter password");
        FigmaTheme.styleField(passField);
        FigmaTheme.styleField(confirmPassField);

        card.add(createTwoColumnRow("Full Name *", nameField, "Student ID *", studentIdField));
        card.add(Box.createVerticalStrut(12));
        card.add(createTwoColumnRow("College Email *", emailField, "Phone Number", phoneField));
        card.add(Box.createVerticalStrut(12));
        card.add(createTwoColumnRow("Department *", deptCombo, "Semester *", semCombo));
        card.add(Box.createVerticalStrut(12));
        card.add(createTwoColumnRow("Password *", passField, "Confirm Password *", confirmPassField));
        card.add(Box.createVerticalStrut(14));

        JCheckBox showPassBox = new JCheckBox("Show passwords");
        showPassBox.setFont(FigmaTheme.FONT_SMALL);
        showPassBox.setForeground(FigmaTheme.MUTED);
        showPassBox.setOpaque(false);
        showPassBox.addActionListener(e -> {
            char echo = showPassBox.isSelected() ? (char) 0 : '•';
            passField.setEchoChar(echo);
            confirmPassField.setEchoChar(echo);
        });
        card.add(showPassBox);
        card.add(Box.createVerticalStrut(18));

        // Submit Button
        JButton createBtn = FigmaTheme.createButton("Create account", "primary");
        createBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        createBtn.setAlignmentX(CENTER_ALIGNMENT);
        createBtn.addActionListener(e -> handleRegister());
        card.add(createBtn);
        card.add(Box.createVerticalStrut(10));

        JLabel terms = new JLabel("By registering, you agree to the college Acceptable Use Policy.");
        terms.setFont(new Font("Inter", Font.PLAIN, 10));
        terms.setForeground(FigmaTheme.MUTED_LIGHT);
        terms.setAlignmentX(CENTER_ALIGNMENT);
        card.add(terms);

        center.add(card, gbc);
        add(new JScrollPane(center), BorderLayout.CENTER);
    }

    private JPanel createTwoColumnRow(String l1, javax.swing.JComponent c1, String l2, javax.swing.JComponent c2) {
        JPanel row = new JPanel(new GridLayout(1, 2, 16, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));

        JPanel p1 = new JPanel(new BorderLayout(0, 4));
        p1.setOpaque(false);
        JLabel lbl1 = new JLabel(l1);
        lbl1.setFont(FigmaTheme.FONT_BODY_BOLD);
        lbl1.setForeground(new Color(0x33, 0x41, 0x55));
        p1.add(lbl1, BorderLayout.NORTH);
        p1.add(c1, BorderLayout.CENTER);

        JPanel p2 = new JPanel(new BorderLayout(0, 4));
        p2.setOpaque(false);
        JLabel lbl2 = new JLabel(l2);
        lbl2.setFont(FigmaTheme.FONT_BODY_BOLD);
        lbl2.setForeground(new Color(0x33, 0x41, 0x55));
        p2.add(lbl2, BorderLayout.NORTH);
        p2.add(c2, BorderLayout.CENTER);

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
            boolean ok = authService.registerStudent(name, studentId, email, phone, dept, sem, pass, confirm);
            if (ok) {
                JOptionPane.showMessageDialog(this,
                        "Registration successful!\nYou can now sign in with your college credentials.",
                        "Welcome to FindIt", JOptionPane.INFORMATION_MESSAGE);
                new FigmaLoginFrame().setVisible(true);
                dispose();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Registration Notice", JOptionPane.WARNING_MESSAGE);
        }
    }
}
