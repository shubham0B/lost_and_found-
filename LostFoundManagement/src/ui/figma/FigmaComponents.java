package ui.figma;

import ui.components.RoundedPanel;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;

/**
 * Reusable Swing components matching Figma's React components:
 * StatCard, QuickCard, BarChart, DonutChart, HeroBanner, and FloatingCard.
 */
public class FigmaComponents {

    /**
     * Stat Card component (Total Lost, Total Found, Pending Claims, Returned).
     */
    public static class StatCard extends RoundedPanel {
        private final JLabel valueLabel;
        private final JLabel trendLabel;

        public StatCard(String label, String value, String iconSymbol, Color iconBg, Color iconFg, String trend) {
            super(14, Color.WHITE, FigmaTheme.LINE, 1);
            setLayout(new BorderLayout(14, 0));
            setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
            setPreferredSize(new Dimension(220, 96));

            // Icon square badge
            JPanel iconBox = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(iconBg);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                    g2.setColor(iconFg);
                    g2.setFont(new Font("Segoe UI Emoji", Font.BOLD, 18));
                    int sw = g2.getFontMetrics().stringWidth(iconSymbol);
                    int sh = g2.getFontMetrics().getAscent();
                    g2.drawString(iconSymbol, (getWidth() - sw) / 2, (getHeight() + sh) / 2 - 3);
                    g2.dispose();
                }
            };
            iconBox.setPreferredSize(new Dimension(46, 46));
            iconBox.setOpaque(false);

            JPanel textPanel = new JPanel();
            textPanel.setLayout(new javax.swing.BoxLayout(textPanel, javax.swing.BoxLayout.Y_AXIS));
            textPanel.setOpaque(false);

            JLabel lbl = new JLabel(label);
            lbl.setFont(FigmaTheme.FONT_SMALL);
            lbl.setForeground(FigmaTheme.MUTED);

            valueLabel = new JLabel(value);
            valueLabel.setFont(new Font("Inter", Font.BOLD, 22));
            valueLabel.setForeground(FigmaTheme.INK);

            trendLabel = new JLabel(trend != null ? trend : "");
            trendLabel.setFont(new Font("Inter", Font.PLAIN, 10));
            trendLabel.setForeground(FigmaTheme.GREEN);

            textPanel.add(lbl);
            textPanel.add(valueLabel);
            if (trend != null && !trend.isEmpty()) {
                textPanel.add(trendLabel);
            }

