package ui;

import model.Item;
import ui.components.RoundedPanel;
import util.ImageUtil;
import util.MatchEngine;
import util.UITheme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;

/**
 * Dialog displaying automatic rule-based matches between Lost and Found items.
 */
public class MatchingSuggestionsDialog extends JDialog {

    private final Item targetItem;
    private final List<MatchEngine.MatchResult> matches;

    public MatchingSuggestionsDialog(JFrame parent, Item targetItem, List<MatchEngine.MatchResult> matches) {
        super(parent, "Smart Match Suggestions", true);
        this.targetItem = targetItem;
        this.matches = matches;
        initComponents();
    }

    private void initComponents() {
        setSize(650, 560);
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout());
        getContentPane().setBackground(UITheme.BG_MAIN);

        // Header Panel
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER),
                BorderFactory.createEmptyBorder(16, 24, 16, 24)
        ));

        JLabel title = new JLabel("Potential Matches for: " + (targetItem != null ? targetItem.getItemName() : ""));
        title.setFont(UITheme.FONT_SUBHEADER);
        title.setForeground(UITheme.NAVY_DARK);

        JLabel sub = new JLabel("Rule-based cross-referencing based on category, keywords, location and report date");
        sub.setFont(UITheme.FONT_SMALL);
        sub.setForeground(UITheme.TEXT_MUTED);

        header.add(title, BorderLayout.NORTH);
        header.add(sub, BorderLayout.SOUTH);
        add(header, BorderLayout.NORTH);

        // Match Results List Panel
        JPanel listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setOpaque(false);
        listPanel.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        if (matches == null || matches.isEmpty()) {
            JPanel emptyPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 40));
            emptyPanel.setOpaque(false);
            JLabel emptyLabel = new JLabel("<html><center><b>No direct match suggestions found at this time.</b><br>" +
                    "<span style='color:#64748B;'>As more students submit reports, matching candidates will appear here.</span></center></html>");
            emptyLabel.setFont(UITheme.FONT_BODY);
            emptyPanel.add(emptyLabel);
            listPanel.add(emptyPanel);
        } else {
            for (MatchEngine.MatchResult match : matches) {
                listPanel.add(createMatchCard(match));
                listPanel.add(Box.createVerticalStrut(12));
            }
        }

        JScrollPane scroll = new JScrollPane(listPanel);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(12);
        add(scroll, BorderLayout.CENTER);

        // Footer with Close Button
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 12));
        footer.setBackground(Color.WHITE);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER));
        JButton closeBtn = UITheme.createSecondaryButton("Close");
        closeBtn.addActionListener(e -> dispose());
        footer.add(closeBtn);
        add(footer, BorderLayout.SOUTH);
    }

    private JPanel createMatchCard(MatchEngine.MatchResult result) {
        Item item = result.getItem();
        RoundedPanel card = new RoundedPanel(14, Color.WHITE, UITheme.BORDER, 1);
        card.setLayout(new BorderLayout(14, 0));
        card.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        // Left photo
        JLabel photo = new JLabel();
        photo.setPreferredSize(new Dimension(80, 80));
        photo.setBorder(BorderFactory.createLineBorder(UITheme.BORDER, 1));
        photo.setIcon(ImageUtil.loadScaledImage(item.getImagePath(), 80, 80, item.getItemName()));
        card.add(photo, BorderLayout.WEST);

        // Center Details
        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setOpaque(false);

        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        titleRow.setOpaque(false);

        JLabel typeTag = new JLabel(" " + item.getItemType() + " ");
        typeTag.setFont(UITheme.FONT_BADGE);
        typeTag.setForeground(item.isLost() ? UITheme.WARNING : UITheme.SUCCESS);
        typeTag.setBorder(BorderFactory.createLineBorder(item.isLost() ? UITheme.WARNING : UITheme.SUCCESS, 1));

        JLabel nameLbl = new JLabel(item.getItemName());
        nameLbl.setFont(UITheme.FONT_BODY_BOLD);
        nameLbl.setForeground(UITheme.NAVY_DARK);

        titleRow.add(typeTag);
        titleRow.add(nameLbl);
        center.add(titleRow);
        center.add(Box.createVerticalStrut(4));

        JLabel locDate = new JLabel("📍 " + item.getLocation() + "  •  📅 " + item.getItemDate());
        locDate.setFont(UITheme.FONT_SMALL);
        locDate.setForeground(UITheme.TEXT_MUTED);
        center.add(locDate);
        center.add(Box.createVerticalStrut(4));

        JLabel reason = new JLabel("Match reason: " + result.getReason());
        reason.setFont(UITheme.FONT_SMALL);
        reason.setForeground(UITheme.ACCENT_BLUE);
        center.add(reason);

        card.add(center, BorderLayout.CENTER);

        // Right Score & Action
        JPanel right = new JPanel(new GridLayout(2, 1, 0, 4));
        right.setOpaque(false);
        right.setPreferredSize(new Dimension(110, 75));

        JLabel scoreBadge = new JLabel(result.getScore() + "% Match", JLabel.CENTER);
        scoreBadge.setFont(UITheme.FONT_BODY_BOLD);
        scoreBadge.setForeground(result.getScore() >= 60 ? UITheme.SUCCESS : UITheme.WARNING);

        JButton viewBtn = UITheme.createPrimaryButton("View Item");
        viewBtn.setFont(UITheme.FONT_SMALL);
        viewBtn.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        viewBtn.addActionListener(e -> {
            new ItemDetailsFrame(item).setVisible(true);
        });

        right.add(scoreBadge);
        right.add(viewBtn);
        card.add(right, BorderLayout.EAST);

        return card;
    }
}
