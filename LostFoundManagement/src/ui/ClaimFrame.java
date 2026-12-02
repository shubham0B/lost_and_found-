package ui;

import model.Item;
import model.User;
import service.ClaimService;
import ui.components.PlaceholderTextField;
import ui.components.RoundedPanel;
import util.SessionManager;
import util.UITheme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;

/**
 * Screen 9: Claim Item Screen
 * Form for students to submit proof of ownership for a recovered item.
 */
public class ClaimFrame extends JFrame {

    private final Item targetItem;
    private final ClaimService claimService;
    private final Runnable onSuccess;

    private JTextArea proofArea;
    private PlaceholderTextField identifyingField;

    public ClaimFrame(Item targetItem, Runnable onSuccess) {
        super("Submit Ownership Claim • Item #" + (targetItem != null ? targetItem.getItemId() : ""));
        this.targetItem = targetItem;
        this.claimService = new ClaimService();
        this.onSuccess = onSuccess;
        initComponents();
    }

    private void initComponents() {
        if (targetItem == null) {
            dispose();
            return;
        }

        User user = SessionManager.getCurrentUser();
        if (user == null) {
            JOptionPane.showMessageDialog(this, "You must be logged in to claim an item.", "Login Required", JOptionPane.WARNING_MESSAGE);
            dispose();
            return;
        }

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(560, 680);
        setMinimumSize(new Dimension(500, 600));
        setLocationRelativeTo(null);
        getContentPane().setBackground(UITheme.BG_MAIN);
        setLayout(new BorderLayout());

        JPanel centerWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        centerWrapper.setOpaque(false);

        RoundedPanel card = new RoundedPanel(20, Color.WHITE, UITheme.BORDER, 1);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));
        card.setPreferredSize(new Dimension(480, 600));

        // Header
        JLabel title = new JLabel("Ownership Verification Claim");
        title.setFont(UITheme.FONT_HEADER);
        title.setForeground(UITheme.NAVY_DARK);
        card.add(title);
        card.add(Box.createVerticalStrut(4));

        JLabel sub = new JLabel("Claims are reviewed by Campus Security before physical handover");
        sub.setFont(UITheme.FONT_BODY);
        sub.setForeground(UITheme.TEXT_MUTED);
        card.add(sub);
        card.add(Box.createVerticalStrut(16));

        // Item Summary Box
        JPanel summaryBox = new JPanel(new GridLayout(2, 2, 8, 4));
        summaryBox.setBackground(new Color(248, 250, 252));
        summaryBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER, 1),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        summaryBox.add(createMiniLabel("Item:", targetItem.getItemName()));
        summaryBox.add(createMiniLabel("Category:", targetItem.getCategory()));
        summaryBox.add(createMiniLabel("Found At:", targetItem.getLocation()));
        summaryBox.add(createMiniLabel("Date Found:", targetItem.getItemDate().toString()));
        card.add(summaryBox);
        card.add(Box.createVerticalStrut(16));

        // Claimant Info Box (Read-only)
        JPanel claimantBox = new JPanel(new GridLayout(2, 2, 8, 4));
        claimantBox.setBackground(UITheme.ACCENT_SOFT);
        claimantBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(191, 219, 254), 1),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        claimantBox.add(createMiniLabel("Claimant:", user.getName()));
        claimantBox.add(createMiniLabel("Student ID:", user.getStudentId() != null ? user.getStudentId() : "N/A"));
        claimantBox.add(createMiniLabel("Dept:", user.getDepartment()));
        claimantBox.add(createMiniLabel("Email:", user.getEmail()));
        card.add(claimantBox);
        card.add(Box.createVerticalStrut(16));

        // Ownership Proof Text Area
        JLabel proofLabel = new JLabel("Ownership Proof Description *");
        proofLabel.setFont(UITheme.FONT_BODY_BOLD);
        proofLabel.setForeground(UITheme.TEXT_MAIN);
        card.add(proofLabel);
        card.add(Box.createVerticalStrut(6));

        proofArea = new JTextArea(4, 20);
        proofArea.setFont(UITheme.FONT_BODY);
        proofArea.setLineWrap(true);
        proofArea.setWrapStyleWord(true);
        proofArea.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        JScrollPane proofScroll = new JScrollPane(proofArea);
        proofScroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER, 1));
        card.add(proofScroll);
        card.add(Box.createVerticalStrut(12));

        // Additional Identifying Details
        JLabel idLabel = new JLabel("Specific Identifiers (Serial #, Wallpaper, Markings, etc.)");
        idLabel.setFont(UITheme.FONT_BODY_BOLD);
        idLabel.setForeground(UITheme.TEXT_MAIN);
        card.add(idLabel);
        card.add(Box.createVerticalStrut(6));

        identifyingField = new PlaceholderTextField("e.g. Passcode pattern, receipt invoice #, initial engraved");
        card.add(identifyingField);
        card.add(Box.createVerticalStrut(20));

        // Actions
        JPanel actionPanel = new JPanel(new GridLayout(1, 2, 12, 0));
        actionPanel.setOpaque(false);

        JButton cancelBtn = UITheme.createSecondaryButton("Cancel");
        cancelBtn.addActionListener(e -> dispose());

        JButton submitBtn = UITheme.createPrimaryButton("Submit Claim");
        submitBtn.addActionListener(e -> handleSubmit());

        actionPanel.add(cancelBtn);
        actionPanel.add(submitBtn);
        card.add(actionPanel);

        centerWrapper.add(card);
        add(new JScrollPane(centerWrapper), BorderLayout.CENTER);
    }

    private JLabel createMiniLabel(String key, String val) {
        JLabel l = new JLabel("<html><span style='color:#64748B;'><b>" + key + "</b></span> " + val + "</html>");
        l.setFont(UITheme.FONT_SMALL);
        return l;
    }

    private void handleSubmit() {
        User user = SessionManager.getCurrentUser();
        if (user == null) {
            JOptionPane.showMessageDialog(this, "Session expired. Please log in again.", "Error", JOptionPane.ERROR_MESSAGE);
            dispose();
            return;
        }

        String proof = proofArea.getText();
        String extra = identifyingField.getText();

        if (proof == null || proof.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please describe your proof of ownership.", "Missing Information", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String completeProof = proof.trim();
        if (extra != null && !extra.trim().isEmpty()) {
            completeProof += "\n[Specific Identifiers]: " + extra.trim();
        }

        try {
            boolean success = claimService.submitClaim(targetItem.getItemId(), user.getUserId(), completeProof);
            if (success) {
                JOptionPane.showMessageDialog(this,
                        "Ownership claim submitted successfully!\n" +
                        "Campus administrators will review your claim details and notify you.",
                        "Claim Submitted", JOptionPane.INFORMATION_MESSAGE);
                if (onSuccess != null) {
                    onSuccess.run();
                }
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to submit claim. Please try again.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Claim Notice", JOptionPane.WARNING_MESSAGE);
        }
    }
}
