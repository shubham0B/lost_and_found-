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
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;

/**
 * Dialog for safe initial Administrator account setup.
 * Used when no administrator account exists in the database.
 */
public class AdminSetupDialog extends JDialog {

    private final AuthService authService;
    private PlaceholderTextField nameField;
    private PlaceholderTextField emailField;
    private PlaceholderTextField phoneField;
    private PlaceholderTextField deptField;
    private PlaceholderPasswordField passField;
    private PlaceholderPasswordField confirmPassField;

    public AdminSetupDialog(JFrame parent) {
        super(parent, "Initial Administrator Setup", true);
        this.authService = new AuthService();
        initComponents();
    }

    private void initComponents() {
        setSize(460, 560);
        setLocationRelativeTo(getParent());
        setResizable(false);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UITheme.BG_MAIN);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));
        content.setOpaque(false);

        JLabel title = new JLabel("Create System Administrator");
        title.setFont(UITheme.FONT_HEADER);
        title.setForeground(UITheme.NAVY_DARK);
        content.add(title);
        content.add(Box.createVerticalStrut(6));

        JLabel info = new JLabel("<html><div style='color: #64748B; width: 380px;'>" +
                "This setup initializes the primary administrator account for the college system." +
                "</div></html>");
        info.setFont(UITheme.FONT_SMALL);
        content.add(info);
        content.add(Box.createVerticalStrut(20));

        // Form fields
        nameField = new PlaceholderTextField("e.g. Dr. A. K. Sharma (Dean)");
        emailField = new PlaceholderTextField("e.g. admin@college.edu");
        phoneField = new PlaceholderTextField("e.g. 9876543210");
        deptField = new PlaceholderTextField("e.g. Campus Administration");
        passField = new PlaceholderPasswordField("Password (min 6 characters)");
        confirmPassField = new PlaceholderPasswordField("Confirm password");

        content.add(createFieldGroup("Administrator Full Name", nameField));
        content.add(Box.createVerticalStrut(12));
        content.add(createFieldGroup("Official College Email", emailField));
        content.add(Box.createVerticalStrut(12));
        content.add(createFieldGroup("Contact Phone", phoneField));
        content.add(Box.createVerticalStrut(12));
        content.add(createFieldGroup("Department / Office", deptField));
        content.add(Box.createVerticalStrut(12));
        content.add(createFieldGroup("Master Password", passField));
        content.add(Box.createVerticalStrut(12));
        content.add(createFieldGroup("Confirm Password", confirmPassField));
        content.add(Box.createVerticalStrut(24));

        JPanel btnPanel = new JPanel(new GridLayout(1, 2, 12, 0));
        btnPanel.setOpaque(false);

        JButton cancelBtn = UITheme.createSecondaryButton("Cancel");
        cancelBtn.addActionListener(e -> dispose());

        JButton submitBtn = UITheme.createPrimaryButton("Create Admin");
        submitBtn.addActionListener(e -> handleSetup());

        btnPanel.add(cancelBtn);
        btnPanel.add(submitBtn);
        content.add(btnPanel);

        add(content, BorderLayout.CENTER);
    }

    private JPanel createFieldGroup(String labelText, javax.swing.JComponent component) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(UITheme.FONT_BODY_BOLD);
        lbl.setForeground(UITheme.TEXT_MAIN);
        p.add(lbl, BorderLayout.NORTH);
        p.add(component, BorderLayout.CENTER);
        return p;
    }

    private void handleSetup() {
        String name = nameField.getText();
        String email = emailField.getText();
        String phone = phoneField.getText();
        String dept = deptField.getText();
        String pass = new String(passField.getPassword());
        String confirm = new String(confirmPassField.getPassword());

        if (!pass.equals(confirm)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match.", "Input Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            boolean success = authService.registerAdmin(name, email, phone, dept, pass);
            if (success) {
                JOptionPane.showMessageDialog(this,
                        "Administrator account created successfully!\nYou can now log in using your admin credentials.",
                        "Setup Complete", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to create administrator.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Setup Notice", JOptionPane.WARNING_MESSAGE);
        }
    }
}
