package ui;

import model.Item;
import model.User;
import ui.components.RoundedPanel;
import ui.figma.FigmaTheme;
import util.ExportUtil;
import util.ImageUtil;
import util.MatchEngine;
import util.SessionManager;
import util.UITheme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;

/**
 * Screen 8: Item Details Screen
 * Displays complete item information, image, status, privacy-protected reporting info,
 * and quick actions (Claim, Match Suggestions).
 */
public class ItemDetailsFrame extends JFrame {

    private final Item item;
    private final Runnable onClaimSubmitted;

    public ItemDetailsFrame(Item item) {
        this(item, null);
    }

    public ItemDetailsFrame(Item item, Runnable onClaimSubmitted) {
        super("Item Details #" + (item != null ? item.getItemId() : ""));
        this.item = item;
        this.onClaimSubmitted = onClaimSubmitted;
        initComponents();
    }

    private void initComponents() {
        if (item == null) {
            dispose();
            return;
        }

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(700, 680);
        setMinimumSize(new Dimension(640, 600));
        setLocationRelativeTo(null);
        getContentPane().setBackground(UITheme.BG_MAIN);
        setLayout(new BorderLayout());

        JPanel centerWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        centerWrapper.setOpaque(false);

        RoundedPanel card = new RoundedPanel(20, Color.WHITE, UITheme.BORDER, 1);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));
        card.setPreferredSize(new Dimension(620, 590));

        // Top Row: Type Tag + Status Badge
        JPanel headerRow = new JPanel(new BorderLayout());
        headerRow.setOpaque(false);

        JLabel typeTag = new JLabel(" " + item.getItemType() + " ITEM #" + item.getItemId() + " ");
        typeTag.setFont(UITheme.FONT_BODY_BOLD);
        typeTag.setForeground(item.isLost() ? UITheme.WARNING : UITheme.SUCCESS);
        typeTag.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(item.isLost() ? UITheme.WARNING : UITheme.SUCCESS, 1),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)
        ));

        JLabel statusBadge = UITheme.createStatusBadge(item.getStatus());

        headerRow.add(typeTag, BorderLayout.WEST);
        headerRow.add(statusBadge, BorderLayout.EAST);
        card.add(headerRow);
        card.add(Box.createVerticalStrut(16));

        // Item Name
        JLabel nameLabel = new JLabel(item.getItemName());
        nameLabel.setFont(UITheme.FONT_HEADER);
        nameLabel.setForeground(UITheme.NAVY_DARK);
        card.add(nameLabel);
        card.add(Box.createVerticalStrut(16));

        // Center split: Left photo, Right metadata
        JPanel bodySplit = new JPanel(new BorderLayout(20, 0));
        bodySplit.setOpaque(false);

        JLabel photoLabel = new JLabel();
        photoLabel.setPreferredSize(new Dimension(220, 220));
        photoLabel.setBorder(BorderFactory.createLineBorder(UITheme.BORDER, 1));
        photoLabel.setIcon(ImageUtil.loadScaledImage(item.getImagePath(), 220, 220, item.getItemName()));
        photoLabel.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        photoLabel.setToolTipText("Click to view full-resolution image");
        photoLabel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                FigmaTheme.showImageLightbox(ItemDetailsFrame.this, item.getImagePath(), item.getItemName());
            }
        });

        JPanel metaPanel = new JPanel(new GridLayout(4, 1, 0, 10));
        metaPanel.setOpaque(false);

        metaPanel.add(createInfoLine("Category:", item.getCategory()));
        metaPanel.add(createInfoLine(item.isLost() ? "Lost Location:" : "Found Location:", item.getLocation()));
        metaPanel.add(createInfoLine("Date Reported:", item.getItemDate() != null ? item.getItemDate().toString() : "N/A"));

        // Privacy rule: show submitter info safely
        User currentUser = SessionManager.getCurrentUser();
        boolean isPrivileged = currentUser != null && (currentUser.isAdmin() || currentUser.getUserId() == item.getUserId());
        String reporterInfo = isPrivileged
                ? (item.getUserName() != null ? item.getUserName() + " (" + item.getUserPhone() + ")" : "Registered User")
                : (item.getUserName() != null ? item.getUserName() + " (" + (item.getUserDepartment() != null ? item.getUserDepartment() : "Student") + ")" : "Campus Community Member");

        metaPanel.add(createInfoLine("Reported By:", reporterInfo));

        bodySplit.add(photoLabel, BorderLayout.WEST);
        bodySplit.add(metaPanel, BorderLayout.CENTER);
        card.add(bodySplit);
        card.add(Box.createVerticalStrut(18));

        // Description box
        JLabel descHeader = new JLabel("Description & Details:");
        descHeader.setFont(UITheme.FONT_BODY_BOLD);
        descHeader.setForeground(UITheme.TEXT_MAIN);
        card.add(descHeader);
        card.add(Box.createVerticalStrut(6));

        JTextArea descArea = new JTextArea(item.getDescription() != null ? item.getDescription() : "No additional description provided.");
        descArea.setEditable(false);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setFont(UITheme.FONT_BODY);
        descArea.setBackground(new Color(248, 250, 252));
        descArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JScrollPane descScroll = new JScrollPane(descArea);
        descScroll.setPreferredSize(new Dimension(560, 90));
        descScroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER, 1));
        card.add(descScroll);
        card.add(Box.createVerticalStrut(20));

        // Bottom Actions
        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionRow.setOpaque(false);

        // Smart Match Suggestion button
        JButton matchBtn = UITheme.createSecondaryButton("🔍 View Similar Matches");
        matchBtn.addActionListener(e -> {
            List<MatchEngine.MatchResult> matches = MatchEngine.findMatches(item);
            new MatchingSuggestionsDialog(this, item, matches).setVisible(true);
        });
        actionRow.add(matchBtn);

        // Locker Custody Tag button (for found items or admin)
        if (item.isFound() || (currentUser != null && currentUser.isAdmin())) {
            JButton tagBtn = UITheme.createSecondaryButton("🏷️ Locker Tag");
            tagBtn.setToolTipText("Print physical vault locker custody slip");
            tagBtn.addActionListener(e -> ExportUtil.printLockerTag(item, this));
            actionRow.add(tagBtn);
        }

        // Handover Receipt button (for returned items or admin)
        if ("RETURNED".equalsIgnoreCase(item.getStatus()) || (currentUser != null && currentUser.isAdmin())) {
            JButton slipBtn = UITheme.createSecondaryButton("📄 Handover Slip");
            slipBtn.setToolTipText("Print official property return receipt");
            slipBtn.addActionListener(e -> ExportUtil.printHandoverReceipt(item, item.getUserName(), "Campus Registry", "Verified in person", this));
            actionRow.add(slipBtn);
        }

        // Claim button (Available for FOUND items in AVAILABLE state when logged in student is not the submitter)
        if (currentUser != null && currentUser.isStudent() && item.isFound() && item.isClaimable() && item.getUserId() != currentUser.getUserId()) {
            JButton claimBtn = UITheme.createPrimaryButton("Submit Ownership Claim");
            claimBtn.addActionListener(e -> {
                new ClaimFrame(item, () -> {
                    if (onClaimSubmitted != null) onClaimSubmitted.run();
                    dispose();
                }).setVisible(true);
            });
            actionRow.add(claimBtn);
        }

        JButton closeBtn = UITheme.createSecondaryButton("Close");
        closeBtn.addActionListener(e -> dispose());
        actionRow.add(closeBtn);

        card.add(actionRow);

        centerWrapper.add(card);
        add(new JScrollPane(centerWrapper), BorderLayout.CENTER);
    }

    private JPanel createInfoLine(String label, String value) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        p.setOpaque(false);
        JLabel lbl = new JLabel(label);
        lbl.setFont(UITheme.FONT_BODY_BOLD);
        lbl.setForeground(UITheme.TEXT_MUTED);
        JLabel val = new JLabel(value);
        val.setFont(UITheme.FONT_BODY);
        val.setForeground(UITheme.TEXT_MAIN);
        p.add(lbl);
        p.add(val);
        return p;
    }
}
