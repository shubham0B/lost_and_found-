package main;

import database.DBConnection;
import ui.figma.FigmaLoginFrame;
import ui.components.PlaceholderPasswordField;
import ui.components.PlaceholderTextField;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.GridLayout;

/**
 * Main application entry point for College Lost & Found Management System (FindIt).
 * Launches the modern Figma-converted desktop GUI integrated with MySQL database.
 */
public class Main {

    public static void main(String[] args) {
        // High DPI and antialiasing configuration
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                System.err.println("Could not apply system look and feel: " + e.getMessage());
            }

            // Quick database connection verification
            String connError = DBConnection.testConnection();
            if (connError != null) {
                System.err.println("[Main] Database connection notice: " + connError);
                System.out.println("[Main] Note: You can configure database credentials from the login screen or database.properties.");
            }

            // Launch Figma Design UI
            FigmaLoginFrame loginFrame = new FigmaLoginFrame();
            loginFrame.setVisible(true);
        });
    }

    private static void promptDatabaseConfig(String errorMsg) {
        PlaceholderTextField hostField = new PlaceholderTextField(DBConnection.getHost());
        PlaceholderTextField portField = new PlaceholderTextField(DBConnection.getPort());
        PlaceholderTextField dbField = new PlaceholderTextField(DBConnection.getDbName());
        PlaceholderTextField userField = new PlaceholderTextField(DBConnection.getUser());
        PlaceholderPasswordField passField = new PlaceholderPasswordField("MySQL Password");
        passField.setText(DBConnection.getPassword());

        JPanel p = new JPanel(new GridLayout(6, 2, 8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        p.add(new JLabel("MySQL Host:"));
        p.add(hostField);
        p.add(new JLabel("MySQL Port:"));
        p.add(portField);
        p.add(new JLabel("Database Name:"));
        p.add(dbField);
        p.add(new JLabel("Username:"));
        p.add(userField);
        p.add(new JLabel("Password:"));
        p.add(passField);

        int choice = JOptionPane.showConfirmDialog(null, p,
                "MySQL Database Configuration Notice", JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE);

        if (choice == JOptionPane.OK_OPTION) {
            DBConnection.configure(
                    hostField.getText().trim(),
                    portField.getText().trim(),
                    dbField.getText().trim(),
                    userField.getText().trim(),
                    new String(passField.getPassword())
            );
            String retryError = DBConnection.testConnection();
            if (retryError == null) {
                JOptionPane.showMessageDialog(null, "Database connected successfully!", "Connection Established", JOptionPane.INFORMATION_MESSAGE);
            }
        }
    }
}
