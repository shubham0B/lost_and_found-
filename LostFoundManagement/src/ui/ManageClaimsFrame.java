package ui;

import dao.ClaimDAO;
import model.Claim;
import model.User;
import service.ClaimService;
import ui.components.PlaceholderTextField;
import ui.components.RoundedPanel;
import util.ExportUtil;
import util.SessionManager;
import util.UITheme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Screen 11: Manage Ownership Claims Screen
 * Allows Administrators to review student ownership proofs, approve/reject claims,
 * and finalize handovers through transactional database updates.
 */
public class ManageClaimsFrame extends JFrame {

    private final ClaimService claimService;
    private final Runnable onClaimProcessed;

    private JComboBox<String> statusFilter;
    private JTable claimsTable;
    private DefaultTableModel tableModel;
    private List<Claim> claimsList = new ArrayList<>();

    public ManageClaimsFrame() {
        this(null);
    }

    public ManageClaimsFrame(Runnable onClaimProcessed) {
        super("Manage Ownership Claims • Administration");
        this.claimService = new ClaimService();
        this.onClaimProcessed = onClaimProcessed;
        initComponents();
        loadClaims();
    }

    private void initComponents() {
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1040, 680);
        setMinimumSize(new Dimension(900, 580));
        setLocationRelativeTo(null);
        getContentPane().setBackground(UITheme.BG_MAIN);
        setLayout(new BorderLayout());

