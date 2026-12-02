package ui.figma;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;

/**
 * Design system theme extracted directly from the Figma Make design tokens & CSS.
 */
public class FigmaTheme {

    // Primary & Accent Colors from Figma CSS :root
    public static final Color BLUE = new Color(0x25, 0x63, 0xEB);         // #2563eb
    public static final Color BLUE_DARK = new Color(0x1D, 0x4E, 0xD8);    // #1d4ed8
    public static final Color BLUE_LIGHT = new Color(0xEF, 0xF6, 0xFF);   // #eff6ff
    public static final Color BLUE_BORDER = new Color(0xBF, 0xDB, 0xFE);  // #bfdbfe
    public static final Color NAVY = new Color(0x17, 0x25, 0x54);         // #172554
    public static final Color NAVY_CARD = new Color(0x1C, 0x34, 0x74);    // #1c3474
    public static final Color INK = new Color(0x0F, 0x17, 0x2A);          // #0f172a
    public static final Color MUTED = new Color(0x64, 0x74, 0x8B);        // #64748b
    public static final Color MUTED_LIGHT = new Color(0x94, 0xA3, 0xB8);  // #94a3b8
    public static final Color BG = new Color(0xF7, 0xF9, 0xFC);           // #f7f9fc
    public static final Color LINE = new Color(0xE6, 0xEB, 0xF2);         // #e6ebf2
    public static final Color INPUT_BORDER = new Color(0xDB, 0xE2, 0xEC); // #dbe2ec

    // Status Colors from Figma
    public static final Color GREEN = new Color(0x16, 0xA3, 0x4A);        // #16a34a
    public static final Color GREEN_BG = new Color(0xEC, 0xFD, 0xF3);     // #ecfdf3
    public static final Color GREEN_TEXT = new Color(0x15, 0x80, 0x3D);   // #15803d

    public static final Color AMBER = new Color(0xF5, 0x9E, 0x0B);        // #f59e0b
    public static final Color AMBER_BG = new Color(0xFF, 0xF7, 0xE6);     // #fff7e6
    public static final Color AMBER_TEXT = new Color(0xA5, 0x5B, 0x08);   // #a55b08

    public static final Color RED = new Color(0xDC, 0x26, 0x26);          // #dc2626
    public static final Color RED_BG = new Color(0xFE, 0xF2, 0xF2);       // #fef2f2
    public static final Color RED_TEXT = new Color(0xB9, 0x1C, 0x1C);     // #b91c1c

    public static final Color VIOLET = new Color(0x8B, 0x5C, 0xF6);       // #8b5cf6
    public static final Color VIOLET_BG = new Color(0xF5, 0xF3, 0xFF);   // #f5f3ff

    // Typography (Inter / Segoe UI hierarchy)
    public static final Font FONT_LOGO = new Font("Inter", Font.BOLD, 22);
    public static final Font FONT_HERO = new Font("Inter", Font.BOLD, 36);
    public static final Font FONT_TITLE = new Font("Inter", Font.BOLD, 22);
    public static final Font FONT_SUBTITLE = new Font("Inter", Font.BOLD, 16);
    public static final Font FONT_SECTION = new Font("Inter", Font.BOLD, 14);
    public static final Font FONT_BODY_BOLD = new Font("Inter", Font.BOLD, 12);
    public static final Font FONT_BODY = new Font("Inter", Font.PLAIN, 12);
    public static final Font FONT_SMALL = new Font("Inter", Font.PLAIN, 11);
    public static final Font FONT_EYEBROW = new Font("Inter", Font.BOLD, 10);

