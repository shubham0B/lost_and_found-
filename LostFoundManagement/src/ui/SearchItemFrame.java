package ui;

import model.Item;
import service.ItemService;
import ui.components.PlaceholderTextField;
import ui.components.RoundedPanel;
import util.ExportUtil;
import util.UITheme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Screen 7: Search and Filter Items Screen
 * Search by name/keywords, filter by Category, Type (Lost/Found), Location, and Date.
 */
public class SearchItemFrame extends JFrame {

    private final ItemService itemService;
    private PlaceholderTextField searchField;
    private JComboBox<String> typeFilter;
    private JComboBox<String> categoryFilter;
    private PlaceholderTextField locationFilter;
    private PlaceholderTextField dateFilter;
    private JTable itemsTable;
    private DefaultTableModel tableModel;
    private List<Item> currentItemList = new ArrayList<>();

    public SearchItemFrame() {
        super("Search & Browse Items • Campus Lost & Found");
        this.itemService = new ItemService();
        initComponents();
        loadItems();
    }

    private void initComponents() {
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1000, 680);
        setMinimumSize(new Dimension(880, 580));
        setLocationRelativeTo(null);
        getContentPane().setBackground(UITheme.BG_MAIN);
        setLayout(new BorderLayout());

        // Header Panel
        JPanel topHeader = new JPanel(new BorderLayout());
        topHeader.setBackground(Color.WHITE);
        topHeader.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER),
                BorderFactory.createEmptyBorder(18, 28, 18, 28)
        ));

        JLabel title = new JLabel("Search Campus Lost & Found Directory");
        title.setFont(UITheme.FONT_HEADER);
        title.setForeground(UITheme.NAVY_DARK);

        JPanel headerActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        headerActions.setOpaque(false);
        JButton exportBtn = UITheme.createSecondaryButton("📥 Export CSV");
        exportBtn.addActionListener(e -> ExportUtil.exportTableToCSV(itemsTable, this, "lost_found_items.csv"));
        headerActions.add(exportBtn);

        topHeader.add(title, BorderLayout.WEST);
        topHeader.add(headerActions, BorderLayout.EAST);
        add(topHeader, BorderLayout.NORTH);

        // Center Content: Filters Bar + Table
        JPanel center = new JPanel(new BorderLayout(0, 14));
        center.setOpaque(false);
        center.setBorder(BorderFactory.createEmptyBorder(16, 24, 20, 24));

        // Filter Card
        RoundedPanel filterCard = new RoundedPanel(14, Color.WHITE, UITheme.BORDER, 1);
        filterCard.setLayout(new BoxLayout(filterCard, BoxLayout.Y_AXIS));
        filterCard.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        // Row 1: Search Keyword + Type + Category
        JPanel filterRow1 = new JPanel(new GridLayout(1, 3, 12, 0));
        filterRow1.setOpaque(false);

        searchField = new PlaceholderTextField("Search item name, brand or keywords...");
        searchField.addActionListener(e -> loadItems());

        String[] types = {"ALL TYPES", "LOST", "FOUND"};
        typeFilter = new JComboBox<>(types);
        UITheme.styleComboBox(typeFilter);
        typeFilter.addActionListener(e -> loadItems());

        String[] categories = {
                "ALL CATEGORIES",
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
        categoryFilter = new JComboBox<>(categories);
        UITheme.styleComboBox(categoryFilter);
        categoryFilter.addActionListener(e -> loadItems());

        filterRow1.add(createMiniField("Search Keyword", searchField));
        filterRow1.add(createMiniField("Type", typeFilter));
        filterRow1.add(createMiniField("Category", categoryFilter));

        // Row 2: Location + Date + Search & Reset Buttons
        JPanel filterRow2 = new JPanel(new GridLayout(1, 3, 12, 0));
        filterRow2.setOpaque(false);

        locationFilter = new PlaceholderTextField("Filter by location (e.g. Library, Lab 3)...");
        locationFilter.addActionListener(e -> loadItems());

        dateFilter = new PlaceholderTextField("YYYY-MM-DD");
        dateFilter.addActionListener(e -> loadItems());

        JPanel btnBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 16));
        btnBox.setOpaque(false);
        JButton searchBtn = UITheme.createPrimaryButton("Apply Filters");
        searchBtn.addActionListener(e -> loadItems());

        JButton resetBtn = UITheme.createSecondaryButton("Reset");
        resetBtn.addActionListener(e -> {
            searchField.setText("");
            typeFilter.setSelectedIndex(0);
            categoryFilter.setSelectedIndex(0);
            locationFilter.setText("");
            dateFilter.setText("");
            loadItems();
        });

        btnBox.add(resetBtn);
        btnBox.add(searchBtn);

        filterRow2.add(createMiniField("Location", locationFilter));
        filterRow2.add(createMiniField("Date (Optional)", dateFilter));
        filterRow2.add(btnBox);

        filterCard.add(filterRow1);
        filterCard.add(Box.createVerticalStrut(10));
        filterCard.add(filterRow2);
        center.add(filterCard, BorderLayout.NORTH);

        // Table in Rounded Card
        RoundedPanel tableCard = new RoundedPanel(14, Color.WHITE, UITheme.BORDER, 1);
        tableCard.setLayout(new BorderLayout());
        tableCard.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] columnNames = {"ID", "Type", "Item Name", "Category", "Location", "Date", "Status"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        itemsTable = new JTable(tableModel);
        UITheme.styleTable(itemsTable);
        itemsTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        itemsTable.getColumnModel().getColumn(1).setPreferredWidth(70);
        itemsTable.getColumnModel().getColumn(2).setPreferredWidth(220);
        itemsTable.getColumnModel().getColumn(3).setPreferredWidth(130);
        itemsTable.getColumnModel().getColumn(4).setPreferredWidth(160);
        itemsTable.getColumnModel().getColumn(5).setPreferredWidth(90);
        itemsTable.getColumnModel().getColumn(6).setPreferredWidth(100);

        // Double click to view details
        itemsTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    viewSelectedItem();
                }
            }
        });

        JScrollPane tableScroll = new JScrollPane(itemsTable);
        tableScroll.setBorder(null);
        tableCard.add(tableScroll, BorderLayout.CENTER);

        // Bottom Table Action Row
        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        bottomBar.setOpaque(false);

        JButton viewBtn = UITheme.createPrimaryButton("View Full Details");
        viewBtn.addActionListener(e -> viewSelectedItem());

        bottomBar.add(viewBtn);
        tableCard.add(bottomBar, BorderLayout.SOUTH);

        center.add(tableCard, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
    }

    private JPanel createMiniField(String label, javax.swing.JComponent comp) {
        JPanel p = new JPanel(new BorderLayout(0, 3));
        p.setOpaque(false);
        JLabel lbl = new JLabel(label);
        lbl.setFont(UITheme.FONT_SMALL);
        lbl.setForeground(UITheme.TEXT_MUTED);
        p.add(lbl, BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    public void loadItems() {
        String keyword = searchField.getText();
        String type = (String) typeFilter.getSelectedItem();
        String cat = (String) categoryFilter.getSelectedItem();
        String loc = locationFilter.getText();
        String dateStr = dateFilter.getText();

        if ("ALL TYPES".equals(type)) type = null;
        if ("ALL CATEGORIES".equals(cat)) cat = null;

        try {
            currentItemList = itemService.searchItems(keyword, cat, loc, type, dateStr, null);
            tableModel.setRowCount(0);

            for (Item item : currentItemList) {
                tableModel.addRow(new Object[]{
                        item.getItemId(),
                        item.getItemType(),
                        item.getItemName(),
                        item.getCategory(),
                        item.getLocation(),
                        item.getItemDate(),
                        item.getStatus()
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to load directory items: " + e.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void viewSelectedItem() {
        int selectedRow = itemsTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select an item from the table to view details.", "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int itemId = (int) tableModel.getValueAt(selectedRow, 0);
        Item selectedItem = currentItemList.stream().filter(i -> i.getItemId() == itemId).findFirst().orElse(null);

        if (selectedItem != null) {
            new ItemDetailsFrame(selectedItem, this::loadItems).setVisible(true);
        }
    }
}
