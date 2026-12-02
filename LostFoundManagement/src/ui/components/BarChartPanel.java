package ui.components;

import util.UITheme;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;

/**
 * Pure Java 2D lightweight bar chart component for displaying visual statistics on the Admin Dashboard.
 */
public class BarChartPanel extends RoundedPanel {

    public static class BarItem {
        String label;
        int value;
        Color color;

        public BarItem(String label, int value, Color color) {
            this.label = label;
            this.value = value;
            this.color = color;
        }
    }

    private final List<BarItem> items = new ArrayList<>();
    private String title = "Distribution Overview";

    public BarChartPanel(String title) {
        super(16, Color.WHITE, UITheme.BORDER, 1);
        this.title = title;
        setPreferredSize(new Dimension(380, 220));
    }

    public void setBars(List<BarItem> newItems) {
        this.items.clear();
        if (newItems != null) {
            this.items.addAll(newItems);
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int padX = 24;
        int padY = 20;

        // Title
        g2.setColor(UITheme.TEXT_MAIN);
        g2.setFont(UITheme.FONT_SUBHEADER);
        g2.drawString(title, padX, padY + 14);

        if (items.isEmpty()) {
            g2.setColor(UITheme.TEXT_MUTED);
            g2.setFont(UITheme.FONT_BODY);
            g2.drawString("No statistics recorded yet.", padX, padY + 60);
            g2.dispose();
            return;
        }

        // Calculate max value
        int maxVal = 1;
        for (BarItem b : items) {
            if (b.value > maxVal) maxVal = b.value;
        }

        int startY = padY + 45;
        int barHeight = 22;
        int spacing = 16;
        int availableWidth = getWidth() - (padX * 2) - 130;

        for (int i = 0; i < items.size(); i++) {
            BarItem item = items.get(i);
            int y = startY + i * (barHeight + spacing);

            // Label
            g2.setFont(UITheme.FONT_BODY_BOLD);
            g2.setColor(UITheme.TEXT_MAIN);
            g2.drawString(item.label, padX, y + 16);

            // Bar background track
            int trackX = padX + 110;
            g2.setColor(new Color(241, 245, 249));
            g2.fillRoundRect(trackX, y, availableWidth, barHeight, 8, 8);

            // Active bar
            int barWidth = (int) (((double) item.value / maxVal) * availableWidth);
            if (barWidth > 0) {
                g2.setColor(item.color != null ? item.color : UITheme.ACCENT_BLUE);
                g2.fillRoundRect(trackX, y, Math.max(barWidth, 8), barHeight, 8, 8);
            }

            // Value text
            g2.setColor(UITheme.TEXT_MUTED);
            g2.setFont(UITheme.FONT_BODY_BOLD);
            g2.drawString(String.valueOf(item.value), trackX + availableWidth + 12, y + 16);
        }

        g2.dispose();
    }
}