            add(iconBox, BorderLayout.WEST);
            add(textPanel, BorderLayout.CENTER);
        }

        public void setValue(String val) {
            valueLabel.setText(val);
        }

        public void setTrend(String trend) {
            if (trend != null && !trend.isEmpty()) {
                trendLabel.setText(trend);
                trendLabel.setVisible(true);
            } else {
                trendLabel.setText("");
                trendLabel.setVisible(false);
            }
        }
    }

    /**
     * Quick Action Card ("Report a lost item", "Report a found item", "Search all items").
     */
    public static class QuickCard extends RoundedPanel {
        public QuickCard(String title, String desc, String icon, Color iconBg, Color iconFg, Runnable onClick) {
            super(12, Color.WHITE, FigmaTheme.LINE, 1);
            setLayout(new BorderLayout(14, 0));
            setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
            setCursor(new Cursor(Cursor.HAND_CURSOR));

            JPanel iconBox = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(iconBg);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                    g2.setColor(iconFg);
                    g2.setFont(new Font("Segoe UI Emoji", Font.BOLD, 18));
                    int sw = g2.getFontMetrics().stringWidth(icon);
                    int sh = g2.getFontMetrics().getAscent();
                    g2.drawString(icon, (getWidth() - sw) / 2, (getHeight() + sh) / 2 - 3);
                    g2.dispose();
                }
            };
            iconBox.setPreferredSize(new Dimension(44, 44));
            iconBox.setOpaque(false);

            JPanel text = new JPanel();
            text.setLayout(new javax.swing.BoxLayout(text, javax.swing.BoxLayout.Y_AXIS));
            text.setOpaque(false);

            JLabel t = new JLabel(title);
            t.setFont(FigmaTheme.FONT_BODY_BOLD);
            t.setForeground(FigmaTheme.INK);

            JLabel d = new JLabel(desc);
            d.setFont(FigmaTheme.FONT_SMALL);
            d.setForeground(FigmaTheme.MUTED);

            text.add(t);
            text.add(d);

            JLabel chevron = new JLabel("›");
            chevron.setFont(new Font("Inter", Font.BOLD, 20));
            chevron.setForeground(FigmaTheme.MUTED_LIGHT);

            add(iconBox, BorderLayout.WEST);
            add(text, BorderLayout.CENTER);
            add(chevron, BorderLayout.EAST);

            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseClicked(java.awt.event.MouseEvent e) {
                    if (onClick != null) onClick.run();
                }
            });
        }
    }

    /**
     * Dual Bar Chart Component comparing monthly Lost vs Found items.
     */
    public static class BarChart extends RoundedPanel {
        private int lostVal = 12;
        private int foundVal = 8;

        public BarChart() {
            super(14, Color.WHITE, FigmaTheme.LINE, 1);
            setPreferredSize(new Dimension(320, 200));
        }

        public void setValues(int lost, int found) {
            this.lostVal = lost;
            this.foundVal = found;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            g2.setColor(FigmaTheme.INK);
            g2.setFont(FigmaTheme.FONT_SECTION);
            g2.drawString("Report Overview", 18, 28);

            g2.setFont(FigmaTheme.FONT_SMALL);
            g2.setColor(FigmaTheme.MUTED);
            g2.drawString("Monthly distribution", 18, 44);

            String[] months = {"Oct", "Nov", "Dec", "Jan", "Feb", "Mar"};
            int[][] sampleData = {
                    {32, 44}, {45, 31}, {38, 51}, {58, 46}, {49, 64}, {lostVal * 6, foundVal * 7}
            };

            int startX = 24;
            int baseY = 160;
            int groupWidth = (getWidth() - 48) / months.length;

            for (int i = 0; i < months.length; i++) {
                int cx = startX + i * groupWidth + groupWidth / 2;
                int h1 = Math.min(80, Math.max(10, sampleData[i][0]));
                int h2 = Math.min(80, Math.max(10, sampleData[i][1]));

                // Lost bar (Red/Coral)
                g2.setColor(new Color(0xF8, 0x71, 0x71));
                g2.fillRoundRect(cx - 10, baseY - h1, 8, h1, 4, 4);

                // Found bar (Blue)
                g2.setColor(FigmaTheme.BLUE);
                g2.fillRoundRect(cx + 2, baseY - h2, 8, h2, 4, 4);

                // Month label
                g2.setColor(FigmaTheme.MUTED);
                g2.setFont(new Font("Inter", Font.PLAIN, 10));
                int mw = g2.getFontMetrics().stringWidth(months[i]);
                g2.drawString(months[i], cx - mw / 2, baseY + 18);
            }

            // Legend
            g2.setColor(new Color(0xF8, 0x71, 0x71));
            g2.fillRect(getWidth() - 170, 20, 8, 8);
            g2.setColor(FigmaTheme.MUTED);
            g2.drawString("Lost", getWidth() - 156, 28);

            g2.setColor(FigmaTheme.BLUE);
            g2.fillRect(getWidth() - 110, 20, 8, 8);
            g2.setColor(FigmaTheme.MUTED);
            g2.drawString("Found", getWidth() - 96, 28);

            g2.dispose();
        }
    }

    /**
     * Donut Distribution Chart for Admin Dashboard.
     */
    public static class DonutChart extends RoundedPanel {
        private int foundCount = 24;
        private int lostCount = 18;

        public DonutChart() {
            super(14, Color.WHITE, FigmaTheme.LINE, 1);
            setPreferredSize(new Dimension(280, 200));
        }

        public void setCounts(int found, int lost) {
            this.foundCount = found;
            this.lostCount = lost;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            g2.setColor(FigmaTheme.INK);
            g2.setFont(FigmaTheme.FONT_SECTION);
            g2.drawString("Report Distribution", 18, 28);

            int total = foundCount + lostCount;
            if (total == 0) total = 1;

            int angleFound = (int) (((double) foundCount / total) * 360);
            int angleLost = 360 - angleFound;

            int cx = 80;
            int cy = 110;
            int r = 50;

            // Outer donut
            g2.setColor(FigmaTheme.BLUE);
            g2.fillArc(cx - r, cy - r, r * 2, r * 2, 0, angleFound);
            g2.setColor(FigmaTheme.NAVY);
            g2.fillArc(cx - r, cy - r, r * 2, r * 2, angleFound, angleLost);

            // Inner hole
            int holeR = 32;
            g2.setColor(Color.WHITE);
            g2.fillOval(cx - holeR, cy - holeR, holeR * 2, holeR * 2);

            // Center count
            g2.setColor(FigmaTheme.INK);
            g2.setFont(new Font("Inter", Font.BOLD, 15));
            String totalStr = String.valueOf(total);
            int tw = g2.getFontMetrics().stringWidth(totalStr);
            g2.drawString(totalStr, cx - tw / 2, cy + 4);

            // Legend labels on right
            int legX = 160;
            g2.setColor(FigmaTheme.BLUE);
            g2.fillOval(legX, 85, 8, 8);
            g2.setColor(FigmaTheme.INK);
            g2.setFont(FigmaTheme.FONT_BODY_BOLD);
            g2.drawString("Found: " + foundCount, legX + 14, 93);

            g2.setColor(FigmaTheme.NAVY);
            g2.fillOval(legX, 115, 8, 8);
            g2.setColor(FigmaTheme.INK);
            g2.drawString("Lost: " + lostCount, legX + 14, 123);

            g2.dispose();
        }
    }

    /**
     * Hero Banner with Navy Gradient matching Figma's `.welcome` component.
     */
    public static class HeroBanner extends JPanel {
        public HeroBanner(String eyebrow, String title, String subtitle, String buttonText, Runnable onButtonClick) {
            setLayout(new BorderLayout());
            setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
            setOpaque(false);

            JPanel textPanel = new JPanel();
            textPanel.setLayout(new javax.swing.BoxLayout(textPanel, javax.swing.BoxLayout.Y_AXIS));
            textPanel.setOpaque(false);

            JLabel eye = new JLabel(eyebrow.toUpperCase());
            eye.setFont(FigmaTheme.FONT_EYEBROW);
            eye.setForeground(new Color(0x93, 0xC5, 0xFD));

            JLabel tit = new JLabel(title);
            tit.setFont(FigmaTheme.FONT_TITLE);
            tit.setForeground(Color.WHITE);

            JLabel sub = new JLabel(subtitle);
            sub.setFont(FigmaTheme.FONT_BODY);
            sub.setForeground(new Color(0xCB, 0xD5, 0xE1));

            textPanel.add(eye);
            textPanel.add(javax.swing.Box.createVerticalStrut(4));
            textPanel.add(tit);
            textPanel.add(javax.swing.Box.createVerticalStrut(4));
            textPanel.add(sub);

            add(textPanel, BorderLayout.CENTER);

            if (buttonText != null) {
                JButton actionBtn = FigmaTheme.createButton(buttonText, "primary");
                actionBtn.addActionListener(e -> {
                    if (onButtonClick != null) onButtonClick.run();
                });
                JPanel btnBox = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 0, 10));
                btnBox.setOpaque(false);
                btnBox.add(actionBtn);
                add(btnBox, BorderLayout.EAST);
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Diagonal Navy gradient
            java.awt.GradientPaint gp = new java.awt.GradientPaint(
                    0, 0, FigmaTheme.NAVY, getWidth(), getHeight(), FigmaTheme.NAVY_CARD
            );
            g2.setPaint(gp);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);

            // Decorative ring
            g2.setColor(new Color(255, 255, 255, 14));
            g2.drawOval(getWidth() - 140, -40, 220, 220);
            g2.drawOval(getWidth() - 110, -10, 160, 160);

            g2.dispose();
            super.paintComponent(g);
        }
    }
}
