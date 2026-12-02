package ui.components;

import util.UITheme;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;

/**
 * Modern dashboard statistic card with count, title and accent badge.
 */
public class StatCard extends RoundedPanel {

    private final JLabel valLabel;
    private final JLabel titleLabel;

    public StatCard(String title, String initialValue, Color accentColor, String iconSymbol) {
        super(16, Color.WHITE, UITheme.BORDER, 1);
        setLayout(new BorderLayout(15, 0));
        setPreferredSize(new Dimension(210, 100));
        setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        // Left Icon Badge
        JPanel iconPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(accentColor.getRed(), accentColor.getGreen(), accentColor.getBlue(), 35));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.setColor(accentColor);
                g2.setFont(new Font("Segoe UI Emoji", Font.BOLD, 22));
                int strW = g2.getFontMetrics().stringWidth(iconSymbol);
                int strH = g2.getFontMetrics().getAscent();
                g2.drawString(iconSymbol, (getWidth() - strW) / 2, (getHeight() + strH) / 2 - 4);
                g2.dispose();
            }
        };
        iconPanel.setPreferredSize(new Dimension(54, 54));
        iconPanel.setOpaque(false);

        // Right Text Info
        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 2));
        textPanel.setOpaque(false);

        valLabel = new JLabel(initialValue);
        valLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        valLabel.setForeground(UITheme.TEXT_MAIN);

        titleLabel = new JLabel(title);
        titleLabel.setFont(UITheme.FONT_SMALL);
        titleLabel.setForeground(UITheme.TEXT_MUTED);

        textPanel.add(valLabel);
        textPanel.add(titleLabel);

        add(iconPanel, BorderLayout.WEST);
        add(textPanel, BorderLayout.CENTER);
    }

    public void setValue(String value) {
        valLabel.setText(value);
    }

    public void setTitle(String title) {
        titleLabel.setText(title);
    }
}
