package util;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * Modern design system styling, colors, typography and UI factory methods.
 */
public class UITheme {

    // Primary & Accent Colors
    public static final Color NAVY_DARK = new Color(15, 23, 42);      // #0F172A (Sidebar / deep accents)
    public static final Color NAVY_PRIMARY = new Color(30, 41, 59);   // #1E293B (Headers / Cards)
    public static final Color NAVY_LIGHT = new Color(51, 65, 85);     // #334155
    public static final Color ACCENT_BLUE = new Color(37, 99, 235);   // #2563EB (Action buttons)
    public static final Color ACCENT_HOVER = new Color(29, 78, 216);  // #1D4ED8
    public static final Color ACCENT_SOFT = new Color(239, 246, 255); // #EFF6FF

    // Surfaces & Backgrounds
    public static final Color BG_MAIN = new Color(248, 250, 252);     // #F8FAFC
    public static final Color BG_CARD = Color.WHITE;
    public static final Color BORDER = new Color(226, 232, 240);       // #E2E8F0
    public static final Color BORDER_FOCUS = new Color(59, 130, 246);  // #3B82F6

    // Text Colors
    public static final Color TEXT_MAIN = new Color(15, 23, 42);      // #0F172A
    public static final Color TEXT_MUTED = new Color(100, 116, 139);   // #64748B
    public static final Color TEXT_LIGHT = new Color(148, 163, 184);  // #94A3B8

    // Status Colors
    public static final Color SUCCESS = new Color(16, 185, 129);       // #10B981 (Green)
    public static final Color SUCCESS_BG = new Color(236, 253, 245);
    public static final Color WARNING = new Color(245, 158, 11);       // #F59E0B (Amber/Orange)
    public static final Color WARNING_BG = new Color(254, 243, 199);
    public static final Color DANGER = new Color(239, 68, 68);         // #EF4444 (Red)
    public static final Color DANGER_BG = new Color(254, 242, 242);
    public static final Color PURPLE = new Color(147, 51, 234);
    public static final Color PURPLE_BG = new Color(250, 245, 255);

    // Typography
    public static final Font FONT_HEADER_LARGE = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font FONT_HEADER = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font FONT_SUBHEADER = new Font("Segoe UI", Font.BOLD, 15);
    public static final Font FONT_BODY_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_BADGE = new Font("Segoe UI", Font.BOLD, 11);

    /**
     * Styles a standard text input field with rounded padding and border.
     */
    public static void styleTextField(JTextField field) {
        field.setFont(FONT_BODY);
        field.setForeground(TEXT_MAIN);
        field.setBackground(Color.WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
    }

    /**
     * Styles a combo box selector.
     */
    public static void styleComboBox(JComboBox<?> box) {
        box.setFont(FONT_BODY);
        box.setForeground(TEXT_MAIN);
        box.setBackground(Color.WHITE);
        box.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
    }

    /**
     * Creates a styled modern button with rounded corners and hover effect.
     */
    public static JButton createPrimaryButton(String text) {
        return createButton(text, ACCENT_BLUE, Color.WHITE, ACCENT_HOVER);
    }

    public static JButton createSecondaryButton(String text) {
        return createButton(text, new Color(241, 245, 249), TEXT_MAIN, new Color(226, 232, 240));
    }

    public static JButton createSuccessButton(String text) {
        return createButton(text, SUCCESS, Color.WHITE, new Color(5, 150, 105));
    }

    public static JButton createDangerButton(String text) {
        return createButton(text, DANGER, Color.WHITE, new Color(220, 38, 38));
    }

    public static JButton createButton(String text, Color bg, Color fg, Color hoverBg) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed()) {
                    g2.setColor(hoverBg.darker());
                } else if (getModel().isRollover()) {
                    g2.setColor(hoverBg);
                } else {
                    g2.setColor(bg);
                }
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(FONT_BODY_BOLD);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setOpaque(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        return btn;
    }

    /**
     * Returns a colored rounded badge label for displaying item and claim statuses.
     */
    public static JLabel createStatusBadge(String status) {
        String displayStatus = status != null ? status.toUpperCase() : "UNKNOWN";
        Color bg = BG_CARD;
        Color fg = TEXT_MUTED;

        switch (displayStatus) {
            case "AVAILABLE":
            case "APPROVED":
                bg = SUCCESS_BG;
                fg = SUCCESS;
                break;
            case "PENDING":
            case "CLAIM_PENDING":
                bg = WARNING_BG;
                fg = WARNING;
                break;
            case "REJECTED":
            case "CLOSED":
                bg = DANGER_BG;
                fg = DANGER;
                break;
            case "RETURNED":
                bg = PURPLE_BG;
                fg = PURPLE;
                break;
            default:
                bg = new Color(241, 245, 249);
                fg = TEXT_MUTED;
                break;
        }

        final Color finalBg = bg;
        final Color finalFg = fg;

        JLabel badge = new JLabel(" " + displayStatus.replace("_", " ") + " ") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(finalBg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(finalFg);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        badge.setFont(FONT_BADGE);
        badge.setForeground(finalFg);
        badge.setOpaque(false);
        badge.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        badge.setHorizontalAlignment(JLabel.CENTER);
        return badge;
    }

    /**
     * Custom Table Renderer for JTable with alternating rows and modern cell padding.
     */
    public static void styleTable(JTable table) {
        table.setFont(FONT_BODY);
        table.setRowHeight(36);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(ACCENT_SOFT);
        table.setSelectionForeground(TEXT_MAIN);
        table.getTableHeader().setFont(FONT_BODY_BOLD);
        table.getTableHeader().setBackground(new Color(248, 250, 252));
        table.getTableHeader().setForeground(TEXT_MUTED);
        table.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER));
        table.getTableHeader().setPreferredSize(new Dimension(0, 38));

        DefaultTableCellRenderer defaultRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean isSel, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, val, isSel, hasFocus, row, col);
                if (!isSel) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(249, 250, 251));
                }
                setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                return c;
            }
        };
        table.setDefaultRenderer(Object.class, defaultRenderer);
    }
}
