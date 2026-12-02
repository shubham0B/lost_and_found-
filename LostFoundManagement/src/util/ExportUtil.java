package util;

import model.Item;
import ui.figma.FigmaTheme;

import javax.imageio.ImageIO;
import javax.print.PrintService;
import javax.print.PrintServiceLookup;
import javax.print.attribute.HashPrintRequestAttributeSet;
import javax.print.attribute.PrintRequestAttributeSet;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.TableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FileDialog;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Window;
import java.awt.image.BufferedImage;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.MessageFormat;
import java.time.LocalDate;

/**
 * Utility for exporting JTable data and reports to standard CSV format.
 */
public class ExportUtil {

    public static void exportTableToCSV(JTable table, Component parent, String defaultFilename) {
        if (table == null || table.getRowCount() == 0) {
            JOptionPane.showMessageDialog(parent, "No data available in the table to export.", "Empty Export", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        File fileToSave = chooseSaveFile(parent, "Export Table Data to CSV", defaultFilename, "csv");
        if (fileToSave != null) {
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileToSave))) {
                TableModel model = table.getModel();
                int colCount = model.getColumnCount();

                // Write Header Row
                for (int col = 0; col < colCount; col++) {
                    writer.write(escapeCSV(model.getColumnName(col)));
                    if (col < colCount - 1) writer.write(",");
                }
                writer.newLine();

                // Write Data Rows
                int rowCount = model.getRowCount();
                for (int row = 0; row < rowCount; row++) {
                    for (int col = 0; col < colCount; col++) {
                        Object val = model.getValueAt(row, col);
                        writer.write(escapeCSV(val != null ? val.toString() : ""));
                        if (col < colCount - 1) writer.write(",");
                    }
                    writer.newLine();
                }

                JOptionPane.showMessageDialog(parent,
                        "Successfully exported " + rowCount + " records to:\n" + fileToSave.getAbsolutePath(),
                        "Export Successful", JOptionPane.INFORMATION_MESSAGE);

            } catch (IOException e) {
                JOptionPane.showMessageDialog(parent,
                        "Failed to export CSV: " + e.getMessage(),
                        "Export Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private static File chooseSaveFile(Component parent, String title, String defaultFilename, String ext) {
        Window win = parent instanceof Window ? (Window) parent : SwingUtilities.getWindowAncestor(parent);
        FileDialog fd;
        if (win instanceof Dialog) {
            fd = new FileDialog((Dialog) win, title, FileDialog.SAVE);
        } else if (win instanceof Frame) {
            fd = new FileDialog((Frame) win, title, FileDialog.SAVE);
        } else {
            fd = new FileDialog((Frame) null, title, FileDialog.SAVE);
        }
        String fname = defaultFilename.endsWith("." + ext) ? defaultFilename : defaultFilename + "." + ext;
        fd.setFile(fname);
        fd.setVisible(true);

        String dir = fd.getDirectory();
        String file = fd.getFile();
        if (dir == null || file == null) {
            return null;
        }
        if (!file.toLowerCase().endsWith("." + ext)) {
            file = file + "." + ext;
        }
        return new File(dir, file);
    }

    private static String escapeCSV(String value) {
        if (value == null) return "\"\"";
        String escaped = value.replace("\"", "\"\"");
        if (escaped.contains(",") || escaped.contains("\"") || escaped.contains("\n") || escaped.contains("\r")) {
            return "\"" + escaped + "\"";
        }
        return escaped;
    }

    /**
     * Generates an official, printable physical Locker / Vault Custody Tag for Found Items.
     */
    public static void printLockerTag(Item item, Component parent) {
        if (item == null) return;

        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(parent), "Locker Custody Tag #" + item.getItemId(), JDialog.ModalityType.MODELESS);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(new Color(0xF1, 0xF5, 0xF9));

        JPanel printCard = new JPanel();
        printCard.setLayout(new BoxLayout(printCard, BoxLayout.Y_AXIS));
        printCard.setBackground(Color.WHITE);
        printCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0x94, 0xA3, 0xB8), 2),
                BorderFactory.createEmptyBorder(20, 24, 20, 24)
        ));
        printCard.setPreferredSize(new Dimension(380, 420));

        // Header
        JLabel org = new JLabel("CAMPUS LOST & FOUND REGISTRY", JLabel.CENTER);
        org.setFont(new Font("Inter", Font.BOLD, 12));
        org.setForeground(new Color(0x64, 0x74, 0x8B));
        org.setAlignmentX(Component.CENTER_ALIGNMENT);
        printCard.add(org);

        JLabel tagTitle = new JLabel("PHYSICAL CUSTODY TAG", JLabel.CENTER);
        tagTitle.setFont(new Font("Inter", Font.BOLD, 18));
        tagTitle.setForeground(new Color(0x0F, 0x17, 0x2A));
        tagTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        printCard.add(tagTitle);
        printCard.add(Box.createVerticalStrut(10));

        // Big Case Reference
        JLabel caseLbl = new JLabel(String.format("CASE #LF-%03d", item.getItemId()), JLabel.CENTER);
        caseLbl.setFont(new Font("Monospaced", Font.BOLD, 22));
        caseLbl.setForeground(new Color(0x25, 0x63, 0xEB));
        caseLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        printCard.add(caseLbl);

        JLabel binLbl = new JLabel("Assigned: Vault Room 102 • Bin B-" + (item.getItemId() % 20 + 1), JLabel.CENTER);
        binLbl.setFont(new Font("Inter", Font.PLAIN, 12));
        binLbl.setForeground(new Color(0x47, 0x55, 0x69));
        binLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        printCard.add(binLbl);
        printCard.add(Box.createVerticalStrut(14));

        // Details Grid
        JPanel infoBox = new JPanel();
        infoBox.setLayout(new BoxLayout(infoBox, BoxLayout.Y_AXIS));
        infoBox.setBackground(new Color(0xF8, 0xFA, 0xFC));
        infoBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xE2, 0xE8, 0xF0), 1),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));

        infoBox.add(createSlipRow("Item Name:", item.getItemName()));
        infoBox.add(createSlipRow("Category:", item.getCategory()));
        infoBox.add(createSlipRow("Found At:", item.getLocation()));
        infoBox.add(createSlipRow("Date Discovered:", item.getItemDate() != null ? item.getItemDate().toString() : "N/A"));
        infoBox.add(createSlipRow("Status:", item.getStatus() != null ? item.getStatus() : "IN CUSTODY"));
        printCard.add(infoBox);
        printCard.add(Box.createVerticalStrut(14));

        // Simulated Barcode
        JLabel barcode = new JLabel("|||| | |||||| || | |||| || |||||| | ||||", JLabel.CENTER);
        barcode.setFont(new Font("Monospaced", Font.BOLD, 20));
        barcode.setForeground(Color.DARK_GRAY);
        barcode.setAlignmentX(Component.CENTER_ALIGNMENT);
        printCard.add(barcode);

        JLabel barcodeSub = new JLabel("*LF-" + item.getItemId() + "-VAULT*", JLabel.CENTER);
        barcodeSub.setFont(new Font("Monospaced", Font.PLAIN, 10));
        barcodeSub.setForeground(Color.GRAY);
        barcodeSub.setAlignmentX(Component.CENTER_ALIGNMENT);
        printCard.add(barcodeSub);

        JPanel centerWrap = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        centerWrap.setOpaque(false);
        centerWrap.add(printCard);
        dialog.add(centerWrap, BorderLayout.CENTER);

        // Footer Actions
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        footer.setBackground(Color.WHITE);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(0xE2, 0xE8, 0xF0)));

        JButton saveImgBtn = FigmaTheme.createButton("💾 Save PNG", "secondary");
        saveImgBtn.addActionListener(e -> saveComponentAsImage(printCard, dialog, "locker_tag_LF_" + item.getItemId()));

        JButton printBtn = FigmaTheme.createButton("🖨️ Print Tag", "primary");
        printBtn.addActionListener(e -> printComponent(printCard, dialog, "locker_tag_LF_" + item.getItemId()));

        JButton closeBtn = FigmaTheme.createButton("Close", "outline");
        closeBtn.addActionListener(e -> dialog.dispose());

        footer.add(closeBtn);
        footer.add(saveImgBtn);
        footer.add(printBtn);
        dialog.add(footer, BorderLayout.SOUTH);

        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }

    /**
     * Generates an official Campus Property Return & Handover Receipt.
     */
    public static void printHandoverReceipt(Item item, String claimantName, String studentId, String remarks, Component parent) {
        if (item == null) return;

        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(parent), "Property Return Slip #" + item.getItemId(), JDialog.ModalityType.MODELESS);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(new Color(0xF1, 0xF5, 0xF9));

        JPanel receiptCard = new JPanel();
        receiptCard.setLayout(new BoxLayout(receiptCard, BoxLayout.Y_AXIS));
        receiptCard.setBackground(Color.WHITE);
        receiptCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0x1E, 0x29, 0x3B), 2),
                BorderFactory.createEmptyBorder(22, 28, 22, 28)
        ));
        receiptCard.setPreferredSize(new Dimension(560, 520));

        // Header
        JLabel topOrg = new JLabel("CAMPUS LOST & FOUND ADJUDICATION SYSTEM", JLabel.CENTER);
        topOrg.setFont(new Font("Inter", Font.BOLD, 12));
        topOrg.setForeground(new Color(0x64, 0x74, 0x8B));
        topOrg.setAlignmentX(Component.CENTER_ALIGNMENT);
        receiptCard.add(topOrg);

        JLabel recTitle = new JLabel("PROPERTY RETURN & HANDOVER RECEIPT", JLabel.CENTER);
        recTitle.setFont(new Font("Inter", Font.BOLD, 16));
        recTitle.setForeground(new Color(0x0F, 0x17, 0x2A));
        recTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        receiptCard.add(recTitle);
        receiptCard.add(Box.createVerticalStrut(12));

        // Reference row
        JPanel refRow = new JPanel(new BorderLayout());
        refRow.setOpaque(false);
        JLabel refLbl = new JLabel(String.format("CASE REF: #LF-%03d", item.getItemId()));
        refLbl.setFont(new Font("Monospaced", Font.BOLD, 14));
        refLbl.setForeground(new Color(0x25, 0x63, 0xEB));
        JLabel dateLbl = new JLabel("Handover Date: " + LocalDate.now());
        dateLbl.setFont(new Font("Inter", Font.PLAIN, 12));
        refRow.add(refLbl, BorderLayout.WEST);
        refRow.add(dateLbl, BorderLayout.EAST);
        receiptCard.add(refRow);
        receiptCard.add(Box.createVerticalStrut(12));

        // Info Body
        JPanel infoBox = new JPanel();
        infoBox.setLayout(new BoxLayout(infoBox, BoxLayout.Y_AXIS));
        infoBox.setBackground(new Color(0xF8, 0xFA, 0xFC));
        infoBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xE2, 0xE8, 0xF0), 1),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));

        infoBox.add(createSlipRow("Item Description:", item.getItemName() + " (" + item.getCategory() + ")"));
        infoBox.add(createSlipRow("Recovery Location:", item.getLocation()));
        infoBox.add(createSlipRow("Claimant Name:", claimantName != null ? claimantName : "Verified Owner"));
        infoBox.add(createSlipRow("Student ID / Roll #:", studentId != null ? studentId : "Verified on Campus"));
        infoBox.add(createSlipRow("Adjudicated By:", "Campus Administration & Security Desk"));
        infoBox.add(createSlipRow("Handover Status:", "SUCCESSFULLY RETURNED TO OWNER"));
        receiptCard.add(infoBox);
        receiptCard.add(Box.createVerticalStrut(14));

        // Declarative Note
        JLabel certLbl = new JLabel("<html><body style='width: 390px; font-size: 10px; color: #475569;'>" +
                "I hereby acknowledge receipt of the aforementioned item in satisfactory condition from the Campus Security Office. " +
                "Ownership proof has been verified in accordance with campus property regulations.</body></html>");
        certLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        receiptCard.add(certLbl);
        receiptCard.add(Box.createVerticalStrut(28));

        // Signatures Row
        JPanel sigRow = new JPanel(new GridLayout(1, 2, 20, 0));
        sigRow.setOpaque(false);

        JPanel studentSig = new JPanel(new BorderLayout());
        studentSig.setOpaque(false);
        studentSig.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Color.BLACK));
        JLabel sLbl = new JLabel("Student / Claimant Signature", JLabel.CENTER);
        sLbl.setFont(new Font("Inter", Font.PLAIN, 11));
        studentSig.add(sLbl, BorderLayout.NORTH);

        JPanel adminSig = new JPanel(new BorderLayout());
        adminSig.setOpaque(false);
        adminSig.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Color.BLACK));
        JLabel aLbl = new JLabel("Security Officer Signature", JLabel.CENTER);
        aLbl.setFont(new Font("Inter", Font.PLAIN, 11));
        adminSig.add(aLbl, BorderLayout.NORTH);

        sigRow.add(studentSig);
        sigRow.add(adminSig);
        receiptCard.add(sigRow);

        JPanel centerWrap = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        centerWrap.setOpaque(false);
        centerWrap.add(receiptCard);
        dialog.add(centerWrap, BorderLayout.CENTER);

        // Footer Actions
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        footer.setBackground(Color.WHITE);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(0xE2, 0xE8, 0xF0)));

        JButton saveImgBtn = FigmaTheme.createButton("💾 Save PNG", "secondary");
        saveImgBtn.addActionListener(e -> saveComponentAsImage(receiptCard, dialog, "return_slip_LF_" + item.getItemId()));

        JButton printBtn = FigmaTheme.createButton("🖨️ Print Slip", "primary");
        printBtn.addActionListener(e -> printComponent(receiptCard, dialog, "return_slip_LF_" + item.getItemId()));

        JButton closeBtn = FigmaTheme.createButton("Close", "outline");
        closeBtn.addActionListener(e -> dialog.dispose());

        footer.add(closeBtn);
        footer.add(saveImgBtn);
        footer.add(printBtn);
        dialog.add(footer, BorderLayout.SOUTH);

        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }

    private static JPanel createSlipRow(String label, String value) {
        JPanel p = new JPanel(new BorderLayout(8, 0));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0));
        JLabel l = new JLabel(label);
        l.setFont(new Font("Inter", Font.BOLD, 11));
        l.setForeground(new Color(0x64, 0x74, 0x8B));
        JLabel v = new JLabel(value);
        v.setFont(new Font("Inter", Font.PLAIN, 11));
        v.setForeground(new Color(0x0F, 0x17, 0x2A));
        p.add(l, BorderLayout.WEST);
        p.add(v, BorderLayout.EAST);
        return p;
    }

    /**
     * Prints a JTable directly as a formatted report, with fallback notice if no printer is found.
     */
    public static void printTableReport(JTable table, String reportTitle, Component parent) {
        if (table == null || table.getRowCount() == 0) {
            JOptionPane.showMessageDialog(parent, "No rows available in the table to print.", "Empty Report", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        PrintService[] services = PrintServiceLookup.lookupPrintServices(null, null);
        if (services == null || services.length == 0) {
            int opt = JOptionPane.showConfirmDialog(parent,
                    "No system printers (including Microsoft Print to PDF) were detected.\nWould you like to export this report as CSV instead?",
                    "No Printer Found", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (opt == JOptionPane.YES_OPTION) {
                exportTableToCSV(table, parent, reportTitle.toLowerCase().replaceAll("[^a-z0-9]+", "_") + ".csv");
            }
            return;
        }
        try {
            MessageFormat header = new MessageFormat(reportTitle + "  •  " + LocalDate.now());
            MessageFormat footer = new MessageFormat("FindIt Campus Lost & Found  |  Page {0}");
            boolean complete = table.print(JTable.PrintMode.FIT_WIDTH, header, footer, true, null, true);
            if (complete) {
                JOptionPane.showMessageDialog(parent, "Report sent to printer successfully!", "Print Complete", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Throwable ex) {
            JOptionPane.showMessageDialog(parent, "Could not print report: " + ex.getMessage(), "Print Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static void printComponent(Component comp, Component parent, String fallbackName) {
        try {
            PrintService[] services = PrintServiceLookup.lookupPrintServices(null, null);
            if (services == null || services.length == 0) {
                int opt = JOptionPane.showConfirmDialog(parent,
                        "No system printer was detected on this PC.\nWould you like to save it as a PNG image instead?",
                        "No Printer Found", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (opt == JOptionPane.YES_OPTION) {
                    saveComponentAsImage(comp, parent, fallbackName);
                }
                return;
            }

            // Render high-DPI snapshot on the Event Dispatch Thread so printing never freezes the UI
            int w = Math.max(1, comp.getWidth());
            int h = Math.max(1, comp.getHeight());
            int scaleFactor = 2;
            BufferedImage snapshot = new BufferedImage(w * scaleFactor, h * scaleFactor, BufferedImage.TYPE_INT_RGB);
            Graphics2D gSnap = snapshot.createGraphics();
            gSnap.scale(scaleFactor, scaleFactor);
            comp.printAll(gSnap);
            gSnap.dispose();

            new Thread(() -> {
                try {
                    PrinterJob job = PrinterJob.getPrinterJob();
                    job.setJobName("Campus Lost and Found Document");
                    job.setPrintable((graphics, pageFormat, pageIndex) -> {
                        if (pageIndex > 0) return Printable.NO_SUCH_PAGE;
                        Graphics2D g2d = (Graphics2D) graphics;
                        g2d.translate(pageFormat.getImageableX(), pageFormat.getImageableY());
                        double scaleX = pageFormat.getImageableWidth() / w;
                        double scaleY = pageFormat.getImageableHeight() / h;
                        double scale = Math.min(1.0, Math.min(scaleX, scaleY));
                        g2d.drawImage(snapshot, 0, 0, (int) (w * scale), (int) (h * scale), null);
                        return Printable.PAGE_EXISTS;
                    });

                    if (job.printDialog()) {
                        job.print();
                        SwingUtilities.invokeLater(() ->
                                JOptionPane.showMessageDialog(parent, "Document sent to printer successfully!", "Print Complete", JOptionPane.INFORMATION_MESSAGE));
                    }
                } catch (Throwable ex) {
                    SwingUtilities.invokeLater(() -> {
                        int opt = JOptionPane.showConfirmDialog(parent,
                                "Printing could not complete (" + ex.getMessage() + ").\nWould you like to save as a PNG image instead?",
                                "Print Notice", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                        if (opt == JOptionPane.YES_OPTION) {
                            saveComponentAsImage(comp, parent, fallbackName);
                        }
                    });
                }
            }, "FindIt-Print-Thread").start();
        } catch (Throwable ex) {
            JOptionPane.showMessageDialog(parent, "Could not start print job: " + ex.getMessage(), "Print Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Renders a Swing card/slip to a crisp PNG image file using the native Windows Save dialog.
     */
    public static void saveComponentAsImage(Component comp, Component parent, String defaultFilename) {
        try {
            int w = comp.getWidth();
            int h = comp.getHeight();
            if (w <= 0 || h <= 0) {
                Dimension pref = comp.getPreferredSize();
                w = pref.width;
                h = pref.height;
                comp.setSize(w, h);
            }

            File fileToSave = chooseSaveFile(parent, "Save Printable Document as PNG", defaultFilename, "png");
            if (fileToSave != null) {
                BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
                Graphics2D g2 = img.createGraphics();
                comp.printAll(g2);
                g2.dispose();
                ImageIO.write(img, "png", fileToSave);
                JOptionPane.showMessageDialog(parent, "Saved image to:\n" + fileToSave.getAbsolutePath(), "Saved Successfully", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Throwable ex) {
            JOptionPane.showMessageDialog(parent, "Failed to save PNG: " + ex.getMessage(), "Save Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
