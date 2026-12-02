package ui;

import model.User;
import service.ItemService;
import ui.components.PlaceholderTextField;
import ui.components.RoundedPanel;
import util.ImageUtil;
import util.SessionManager;
import util.UITheme;
import util.Validation;

import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.File;
import java.time.LocalDate;

/**
 * Screen 5: Report Lost Item
 * Form for students to register a missing possession.
 */
public class ReportLostFrame extends JFrame {

    private final ItemService itemService;
    private final Runnable onReportComplete;

    private PlaceholderTextField nameField;
    private JComboBox<String> categoryCombo;
    private PlaceholderTextField locationField;
    private PlaceholderTextField dateField;
    private JTextArea descArea;
    private JLabel imagePreviewLabel;
    private File selectedImageFile = null;

    public ReportLostFrame() {
        this(null);
    }

    public ReportLostFrame(Runnable onReportComplete) {
        super("Report Lost Item • Campus Lost & Found");
        this.itemService = new ItemService();
        this.onReportComplete = onReportComplete;
        initComponents();
    }

    private void initComponents() {
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(600, 720);
        setMinimumSize(new Dimension(540, 660));
        setLocationRelativeTo(null);
        getContentPane().setBackground(UITheme.BG_MAIN);
        setLayout(new BorderLayout());

        JPanel centerWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        centerWrapper.setOpaque(false);

        RoundedPanel card = new RoundedPanel(20, Color.WHITE, UITheme.BORDER, 1);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));
        card.setPreferredSize(new Dimension(530, 640));

        // Header
        JLabel title = new JLabel("Report a Lost Item");
        title.setFont(UITheme.FONT_HEADER);
        title.setForeground(UITheme.NAVY_DARK);
        card.add(title);
        card.add(Box.createVerticalStrut(4));

        JLabel sub = new JLabel("Provide accurate details to assist campus security and fellow students");
        sub.setFont(UITheme.FONT_BODY);
        sub.setForeground(UITheme.TEXT_MUTED);
        card.add(sub);
        card.add(Box.createVerticalStrut(18));

        // Fields
        nameField = new PlaceholderTextField("e.g. Dell Inspiron 14 Black Laptop");

        String[] categories = {
                "Select Category",
                "Electronics",
                "ID Cards & Documents",
                "Books & Stationery",
                "Wallets & Bags",
                "Keys",
                "Clothing & Accessories",
                "Bottles & Containers",
                "Sports Equipment",
                "Other"
        };
        categoryCombo = new JComboBox<>(categories);
        UITheme.styleComboBox(categoryCombo);

        locationField = new PlaceholderTextField("e.g. Central Library 2nd Floor Reading Room");
        dateField = new PlaceholderTextField("YYYY-MM-DD (e.g. " + LocalDate.now() + ")");
        dateField.setText(LocalDate.now().toString());

        descArea = new JTextArea(4, 20);
        descArea.setFont(UITheme.FONT_BODY);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        JScrollPane descScroll = new JScrollPane(descArea);
        descScroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER, 1));

        // Image Upload Section
        JPanel uploadPanel = new JPanel(new BorderLayout(14, 0));
        uploadPanel.setOpaque(false);

        imagePreviewLabel = new JLabel();
        imagePreviewLabel.setPreferredSize(new Dimension(84, 84));
        imagePreviewLabel.setBorder(BorderFactory.createLineBorder(UITheme.BORDER, 1));
        imagePreviewLabel.setIcon(ImageUtil.createPlaceholder(84, 84, "No Photo"));

        JPanel uploadBtnBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 8));
        uploadBtnBox.setOpaque(false);
        JButton uploadBtn = UITheme.createSecondaryButton("Choose Image...");
        uploadBtn.addActionListener(e -> chooseImage());
        JButton clearImgBtn = UITheme.createSecondaryButton("Remove");
        clearImgBtn.addActionListener(e -> {
            selectedImageFile = null;
            imagePreviewLabel.setIcon(ImageUtil.createPlaceholder(84, 84, "No Photo"));
        });
        uploadBtnBox.add(uploadBtn);
        uploadBtnBox.add(Box.createHorizontalStrut(8));
        uploadBtnBox.add(clearImgBtn);

        uploadPanel.add(imagePreviewLabel, BorderLayout.WEST);
        uploadPanel.add(uploadBtnBox, BorderLayout.CENTER);

        // Build Card Layout
        card.add(createField("Item Name *", nameField));
        card.add(Box.createVerticalStrut(10));

        JPanel row2 = new JPanel(new GridLayout(1, 2, 12, 0));
        row2.setOpaque(false);
        row2.add(createField("Category *", categoryCombo));
        row2.add(createField("Lost Date (YYYY-MM-DD) *", dateField));
        card.add(row2);
        card.add(Box.createVerticalStrut(10));

        card.add(createField("Lost Location *", locationField));
        card.add(Box.createVerticalStrut(10));

        card.add(createField("Description & Identifying Marks *", descScroll));
        card.add(Box.createVerticalStrut(10));

        card.add(createField("Item Photograph (Optional)", uploadPanel));
        card.add(Box.createVerticalStrut(18));

        // Submit & Cancel Buttons
        JPanel actionPanel = new JPanel(new GridLayout(1, 2, 12, 0));
        actionPanel.setOpaque(false);

        JButton cancelBtn = UITheme.createSecondaryButton("Cancel");
        cancelBtn.addActionListener(e -> dispose());

        JButton submitBtn = UITheme.createPrimaryButton("Submit Lost Report");
        submitBtn.addActionListener(e -> handleSubmit());

        actionPanel.add(cancelBtn);
        actionPanel.add(submitBtn);
        card.add(actionPanel);

        centerWrapper.add(card);
        add(new JScrollPane(centerWrapper), BorderLayout.CENTER);
    }

    private JPanel createField(String labelText, javax.swing.JComponent comp) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(UITheme.FONT_BODY_BOLD);
        lbl.setForeground(UITheme.TEXT_MAIN);
        p.add(lbl, BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    private void chooseImage() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Select Item Photograph");
        chooser.setFileFilter(new FileNameExtensionFilter("Image Files (*.jpg, *.png, *.jpeg)", "jpg", "png", "jpeg"));
        int res = chooser.showOpenDialog(this);
        if (res == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            try {
                // Verify valid image
                if (ImageIO.read(file) != null) {
                    selectedImageFile = file;
                    imagePreviewLabel.setIcon(ImageUtil.loadScaledImage(file.getAbsolutePath(), 84, 84, "Preview"));
                } else {
                    JOptionPane.showMessageDialog(this, "The selected file is not a supported image format.", "Invalid File", JOptionPane.WARNING_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Could not read image: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handleSubmit() {
        User user = SessionManager.getCurrentUser();
        if (user == null) {
            JOptionPane.showMessageDialog(this, "You must be logged in to report an item.", "Session Expired", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String name = nameField.getText();
        String cat = (String) categoryCombo.getSelectedItem();
        String loc = locationField.getText();
        String dateStr = dateField.getText();
        String desc = descArea.getText();

        if (!Validation.isValidDate(dateStr)) {
            JOptionPane.showMessageDialog(this, "Please enter a valid date in YYYY-MM-DD format (not future).", "Invalid Date", JOptionPane.WARNING_MESSAGE);
            return;
        }

        LocalDate date = Validation.parseDate(dateStr);

        try {
            boolean success = itemService.reportLostItem(user.getUserId(), name, cat, loc, date, desc, selectedImageFile);
            if (success) {
                JOptionPane.showMessageDialog(this,
                        "Lost item report submitted successfully!\nIt is now listed in the campus directory.",
                        "Report Registered", JOptionPane.INFORMATION_MESSAGE);
                if (onReportComplete != null) {
                    onReportComplete.run();
                }
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to submit report. Please try again.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Notice", JOptionPane.WARNING_MESSAGE);
        }
    }
}