        // Header Panel
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Color.WHITE);
        top.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER),
                BorderFactory.createEmptyBorder(18, 28, 18, 28)
        ));

        JLabel title = new JLabel("Student Ownership Claims Verification");
        title.setFont(UITheme.FONT_HEADER);
        title.setForeground(UITheme.NAVY_DARK);

        JPanel headerActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        headerActions.setOpaque(false);
        JButton exportBtn = UITheme.createSecondaryButton("📥 Export CSV");
        exportBtn.addActionListener(e -> ExportUtil.exportTableToCSV(claimsTable, this, "claims_report.csv"));
        headerActions.add(exportBtn);

        top.add(title, BorderLayout.WEST);
        top.add(headerActions, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        // Center Content: Filter Bar + Table
        JPanel center = new JPanel(new BorderLayout(0, 14));
        center.setOpaque(false);
        center.setBorder(BorderFactory.createEmptyBorder(16, 24, 20, 24));

        // Filter Bar Card
        RoundedPanel filterCard = new RoundedPanel(14, Color.WHITE, UITheme.BORDER, 1);
        filterCard.setLayout(new FlowLayout(FlowLayout.LEFT, 16, 12));
        filterCard.setPreferredSize(new Dimension(0, 60));

        JLabel filterLbl = new JLabel("Filter Status:");
        filterLbl.setFont(UITheme.FONT_BODY_BOLD);
        filterLbl.setForeground(UITheme.TEXT_MAIN);

        statusFilter = new JComboBox<>(new String[]{"ALL CLAIMS", "PENDING", "APPROVED", "REJECTED"});
        UITheme.styleComboBox(statusFilter);
        statusFilter.addActionListener(e -> loadClaims());

        JButton refreshBtn = UITheme.createSecondaryButton("Refresh");
        refreshBtn.addActionListener(e -> loadClaims());

        filterCard.add(filterLbl);
        filterCard.add(statusFilter);
        filterCard.add(refreshBtn);
        center.add(filterCard, BorderLayout.NORTH);

        // Table Card
        RoundedPanel tableCard = new RoundedPanel(16, Color.WHITE, UITheme.BORDER, 1);
        tableCard.setLayout(new BorderLayout());
        tableCard.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        String[] cols = {"Claim ID", "Item ID", "Item Name", "Student Name", "Student ID", "Phone", "Claim Date", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        claimsTable = new JTable(tableModel);
        UITheme.styleTable(claimsTable);

        claimsTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    reviewSelectedClaim();
                }
            }
        });

        JScrollPane scroll = new JScrollPane(claimsTable);
        scroll.setBorder(null);
        tableCard.add(scroll, BorderLayout.CENTER);

        // Bottom Action Bar
        JPanel bottomActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        bottomActions.setOpaque(false);

        JButton reviewBtn = UITheme.createPrimaryButton("Review & Decide Claim");
        reviewBtn.addActionListener(e -> reviewSelectedClaim());

        JButton markReturnedBtn = UITheme.createButton("Mark Item as Handed Over / Returned", UITheme.PURPLE, Color.WHITE, new Color(126, 34, 206));
        markReturnedBtn.addActionListener(e -> markItemReturnedAction());

        bottomActions.add(markReturnedBtn);
        bottomActions.add(reviewBtn);
        tableCard.add(bottomActions, BorderLayout.SOUTH);

        center.add(tableCard, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
    }

    public void loadClaims() {
        String filter = (String) statusFilter.getSelectedItem();
        try {
            List<Claim> all = claimService.getAllClaims();
            claimsList.clear();

            for (Claim c : all) {
                if ("ALL CLAIMS".equals(filter) || c.getClaimStatus().equalsIgnoreCase(filter)) {
                    claimsList.add(c);
                }
            }

            tableModel.setRowCount(0);
            for (Claim c : claimsList) {
                tableModel.addRow(new Object[]{
                        c.getClaimId(),
                        c.getItemId(),
                        c.getItemName() != null ? c.getItemName() : "Item #" + c.getItemId(),
                        c.getUserName() != null ? c.getUserName() : "User #" + c.getUserId(),
                        c.getStudentId() != null ? c.getStudentId() : "N/A",
                        c.getUserPhone() != null ? c.getUserPhone() : "N/A",
                        c.getClaimDate(),
                        c.getClaimStatus()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to load claims: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void reviewSelectedClaim() {
        int r = claimsTable.getSelectedRow();
        if (r < 0 || r >= claimsList.size()) {
            JOptionPane.showMessageDialog(this, "Please select a claim from the table to review.", "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        Claim claim = claimsList.get(r);
        User admin = SessionManager.getCurrentUser();
        if (admin == null || !admin.isAdmin()) {
            JOptionPane.showMessageDialog(this, "Administrator session required.", "Unauthorized", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Display Detailed Claim Review Dialog
        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setPreferredSize(new Dimension(480, 360));

        JPanel info = new JPanel(new GridLayout(4, 2, 6, 4));
        info.add(new JLabel("Claim ID: " + claim.getClaimId()));
        info.add(new JLabel("Current Status: " + claim.getClaimStatus()));
        info.add(new JLabel("Target Item: " + (claim.getItemName() != null ? claim.getItemName() : "ID " + claim.getItemId())));
        info.add(new JLabel("Category: " + (claim.getItemCategory() != null ? claim.getItemCategory() : "N/A")));
        info.add(new JLabel("Claimant: " + claim.getUserName()));
        info.add(new JLabel("Student ID: " + claim.getStudentId()));
        info.add(new JLabel("Contact: " + claim.getUserPhone()));
        info.add(new JLabel("Email: " + claim.getUserEmail()));
        p.add(info, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(0, 4));
        JLabel proofLbl = new JLabel("Ownership Proof Description provided by Student:");
        proofLbl.setFont(UITheme.FONT_BODY_BOLD);
        JTextArea proofArea = new JTextArea(claim.getProofDescription());
        proofArea.setEditable(false);
        proofArea.setLineWrap(true);
        proofArea.setWrapStyleWord(true);
        proofArea.setBackground(new Color(248, 250, 252));
        proofArea.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        centerPanel.add(proofLbl, BorderLayout.NORTH);
        centerPanel.add(new JScrollPane(proofArea), BorderLayout.CENTER);
        p.add(centerPanel, BorderLayout.CENTER);

        JPanel remarksPanel = new JPanel(new BorderLayout(0, 4));
        JLabel remLbl = new JLabel("Administrator Remarks / Decision Notes:");
        remLbl.setFont(UITheme.FONT_BODY_BOLD);
        PlaceholderTextField remarksField = new PlaceholderTextField("Enter justification or verification remarks...");
        if (claim.getAdminRemarks() != null) {
            remarksField.setText(claim.getAdminRemarks());
        }
        remarksPanel.add(remLbl, BorderLayout.NORTH);
        remarksPanel.add(remarksField, BorderLayout.CENTER);
        p.add(remarksPanel, BorderLayout.SOUTH);

        Object[] options = {"Approve Claim", "Reject Claim", "Close"};
        int choice = JOptionPane.showOptionDialog(this, p, "Review Claim #" + claim.getClaimId(),
                JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE, null, options, options[2]);

        String remarks = remarksField.getText().trim();
        if (remarks.isEmpty()) {
            remarks = "Reviewed and decided by " + admin.getName();
        }

        if (choice == 0) { // Approve Claim
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Approving this claim will automatically reject competing pending claims for Item #" + claim.getItemId() +
                    "\nand update the item to CLAIM_PENDING for physical handover.\nProceed?",
                    "Confirm Claim Approval", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    boolean ok = claimService.approveClaim(claim.getClaimId(), claim.getItemId(), admin.getUserId(), remarks);
                    if (ok) {
                        JOptionPane.showMessageDialog(this, "Claim approved successfully via atomic transaction!", "Success", JOptionPane.INFORMATION_MESSAGE);
                        loadClaims();
                        if (onClaimProcessed != null) onClaimProcessed.run();
                    }
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(this, "Failed to approve claim: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        } else if (choice == 1) { // Reject Claim
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Reject this ownership claim?\nReason/remarks will be recorded in item history.",
                    "Confirm Claim Rejection", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    boolean ok = claimService.rejectClaim(claim.getClaimId(), claim.getItemId(), admin.getUserId(), remarks);
                    if (ok) {
                        JOptionPane.showMessageDialog(this, "Claim rejected.", "Success", JOptionPane.INFORMATION_MESSAGE);
                        loadClaims();
                        if (onClaimProcessed != null) onClaimProcessed.run();
                    }
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(this, "Failed to reject claim: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }

    private void markItemReturnedAction() {
        int r = claimsTable.getSelectedRow();
        if (r < 0 || r >= claimsList.size()) {
            JOptionPane.showMessageDialog(this, "Please select an approved claim row first to mark the item as returned.", "Selection Required", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        Claim claim = claimsList.get(r);
        User admin = SessionManager.getCurrentUser();
        if (admin == null || !admin.isAdmin()) return;

        String remarks = JOptionPane.showInputDialog(this,
                "Enter handover remarks (e.g. Verified student ID card and signature obtained):",
                "Handover Verification Completed");

        if (remarks != null) {
            try {
                boolean ok = claimService.markItemReturned(claim.getItemId(), admin.getUserId(), remarks);
                if (ok) {
                    JOptionPane.showMessageDialog(this,
                            "Item #" + claim.getItemId() + " has been marked as RETURNED!\nAudit history entry successfully logged.",
                            "Item Returned", JOptionPane.INFORMATION_MESSAGE);
                    loadClaims();
                    if (onClaimProcessed != null) onClaimProcessed.run();
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Transaction failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