    /**
     * Creates the exact FindIt brand logo panel.
     */
    public static JPanel createLogo(boolean inverse) {
        JPanel logoPanel = new JPanel();
        logoPanel.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 0));
        logoPanel.setOpaque(false);

        // Logo Mark (Blue rounded icon with pin & cyan dot)
        JPanel iconMark = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BLUE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);

                // Cyan accent dot
                g2.setColor(new Color(0x93, 0xC5, 0xFD));
                g2.fillOval(getWidth() - 9, 5, 5, 5);

                // Center pin symbol
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI Emoji", Font.BOLD, 14));
                g2.drawString("📍", 7, 21);
                g2.dispose();
            }
        };
        iconMark.setPreferredSize(new Dimension(32, 32));
        iconMark.setOpaque(false);

        JLabel brandText = new JLabel(inverse
                ? "<html><span style='color:white; font-size:16px; font-weight:800;'>Find</span><span style='color:#60A5FA; font-size:16px; font-weight:800;'>It</span></html>"
                : "<html><span style='color:#172554; font-size:16px; font-weight:800;'>Find</span><span style='color:#2563EB; font-size:16px; font-weight:800;'>It</span></html>");
        brandText.setFont(FONT_LOGO);

        logoPanel.add(iconMark);
        logoPanel.add(brandText);
        return logoPanel;
    }

    /**
     * Creates a styled pill status badge matching the Figma Badge component.
     */
    public static JLabel createBadge(String label, String tone) {
        String key = tone != null ? tone.toLowerCase() : label.toLowerCase().replace(" ", "-");
        Color bg = BG;
        Color fg = MUTED;

        if (key.contains("lost") || key.contains("rejected") || key.contains("danger")) {
            bg = RED_BG;
            fg = RED_TEXT;
        } else if (key.contains("found") || key.contains("approved") || key.contains("matched") || key.contains("active") || key.contains("returned")) {
            bg = GREEN_BG;
            fg = GREEN_TEXT;
        } else if (key.contains("pending") || key.contains("claim-pending")) {
            bg = AMBER_BG;
            fg = AMBER_TEXT;
        } else if (key.contains("neutral") || key.contains("searching") || key.contains("unclaimed")) {
            bg = new Color(0xF1, 0xF5, 0xF9);
            fg = new Color(0x52, 0x61, 0x75);
        } else {
            bg = BLUE_LIGHT;
            fg = BLUE;
        }

        final Color finalBg = bg;
        final Color finalFg = fg;

        JLabel badge = new JLabel("  " + label + "  ") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(finalBg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 99, 99);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        badge.setFont(new Font("Inter", Font.BOLD, 10));
        badge.setForeground(finalFg);
        badge.setOpaque(false);
        badge.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        return badge;
    }

    /**
     * Creates a Figma styled button (primary, secondary, or outline).
     */
    public static JButton createButton(String text, String kind) {
        Color bg = BLUE;
        Color fg = Color.WHITE;
        Color hover = BLUE_DARK;
        Color borderColor = null;

        if ("secondary".equalsIgnoreCase(kind)) {
            bg = new Color(0xF1, 0xF5, 0xF9);
            fg = new Color(0x33, 0x41, 0x55);
            hover = new Color(0xE2, 0xE8, 0xF0);
            borderColor = new Color(0xE2, 0xE8, 0xF0);
        } else if ("outline".equalsIgnoreCase(kind)) {
            bg = Color.WHITE;
            fg = NAVY;
            hover = new Color(0xF8, 0xFB, 0xFF);
            borderColor = new Color(0xD9, 0xE1, 0xEC);
        } else if ("danger".equalsIgnoreCase(kind)) {
            bg = RED_BG;
            fg = RED;
            hover = new Color(0xFE, 0xE2, 0xE2);
            borderColor = new Color(0xFE, 0xCA, 0xCA);
        } else if ("success".equalsIgnoreCase(kind)) {
            bg = GREEN;
            fg = Color.WHITE;
            hover = new Color(0x15, 0x80, 0x3D);
        }

        final Color finalBg = bg;
        final Color finalFg = fg;
        final Color finalHover = hover;
        final Color finalBorder = borderColor;

        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed()) {
                    g2.setColor(finalHover.darker());
                } else if (getModel().isRollover()) {
                    g2.setColor(finalHover);
                } else {
                    g2.setColor(finalBg);
                }
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);

                if (finalBorder != null) {
                    g2.setColor(finalBorder);
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };

        btn.setFont(FONT_BODY_BOLD);
        btn.setForeground(finalFg);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setOpaque(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 16));
        return btn;
    }

    /**
     * Styles a text input field to match Figma's `.field input`.
     */
    public static void styleField(JTextField field) {
        field.setFont(FONT_BODY);
        field.setForeground(INK);
        field.setBackground(Color.WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(INPUT_BORDER, 1),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
    }

    /**
     * Styles a combo box selector.
     */
    public static void styleSelect(JComboBox<?> box) {
        box.setFont(FONT_BODY);
        box.setForeground(INK);
        box.setBackground(Color.WHITE);
        box.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(INPUT_BORDER, 1),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
    }

    /**
     * Styles a JTable matching Figma's table layout with custom badge rendering for Status and Type.
     */
    public static void styleTable(JTable table) {
        table.setFont(FONT_BODY);
        table.setRowHeight(44);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(BLUE_LIGHT);
        table.setSelectionForeground(INK);
        table.getTableHeader().setFont(FONT_BODY_BOLD);
        table.getTableHeader().setBackground(new Color(0xF8, 0xFA, 0xFC));
        table.getTableHeader().setForeground(MUTED);
        table.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, LINE));
        table.getTableHeader().setPreferredSize(new Dimension(0, 40));

        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean isSel, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, val, isSel, hasFocus, row, col);
                String colName = t.getColumnName(col).toLowerCase();
                String text = val != null ? val.toString().trim() : "";

                if (!isSel) {
                    c.setBackground(Color.WHITE);
                    c.setForeground(INK);
                }

                // Status Column Badge Styling
                if (colName.contains("status")) {
                    setHorizontalAlignment(JLabel.CENTER);
                    String upper = text.toUpperCase();
                    if (upper.equals("AVAILABLE") || upper.equals("APPROVED")) {
                        c.setForeground(new Color(0x15, 0x80, 0x3D)); // Emerald
                        if (!isSel) c.setBackground(new Color(0xEC, 0xFD, 0xF5));
                    } else if (upper.equals("PENDING") || upper.equals("UNDER_REVIEW")) {
                        c.setForeground(new Color(0xB4, 0x53, 0x09)); // Amber
                        if (!isSel) c.setBackground(new Color(0xFF, 0xFB, 0xEB));
                    } else if (upper.equals("RETURNED") || upper.equals("RESOLVED")) {
                        c.setForeground(new Color(0x6D, 0x28, 0xD9)); // Purple
                        if (!isSel) c.setBackground(new Color(0xF5, 0xF3, 0xFF));
                    } else if (upper.equals("CLAIMED")) {
                        c.setForeground(new Color(0x1D, 0x4E, 0xD8)); // Blue
                        if (!isSel) c.setBackground(new Color(0xEF, 0xF6, 0xFF));
                    } else if (upper.equals("REJECTED")) {
                        c.setForeground(new Color(0xB9, 0x1C, 0x1C)); // Red
                        if (!isSel) c.setBackground(new Color(0xFE, 0xF2, 0xF2));
                    }
                    setFont(FONT_BODY_BOLD);
                } else if (colName.contains("type")) {
                    setHorizontalAlignment(JLabel.CENTER);
                    if ("LOST".equalsIgnoreCase(text)) {
                        c.setForeground(new Color(0xDC, 0x26, 0x26));
                        if (!isSel) c.setBackground(new Color(0xFE, 0xF2, 0xF2));
                    } else if ("FOUND".equalsIgnoreCase(text)) {
                        c.setForeground(new Color(0x16, 0xA3, 0x4A));
                        if (!isSel) c.setBackground(new Color(0xEC, 0xFD, 0xF5));
                    }
                    setFont(FONT_BODY_BOLD);
                } else if (colName.contains("case") || colName.equals("#") || colName.equals("id")) {
                    setHorizontalAlignment(JLabel.CENTER);
                    c.setForeground(BLUE_DARK);
                    setFont(FONT_BODY_BOLD);
                } else {
                    setHorizontalAlignment(JLabel.LEFT);
                    setFont(FONT_BODY);
                }

                setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                return c;
            }
        };
        table.setDefaultRenderer(Object.class, renderer);
    }

    /**
     * Shows a high-resolution image lightbox modal dialog with backdrop and escape-to-close.
     */
    public static void showImageLightbox(Component parent, String imagePath, String title) {
        if (imagePath == null || imagePath.trim().isEmpty() || !new File(imagePath).exists()) {
            return;
        }

        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(parent), title != null ? title : "Photograph Preview", JDialog.ModalityType.APPLICATION_MODAL);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(new Color(0x0F, 0x17, 0x2A)); // Dark backdrop

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        topBar.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));

        JLabel titleLbl = new JLabel(title != null ? title : "Item Photograph");
        titleLbl.setFont(FONT_SUBTITLE);
        titleLbl.setForeground(Color.WHITE);
        topBar.add(titleLbl, BorderLayout.WEST);

        JButton closeBtn = createButton("✕ Close (Esc)", "secondary");
        closeBtn.addActionListener(e -> dialog.dispose());
        topBar.add(closeBtn, BorderLayout.EAST);
        dialog.add(topBar, BorderLayout.NORTH);

        // Load image scaled to max 720x520
        ImageIcon rawIcon = new ImageIcon(imagePath);
        Image img = rawIcon.getImage();
        int origW = img.getWidth(null);
        int origH = img.getHeight(null);
        int maxW = 720;
        int maxH = 500;

        if (origW > 0 && origH > 0) {
            double scale = Math.min((double) maxW / origW, (double) maxH / origH);
            if (scale < 1.0) {
                origW = (int) (origW * scale);
                origH = (int) (origH * scale);
                img = img.getScaledInstance(origW, origH, Image.SCALE_SMOOTH);
            }
        }

        JLabel imgLabel = new JLabel(new ImageIcon(img), JLabel.CENTER);
        imgLabel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
        dialog.add(imgLabel, BorderLayout.CENTER);

        dialog.pack();
        dialog.setLocationRelativeTo(parent);

        // Add Esc key listener to close
        dialog.getRootPane().registerKeyboardAction(e -> dialog.dispose(),
                javax.swing.KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);

        dialog.setVisible(true);
    }

    /**
     * Styles a JScrollPane with fast, fluid mouse wheel scrolling (26px increment)
     * and modern flat appearance.
     */
    public static void styleScrollPane(JScrollPane sp) {
        if (sp == null) return;
        sp.getVerticalScrollBar().setUnitIncrement(26);
        sp.getVerticalScrollBar().setBlockIncrement(64);
        sp.getHorizontalScrollBar().setUnitIncrement(26);
        sp.getHorizontalScrollBar().setBlockIncrement(64);
        sp.setBorder(null);
        if (sp.getViewport() != null) {
            sp.getViewport().setBackground(BG);
        }
    }

    /**
     * Enables smart mouse wheel scrolling across nested components/tables and outer JScrollPane.
     * Prevents inner tables from trapping/blocking outer page scrolling.
     */
    public static void enableSmartMouseWheel(JScrollPane outer, JComponent... inners) {
        styleScrollPane(outer);
        for (JComponent inner : inners) {
            if (inner == null) continue;
            if (inner instanceof JScrollPane) {
                styleScrollPane((JScrollPane) inner);
            }
            inner.addMouseWheelListener(e -> {
                JScrollPane childSp = (inner instanceof JScrollPane) ? (JScrollPane) inner :
                        (JScrollPane) SwingUtilities.getAncestorOfClass(JScrollPane.class, inner);
                if (childSp != null && childSp != outer) {
                    JScrollBar bar = childSp.getVerticalScrollBar();
                    if (bar == null || !bar.isVisible() || bar.getMaximum() == bar.getVisibleAmount()) {
                        outer.dispatchEvent(SwingUtilities.convertMouseEvent(inner, e, outer));
                        return;
                    }
                    int val = bar.getValue();
                    int min = bar.getMinimum();
                    int max = bar.getMaximum() - bar.getVisibleAmount();
                    int dir = e.getWheelRotation();
                    if ((dir < 0 && val <= min) || (dir > 0 && val >= max)) {
                        outer.dispatchEvent(SwingUtilities.convertMouseEvent(inner, e, outer));
                    }
                } else {
                    outer.dispatchEvent(SwingUtilities.convertMouseEvent(inner, e, outer));
                }
            });
        }
    }
}
