package util;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

/**
 * Image handling utility for safe uploads, thumbnail scaling, and default placeholders.
 */
public class ImageUtil {

    private static final String UPLOAD_DIR = "uploads";

    static {
        File dir = new File(UPLOAD_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    /**
     * Copies the source image into the project's uploads directory with a safe unique name.
     * Returns the relative path to be stored in the database.
     */
    public static String saveUploadedImage(File sourceFile) throws IOException {
        if (sourceFile == null || !sourceFile.exists()) {
            return null;
        }

        String originalName = sourceFile.getName();
        String extension = "";
        int dotIndex = originalName.lastIndexOf('.');
        if (dotIndex > 0) {
            extension = originalName.substring(dotIndex).toLowerCase();
        }
        if (!extension.equals(".jpg") && !extension.equals(".jpeg") && !extension.equals(".png") && !extension.equals(".gif")) {
            extension = ".jpg";
        }

        String uniqueFileName = "item_" + System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8) + extension;
        File destination = new File(UPLOAD_DIR, uniqueFileName);

        Files.copy(sourceFile.toPath(), destination.toPath(), StandardCopyOption.REPLACE_EXISTING);
        return UPLOAD_DIR + "/" + uniqueFileName;
    }

    /**
     * Loads and resizes an image to fit within target width and height while preserving aspect ratio.
     */
    public static ImageIcon loadScaledImage(String relativePath, int targetWidth, int targetHeight, String placeholderText) {
        if (relativePath != null && !relativePath.trim().isEmpty()) {
            File file = new File(relativePath);
            if (file.exists()) {
                try {
                    BufferedImage original = ImageIO.read(file);
                    if (original != null) {
                        return scaleImage(original, targetWidth, targetHeight);
                    }
                } catch (IOException e) {
                    System.err.println("[ImageUtil] Error loading image: " + e.getMessage());
                }
            }
        }
        // Return styled placeholder graphic
        return createPlaceholder(targetWidth, targetHeight, placeholderText != null ? placeholderText : "No Image");
    }

    private static ImageIcon scaleImage(BufferedImage original, int maxWidth, int maxHeight) {
        int originalWidth = original.getWidth();
        int originalHeight = original.getHeight();

        double ratio = Math.min((double) maxWidth / originalWidth, (double) maxHeight / originalHeight);
        int targetW = (int) (originalWidth * ratio);
        int targetH = (int) (originalHeight * ratio);

        BufferedImage scaled = new BufferedImage(maxWidth, maxHeight, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = scaled.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Fill background with light neutral tone
        g2.setColor(new Color(241, 245, 249));
        g2.fillRoundRect(0, 0, maxWidth, maxHeight, 12, 12);

        // Center the scaled image
        int x = (maxWidth - targetW) / 2;
        int y = (maxHeight - targetH) / 2;
        g2.drawImage(original.getScaledInstance(targetW, targetH, Image.SCALE_SMOOTH), x, y, null);
        g2.dispose();

        return new ImageIcon(scaled);
    }

    /**
     * Creates a modern SVG-styled placeholder image for items without uploaded photos.
     */
    public static ImageIcon createPlaceholder(int width, int height, String label) {
        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Rounded background card
        g2.setColor(new Color(241, 245, 249));
        g2.fillRoundRect(0, 0, width, height, 12, 12);

        g2.setColor(new Color(203, 213, 225));
        g2.drawRoundRect(1, 1, width - 2, height - 2, 12, 12);

        // Center icon representation
        int iconSize = Math.min(width, height) / 3;
        int cx = width / 2;
        int cy = height / 2 - 8;

        g2.setColor(new Color(148, 163, 184));
        g2.fillRoundRect(cx - iconSize / 2, cy - iconSize / 2, iconSize, iconSize, 8, 8);
        g2.setColor(Color.WHITE);
        g2.fillOval(cx - iconSize / 4, cy - iconSize / 4, iconSize / 2, iconSize / 2);

        // Text label
        g2.setColor(new Color(100, 116, 139));
        g2.setFont(new Font("Segoe UI", Font.BOLD, Math.max(10, width / 18)));
        int textWidth = g2.getFontMetrics().stringWidth(label);
        g2.drawString(label, cx - textWidth / 2, cy + iconSize / 2 + 18);

        g2.dispose();
        return new ImageIcon(img);
    }
}
