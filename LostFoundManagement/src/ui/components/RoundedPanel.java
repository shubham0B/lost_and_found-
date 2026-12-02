package ui.components;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;

/**
 * Modern rounded card panel with anti-aliasing and optional subtle border.
 */
public class RoundedPanel extends JPanel {

    private int cornerRadius;
    private Color backgroundColor;
    private Color borderColor;
    private int borderWidth;

    public RoundedPanel() {
        this(16, Color.WHITE, new Color(226, 232, 240), 1);
    }

    public RoundedPanel(int radius) {
        this(radius, Color.WHITE, new Color(226, 232, 240), 1);
    }

    public RoundedPanel(int radius, Color bg) {
        this(radius, bg, null, 0);
    }

    public RoundedPanel(int radius, Color bg, Color border, int borderWidth) {
        super();
        this.cornerRadius = radius;
        this.backgroundColor = bg;
        this.borderColor = border;
        this.borderWidth = borderWidth;
        setOpaque(false);
    }

    public RoundedPanel(LayoutManager layout, int radius, Color bg) {
        super(layout);
        this.cornerRadius = radius;
        this.backgroundColor = bg;
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Dimension arcs = new Dimension(cornerRadius, cornerRadius);
        int width = getWidth();
        int height = getHeight();

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Fill background
        if (backgroundColor != null) {
            g2.setColor(backgroundColor);
            g2.fillRoundRect(0, 0, width - 1, height - 1, arcs.width, arcs.height);
        }

        // Draw border if set
        if (borderColor != null && borderWidth > 0) {
            g2.setColor(borderColor);
            for (int i = 0; i < borderWidth; i++) {
                g2.drawRoundRect(i, i, width - 1 - (i * 2), height - 1 - (i * 2), arcs.width, arcs.height);
            }
        }

        g2.dispose();
    }

    public void setBackgroundColor(Color bg) {
        this.backgroundColor = bg;
        repaint();
    }

    public void setBorderColor(Color border) {
        this.borderColor = border;
        repaint();
    }
}
