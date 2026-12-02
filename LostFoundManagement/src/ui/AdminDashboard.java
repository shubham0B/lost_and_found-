package ui;

import dao.ClaimDAO;
import dao.HistoryDAO;
import dao.ItemDAO;
import dao.UserDAO;
import model.Claim;
import model.Item;
import model.ItemHistory;
import model.User;
import service.ClaimService;
import service.ItemService;
import ui.components.BarChartPanel;
import ui.components.PlaceholderTextField;
import ui.components.RoundedPanel;
import ui.components.StatCard;
import util.ExportUtil;
import util.SessionManager;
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
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Screen 10 & 11: Admin Dashboard & Management System
 * Complete administrative control center for student management, report verification,
 * claim adjudication, item return tracking, audit logs and statistics.
 */
public class AdminDashboard extends JFrame {

    private final UserDAO userDAO;
    private final ItemDAO itemDAO;
    private final ClaimDAO claimDAO;
    private final HistoryDAO historyDAO;
    private final ItemService itemService;
    private final ClaimService claimService;

    private User currentAdmin;

    // Navigation
    private CardLayout cardLayout;
    private JPanel contentPanel;
    private List<JButton> navButtons = new ArrayList<>();

    // Metric Cards
    private StatCard totalStudentsStat;
    private StatCard totalLostStat;
    private StatCard totalFoundStat;
    private StatCard pendingReportsStat;
    private StatCard pendingClaimsStat;
    private StatCard returnedItemsStat;

    // Chart
    private BarChartPanel statsChart;

    // Tables & Models
    private JTable recentActivityTable;
    private DefaultTableModel recentActivityModel;

    // Manage Items View
    private JTable adminItemsTable;
    private DefaultTableModel adminItemsModel;
    private List<Item> adminItemList = new ArrayList<>();
    private JComboBox<String> itemFilterCombo;

    // Manage Claims View
    private JTable adminClaimsTable;
    private DefaultTableModel adminClaimsModel;
    private List<Claim> adminClaimsList = new ArrayList<>();
    private JComboBox<String> claimFilterCombo;

    // Manage Students View
    private JTable studentsTable;
    private DefaultTableModel studentsModel;
    private List<User> studentsList = new ArrayList<>();

    // Audit History View
    private JTable historyTable;
    private DefaultTableModel historyModel;

    public AdminDashboard() {
        super("Administrator Control Center • Campus Lost & Found");
        this.currentAdmin = SessionManager.getCurrentUser();
        if (this.currentAdmin == null || !this.currentAdmin.isAdmin()) {
            JOptionPane.showMessageDialog(null, "Administrator session required.");
            new LoginFrame("ADMIN").setVisible(true);
            dispose();
        }

        this.userDAO = new UserDAO();
        this.itemDAO = new ItemDAO();
        this.claimDAO = new ClaimDAO();
        this.historyDAO = new HistoryDAO();
        this.itemService = new ItemService();
        this.claimService = new ClaimService();

        initComponents();
        refreshAllData();
    }

    private void initComponents() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1240, 800);
        setMinimumSize(new Dimension(1040, 700));
        setLocationRelativeTo(null);
        getContentPane().setBackground(UITheme.BG_MAIN);
        setLayout(new BorderLayout());

        // 1. Sidebar Navigation
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(250, 800));
        sidebar.setBackground(UITheme.NAVY_DARK);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(24, 16, 24, 16));

        JLabel brand = new JLabel("Campus Admin");
        brand.setFont(UITheme.FONT_HEADER);
        brand.setForeground(Color.WHITE);
        brand.setAlignmentX(LEFT_ALIGNMENT);
        sidebar.add(brand);

        JLabel sub = new JLabel("LOST & FOUND SYSTEM");
        sub.setFont(UITheme.FONT_SMALL);
        sub.setForeground(UITheme.ACCENT_BLUE);
        sub.setAlignmentX(LEFT_ALIGNMENT);
        sidebar.add(sub);
        sidebar.add(Box.createVerticalStrut(20));

        // Admin Info Box
        JPanel adminBox = new JPanel();
        adminBox.setLayout(new BoxLayout(adminBox, BoxLayout.Y_AXIS));
        adminBox.setBackground(UITheme.NAVY_PRIMARY);
        adminBox.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        adminBox.setAlignmentX(LEFT_ALIGNMENT);
        adminBox.setMaximumSize(new Dimension(218, 70));

        JLabel nameLbl = new JLabel(currentAdmin != null ? currentAdmin.getName() : "Administrator");
        nameLbl.setFont(UITheme.FONT_BODY_BOLD);
        nameLbl.setForeground(Color.WHITE);

        JLabel roleLbl = new JLabel("Super Admin Access");
        roleLbl.setFont(UITheme.FONT_SMALL);
        roleLbl.setForeground(UITheme.SUCCESS);

        adminBox.add(nameLbl);
        adminBox.add(Box.createVerticalStrut(2));
        adminBox.add(roleLbl);
        sidebar.add(adminBox);
        sidebar.add(Box.createVerticalStrut(24));

        // Navigation Items
        addNavButton(sidebar, "📊 Dashboard", "DASHBOARD", true);
        addNavButton(sidebar, "📦 Manage Items", "MANAGE_ITEMS", false);
        addNavButton(sidebar, "⚖️ Manage Claims", "MANAGE_CLAIMS", false);
        addNavButton(sidebar, "🎓 Student Accounts", "MANAGE_STUDENTS", false);
        addNavButton(sidebar, "📜 Item Audit History", "ITEM_HISTORY", false);

        sidebar.add(Box.createVerticalGlue());

        // Quick Launch Buttons
        JButton quickClaimsBtn = UITheme.createPrimaryButton("Review Claims");
        quickClaimsBtn.setAlignmentX(LEFT_ALIGNMENT);
        quickClaimsBtn.setMaximumSize(new Dimension(218, 38));
        quickClaimsBtn.addActionListener(e -> switchCard("MANAGE_CLAIMS"));
        sidebar.add(quickClaimsBtn);
        sidebar.add(Box.createVerticalStrut(10));

        JButton logoutBtn = UITheme.createButton("🚪 Sign Out", UITheme.NAVY_LIGHT, Color.WHITE, UITheme.NAVY_PRIMARY);
        logoutBtn.setAlignmentX(LEFT_ALIGNMENT);
        logoutBtn.setMaximumSize(new Dimension(218, 38));
        logoutBtn.addActionListener(e -> handleLogout());
        sidebar.add(logoutBtn);

        add(sidebar, BorderLayout.WEST);

        // 2. Card Content Area
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setOpaque(false);

        contentPanel.add(buildDashboardOverview(), "DASHBOARD");
        contentPanel.add(buildManageItemsPanel(), "MANAGE_ITEMS");
        contentPanel.add(buildManageClaimsPanel(), "MANAGE_CLAIMS");
        contentPanel.add(buildManageStudentsPanel(), "MANAGE_STUDENTS");
        contentPanel.add(buildItemHistoryPanel(), "ITEM_HISTORY");

        add(contentPanel, BorderLayout.CENTER);
    }

    private void addNavButton(JPanel sidebar, String text, String cardName, boolean active) {
        JButton btn = new JButton(text);
        btn.setFont(UITheme.FONT_BODY);
        btn.setForeground(active ? Color.WHITE : UITheme.TEXT_LIGHT);
        btn.setBackground(active ? UITheme.ACCENT_BLUE : UITheme.NAVY_DARK);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setHorizontalAlignment(JButton.LEFT);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        btn.setAlignmentX(LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(218, 42));

        btn.addActionListener(e -> {
            for (JButton b : navButtons) {
                b.setBackground(UITheme.NAVY_DARK);
                b.setForeground(UITheme.TEXT_LIGHT);
            }
            btn.setBackground(UITheme.ACCENT_BLUE);
            btn.setForeground(Color.WHITE);
            cardLayout.show(contentPanel, cardName);
            refreshAllData();
        });

        navButtons.add(btn);
        sidebar.add(btn);
        sidebar.add(Box.createVerticalStrut(6));
    }

    // =========================================================================
    // Card 1: Admin Dashboard Overview
    // =========================================================================
    private JPanel buildDashboardOverview() {
        JPanel p = new JPanel(new BorderLayout(0, 16));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        // Header
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel title = new JLabel("System Overview & Metrics");
        title.setFont(UITheme.FONT_HEADER);
        title.setForeground(UITheme.NAVY_DARK);

        JButton refreshBtn = UITheme.createSecondaryButton("🔄 Refresh Data");
        refreshBtn.addActionListener(e -> refreshAllData());

        top.add(title, BorderLayout.WEST);
        top.add(refreshBtn, BorderLayout.EAST);
        p.add(top, BorderLayout.NORTH);

        // Center Content: 6 Metric Cards + Chart + Activity Feed
        JPanel center = new JPanel(new BorderLayout(0, 18));
        center.setOpaque(false);

        // Grid of 6 Stats Cards
        JPanel statsGrid = new JPanel(new GridLayout(2, 3, 14, 14));
        statsGrid.setOpaque(false);
        statsGrid.setPreferredSize(new Dimension(0, 200));

        totalStudentsStat = new StatCard("Registered Students", "0", UITheme.ACCENT_BLUE, "👥");
        totalLostStat = new StatCard("Total Lost Reports", "0", UITheme.WARNING, "📦");
        totalFoundStat = new StatCard("Total Found Reports", "0", UITheme.SUCCESS, "🎁");
        pendingReportsStat = new StatCard("Pending Reports Review", "0", UITheme.DANGER, "⚠️");
        pendingClaimsStat = new StatCard("Pending Claims", "0", UITheme.PURPLE, "⏳");
        returnedItemsStat = new StatCard("Returned to Owners", "0", new Color(13, 148, 136), "✅");

        statsGrid.add(totalStudentsStat);
        statsGrid.add(totalLostStat);
        statsGrid.add(totalFoundStat);
        statsGrid.add(pendingReportsStat);
        statsGrid.add(pendingClaimsStat);
        statsGrid.add(returnedItemsStat);
        center.add(statsGrid, BorderLayout.NORTH);

        // Split: Left = Chart, Right = Recent Activity Feed
        JPanel splitPanel = new JPanel(new GridLayout(1, 2, 16, 0));
        splitPanel.setOpaque(false);

        // Chart Component
        statsChart = new BarChartPanel("Campus Item Status Distribution");
        splitPanel.add(statsChart);

        // Recent Audit Activity Table Card
        RoundedPanel activityCard = new RoundedPanel(16, Color.WHITE, UITheme.BORDER, 1);
        activityCard.setLayout(new BorderLayout());
        activityCard.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JLabel actTitle = new JLabel("Recent System Activities");
        actTitle.setFont(UITheme.FONT_SUBHEADER);
        actTitle.setForeground(UITheme.NAVY_DARK);
        activityCard.add(actTitle, BorderLayout.NORTH);

        String[] actCols = {"Time", "Item ID", "Action", "Remarks"};
        recentActivityModel = new DefaultTableModel(actCols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        recentActivityTable = new JTable(recentActivityModel);
        UITheme.styleTable(recentActivityTable);

        JScrollPane actScroll = new JScrollPane(recentActivityTable);
        actScroll.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        activityCard.add(actScroll, BorderLayout.CENTER);

        splitPanel.add(activityCard);
        center.add(splitPanel, BorderLayout.CENTER);

        p.add(center, BorderLayout.CENTER);
        return p;
    }

    // =========================================================================
    // Card 2: Manage Items Panel (Approve / Reject Reports, Status, Delete)
    // =========================================================================
    private JPanel buildManageItemsPanel() {
        JPanel p = new JPanel(new BorderLayout(0, 14));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel title = new JLabel("Manage Lost & Found Reports");
        title.setFont(UITheme.FONT_HEADER);
        title.setForeground(UITheme.NAVY_DARK);

        JButton exportBtn = UITheme.createSecondaryButton("📥 Export CSV");
        exportBtn.addActionListener(e -> ExportUtil.exportTableToCSV(adminItemsTable, this, "admin_items_report.csv"));
        top.add(title, BorderLayout.WEST);
        top.add(exportBtn, BorderLayout.EAST);
        p.add(top, BorderLayout.NORTH);

        // Filter Bar
        RoundedPanel filterCard = new RoundedPanel(14, Color.WHITE, UITheme.BORDER, 1);
        filterCard.setLayout(new FlowLayout(FlowLayout.LEFT, 14, 10));
        filterCard.setPreferredSize(new Dimension(0, 56));

        itemFilterCombo = new JComboBox<>(new String[]{
                "ALL ITEMS", "PENDING", "AVAILABLE", "CLAIM_PENDING", "RETURNED", "REJECTED"
        });
        UITheme.styleComboBox(itemFilterCombo);
        itemFilterCombo.addActionListener(e -> loadAdminItems());

        JButton refBtn = UITheme.createSecondaryButton("Refresh");
        refBtn.addActionListener(e -> loadAdminItems());

        filterCard.add(new JLabel("Filter Status:"));
        filterCard.add(itemFilterCombo);
        filterCard.add(refBtn);

        // Table
        RoundedPanel tableCard = new RoundedPanel(16, Color.WHITE, UITheme.BORDER, 1);
        tableCard.setLayout(new BorderLayout());
        tableCard.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        String[] cols = {"ID", "Type", "Item Name", "Category", "Location", "Date", "Status", "Reported By"};
        adminItemsModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        adminItemsTable = new JTable(adminItemsModel);
        UITheme.styleTable(adminItemsTable);

        adminItemsTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    viewSelectedAdminItem();
                }
            }
        });

        JScrollPane scroll = new JScrollPane(adminItemsTable);
        scroll.setBorder(null);
        tableCard.add(scroll, BorderLayout.CENTER);

        // Actions
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        actions.setOpaque(false);

        JButton viewBtn = UITheme.createSecondaryButton("View Full Details");
        viewBtn.addActionListener(e -> viewSelectedAdminItem());

        JButton approveBtn = UITheme.createSuccessButton("✓ Approve Report");
        approveBtn.addActionListener(e -> approveSelectedItemReport());

        JButton rejectBtn = UITheme.createDangerButton("✕ Reject Report");
        rejectBtn.addActionListener(e -> rejectSelectedItemReport());

        JButton markReturnedBtn = UITheme.createButton("Mark Returned", UITheme.PURPLE, Color.WHITE, new Color(126, 34, 206));
        markReturnedBtn.addActionListener(e -> markSelectedItemReturned());

        actions.add(viewBtn);
        actions.add(approveBtn);
        actions.add(rejectBtn);
        actions.add(markReturnedBtn);
        tableCard.add(actions, BorderLayout.SOUTH);

        JPanel center = new JPanel(new BorderLayout(0, 14));
        center.setOpaque(false);
        center.add(filterCard, BorderLayout.NORTH);
        center.add(tableCard, BorderLayout.CENTER);

        p.add(center, BorderLayout.CENTER);
        return p;
    }

    // =========================================================================
    // Card 3: Manage Claims Panel
    // =========================================================================
    private JPanel buildManageClaimsPanel() {
        JPanel p = new JPanel(new BorderLayout(0, 14));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel title = new JLabel("Ownership Claims Verification");
        title.setFont(UITheme.FONT_HEADER);
        title.setForeground(UITheme.NAVY_DARK);

        JButton exportBtn = UITheme.createSecondaryButton("📥 Export CSV");
        exportBtn.addActionListener(e -> ExportUtil.exportTableToCSV(adminClaimsTable, this, "claims_data.csv"));
        top.add(title, BorderLayout.WEST);
        top.add(exportBtn, BorderLayout.EAST);
        p.add(top, BorderLayout.NORTH);

        // Filter Bar
        RoundedPanel filterCard = new RoundedPanel(14, Color.WHITE, UITheme.BORDER, 1);
        filterCard.setLayout(new FlowLayout(FlowLayout.LEFT, 14, 10));
        filterCard.setPreferredSize(new Dimension(0, 56));

        claimFilterCombo = new JComboBox<>(new String[]{"ALL CLAIMS", "PENDING", "APPROVED", "REJECTED"});
        UITheme.styleComboBox(claimFilterCombo);
        claimFilterCombo.addActionListener(e -> loadAdminClaims());

        JButton refBtn = UITheme.createSecondaryButton("Refresh");
        refBtn.addActionListener(e -> loadAdminClaims());

        filterCard.add(new JLabel("Filter Status:"));
        filterCard.add(claimFilterCombo);
        filterCard.add(refBtn);

        // Table
        RoundedPanel tableCard = new RoundedPanel(16, Color.WHITE, UITheme.BORDER, 1);
        tableCard.setLayout(new BorderLayout());
        tableCard.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        String[] cols = {"Claim ID", "Item ID", "Item Name", "Student Name", "Student ID", "Phone", "Claim Date", "Status"};
        adminClaimsModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        adminClaimsTable = new JTable(adminClaimsModel);
        UITheme.styleTable(adminClaimsTable);

        adminClaimsTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    reviewSelectedClaim();
                }
            }
        });

        JScrollPane scroll = new JScrollPane(adminClaimsTable);
        scroll.setBorder(null);
        tableCard.add(scroll, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        actions.setOpaque(false);

        JButton reviewBtn = UITheme.createPrimaryButton("Review & Decide Claim");
        reviewBtn.addActionListener(e -> reviewSelectedClaim());

        JButton markReturnedBtn = UITheme.createButton("Complete Handover (Returned)", UITheme.PURPLE, Color.WHITE, new Color(126, 34, 206));
        markReturnedBtn.addActionListener(e -> markClaimItemReturned());

        actions.add(markReturnedBtn);
        actions.add(reviewBtn);
        tableCard.add(actions, BorderLayout.SOUTH);

        JPanel center = new JPanel(new BorderLayout(0, 14));
        center.setOpaque(false);
        center.add(filterCard, BorderLayout.NORTH);
        center.add(tableCard, BorderLayout.CENTER);

        p.add(center, BorderLayout.CENTER);
        return p;
    }

    // =========================================================================
    // Card 4: Manage Student Accounts Panel
    // =========================================================================
    private JPanel buildManageStudentsPanel() {
        JPanel p = new JPanel(new BorderLayout(0, 14));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel title = new JLabel("Registered Student Accounts");
        title.setFont(UITheme.FONT_HEADER);
        title.setForeground(UITheme.NAVY_DARK);

        JButton exportBtn = UITheme.createSecondaryButton("📥 Export CSV");
        exportBtn.addActionListener(e -> ExportUtil.exportTableToCSV(studentsTable, this, "students_registry.csv"));
        top.add(title, BorderLayout.WEST);
        top.add(exportBtn, BorderLayout.EAST);
        p.add(top, BorderLayout.NORTH);

        RoundedPanel tableCard = new RoundedPanel(16, Color.WHITE, UITheme.BORDER, 1);
        tableCard.setLayout(new BorderLayout());
        tableCard.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        String[] cols = {"User ID", "Student Name", "Student ID", "Email", "Phone", "Department", "Semester", "Joined"};
        studentsModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        studentsTable = new JTable(studentsModel);
        UITheme.styleTable(studentsTable);

        JScrollPane scroll = new JScrollPane(studentsTable);
        scroll.setBorder(null);
        tableCard.add(scroll, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        actions.setOpaque(false);
        JButton refBtn = UITheme.createSecondaryButton("Refresh Students");
        refBtn.addActionListener(e -> loadStudents());
        actions.add(refBtn);
        tableCard.add(actions, BorderLayout.SOUTH);

        p.add(tableCard, BorderLayout.CENTER);
        return p;
    }

    // =========================================================================
    // Card 5: Item History & Audit Logs Panel
    // =========================================================================
    private JPanel buildItemHistoryPanel() {
        JPanel p = new JPanel(new BorderLayout(0, 14));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel title = new JLabel("Audit Log & Item Action History");
        title.setFont(UITheme.FONT_HEADER);
        title.setForeground(UITheme.NAVY_DARK);

        JButton exportBtn = UITheme.createSecondaryButton("📥 Export CSV");
        exportBtn.addActionListener(e -> ExportUtil.exportTableToCSV(historyTable, this, "audit_history.csv"));
        top.add(title, BorderLayout.WEST);
        top.add(exportBtn, BorderLayout.EAST);
        p.add(top, BorderLayout.NORTH);

        RoundedPanel tableCard = new RoundedPanel(16, Color.WHITE, UITheme.BORDER, 1);
        tableCard.setLayout(new BorderLayout());
        tableCard.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        String[] cols = {"Log ID", "Item ID", "Item Name", "Admin", "Action", "Remarks", "Timestamp"};
        historyModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        historyTable = new JTable(historyModel);
        UITheme.styleTable(historyTable);
        historyTable.getColumnModel().getColumn(5).setPreferredWidth(280);

        JScrollPane scroll = new JScrollPane(historyTable);
        scroll.setBorder(null);
        tableCard.add(scroll, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        actions.setOpaque(false);
        JButton refBtn = UITheme.createSecondaryButton("Refresh Logs");
        refBtn.addActionListener(e -> loadHistory());
        actions.add(refBtn);
        tableCard.add(actions, BorderLayout.SOUTH);

        p.add(tableCard, BorderLayout.CENTER);
        return p;
    }

    private void switchCard(String name) {
        cardLayout.show(contentPanel, name);
        for (JButton b : navButtons) {
            if (b.getText().toUpperCase().contains(name)) {
                b.setBackground(UITheme.ACCENT_BLUE);
                b.setForeground(Color.WHITE);
            } else {
                b.setBackground(UITheme.NAVY_DARK);
                b.setForeground(UITheme.TEXT_LIGHT);
            }
        }
    }

    // =========================================================================
    // Data Loading & Handlers
    // =========================================================================
    public void refreshAllData() {
        try {
            int students = userDAO.countTotalStudents();
            int lost = itemDAO.countByType("LOST");
            int found = itemDAO.countByType("FOUND");
            int pendingReports = itemDAO.countByStatus("PENDING");
            int pendingClaims = claimDAO.countPendingClaims();
            int returned = itemDAO.countByStatus("RETURNED");

            totalStudentsStat.setValue(String.valueOf(students));
            totalLostStat.setValue(String.valueOf(lost));
            totalFoundStat.setValue(String.valueOf(found));
            pendingReportsStat.setValue(String.valueOf(pendingReports));
            pendingClaimsStat.setValue(String.valueOf(pendingClaims));
            returnedItemsStat.setValue(String.valueOf(returned));

            // Update Chart
            statsChart.setBars(Arrays.asList(
                    new BarChartPanel.BarItem("Lost Reports", lost, UITheme.WARNING),
                    new BarChartPanel.BarItem("Found Reports", found, UITheme.SUCCESS),
                    new BarChartPanel.BarItem("Pending Review", pendingReports, UITheme.DANGER),
                    new BarChartPanel.BarItem("Pending Claims", pendingClaims, UITheme.PURPLE),
                    new BarChartPanel.BarItem("Returned Items", returned, new Color(13, 148, 136))
            ));

            loadRecentActivities();
            loadAdminItems();
            loadAdminClaims();
            loadStudents();
            loadHistory();

        } catch (SQLException e) {
            System.err.println("[AdminDashboard] Refresh error: " + e.getMessage());
        }
    }

    private void loadRecentActivities() {
        try {
            List<ItemHistory> recents = historyDAO.getRecentHistory(10);
            recentActivityModel.setRowCount(0);
            for (ItemHistory h : recents) {
                recentActivityModel.addRow(new Object[]{
                        h.getActionDate(),
                        h.getItemId(),
                        h.getAction(),
                        h.getRemarks()
                });
            }
        } catch (SQLException e) {
            System.err.println("Recent activity load failed: " + e.getMessage());
        }
    }

    private void loadAdminItems() {
        String filter = itemFilterCombo != null ? (String) itemFilterCombo.getSelectedItem() : "ALL ITEMS";
        try {
            List<Item> all = itemService.getAllItems();
            adminItemList.clear();
            for (Item i : all) {
                if ("ALL ITEMS".equals(filter) || i.getStatus().equalsIgnoreCase(filter)) {
                    adminItemList.add(i);
                }
            }

            adminItemsModel.setRowCount(0);
            for (Item i : adminItemList) {
                adminItemsModel.addRow(new Object[]{
                        i.getItemId(), i.getItemType(), i.getItemName(), i.getCategory(),
                        i.getLocation(), i.getItemDate(), i.getStatus(),
                        i.getUserName() != null ? i.getUserName() : "User #" + i.getUserId()
                });
            }
        } catch (SQLException e) {
            System.err.println("Admin items load failed: " + e.getMessage());
        }
    }

    private void loadAdminClaims() {
        String filter = claimFilterCombo != null ? (String) claimFilterCombo.getSelectedItem() : "ALL CLAIMS";
        try {
            List<Claim> all = claimService.getAllClaims();
            adminClaimsList.clear();
            for (Claim c : all) {
                if ("ALL CLAIMS".equals(filter) || c.getClaimStatus().equalsIgnoreCase(filter)) {
                    adminClaimsList.add(c);
                }
            }

            adminClaimsModel.setRowCount(0);
            for (Claim c : adminClaimsList) {
                adminClaimsModel.addRow(new Object[]{
                        c.getClaimId(), c.getItemId(), c.getItemName(),
                        c.getUserName(), c.getStudentId(), c.getUserPhone(),
                        c.getClaimDate(), c.getClaimStatus()
                });
            }
        } catch (SQLException e) {
            System.err.println("Admin claims load failed: " + e.getMessage());
        }
    }

    private void loadStudents() {
        try {
            studentsList = userDAO.getAllStudents();
            studentsModel.setRowCount(0);
            for (User s : studentsList) {
                studentsModel.addRow(new Object[]{
                        s.getUserId(), s.getName(), s.getStudentId(),
                        s.getEmail(), s.getPhone(), s.getDepartment(),
                        s.getSemester(), s.getCreatedAt()
                });
            }
        } catch (SQLException e) {
            System.err.println("Students load failed: " + e.getMessage());
        }
    }

    private void loadHistory() {
        try {
            List<ItemHistory> logs = historyDAO.getAllHistory();
            historyModel.setRowCount(0);
            for (ItemHistory h : logs) {
                historyModel.addRow(new Object[]{
                        h.getHistoryId(), h.getItemId(), h.getItemName(),
                        h.getAdminName() != null ? h.getAdminName() : "System",
                        h.getAction(), h.getRemarks(), h.getActionDate()
                });
            }
        } catch (SQLException e) {
            System.err.println("History load failed: " + e.getMessage());
        }
    }

    private void viewSelectedAdminItem() {
        int r = adminItemsTable.getSelectedRow();
        if (r >= 0 && r < adminItemList.size()) {
            new ItemDetailsFrame(adminItemList.get(r), this::refreshAllData).setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "Please select an item from the table.", "Notice", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void approveSelectedItemReport() {
        int r = adminItemsTable.getSelectedRow();
        if (r < 0 || r >= adminItemList.size()) {
            JOptionPane.showMessageDialog(this, "Please select a report row to approve.", "Notice", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        Item item = adminItemList.get(r);
        String remarks = JOptionPane.showInputDialog(this, "Remarks for approving report #" + item.getItemId() + ":", "Report Verified");
        if (remarks != null) {
            try {
                boolean ok = itemService.approveItemReport(item.getItemId(), currentAdmin.getUserId(), remarks);
                if (ok) {
                    JOptionPane.showMessageDialog(this, "Report approved and set to AVAILABLE.", "Success", JOptionPane.INFORMATION_MESSAGE);
                    refreshAllData();
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Approval failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void rejectSelectedItemReport() {
        int r = adminItemsTable.getSelectedRow();
        if (r < 0 || r >= adminItemList.size()) {
            JOptionPane.showMessageDialog(this, "Please select a report row to reject.", "Notice", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        Item item = adminItemList.get(r);
        String remarks = JOptionPane.showInputDialog(this, "Rejection justification remarks for report #" + item.getItemId() + ":", "Report Incomplete / Duplicate");
        if (remarks != null) {
            try {
                boolean ok = itemService.rejectItemReport(item.getItemId(), currentAdmin.getUserId(), remarks);
                if (ok) {
                    JOptionPane.showMessageDialog(this, "Report rejected.", "Success", JOptionPane.INFORMATION_MESSAGE);
                    refreshAllData();
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Rejection failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void markSelectedItemReturned() {
        int r = adminItemsTable.getSelectedRow();
        if (r < 0 || r >= adminItemList.size()) {
            JOptionPane.showMessageDialog(this, "Please select an item row to mark as returned.", "Notice", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        Item item = adminItemList.get(r);
        String remarks = JOptionPane.showInputDialog(this, "Handover notes / recipient identity for Item #" + item.getItemId() + ":", "Item Handed Over");
        if (remarks != null) {
            try {
                boolean ok = claimService.markItemReturned(item.getItemId(), currentAdmin.getUserId(), remarks);
                if (ok) {
                    JOptionPane.showMessageDialog(this, "Item marked as RETURNED in database transaction!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    refreshAllData();
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Transaction failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void reviewSelectedClaim() {
        int r = adminClaimsTable.getSelectedRow();
        if (r < 0 || r >= adminClaimsList.size()) {
            JOptionPane.showMessageDialog(this, "Please select a claim row to review.", "Notice", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        Claim claim = adminClaimsList.get(r);
        new ManageClaimsFrame(this::refreshAllData).setVisible(true);
    }

    private void markClaimItemReturned() {
        int r = adminClaimsTable.getSelectedRow();
        if (r < 0 || r >= adminClaimsList.size()) {
            JOptionPane.showMessageDialog(this, "Please select a claim row.", "Notice", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        Claim claim = adminClaimsList.get(r);
        String remarks = JOptionPane.showInputDialog(this,
                "Enter handover remarks (e.g. Verified student signature & student ID card):",
                "Physical Handover Complete");
        if (remarks != null) {
            try {
                boolean ok = claimService.markItemReturned(claim.getItemId(), currentAdmin.getUserId(), remarks);
                if (ok) {
                    JOptionPane.showMessageDialog(this, "Item #" + claim.getItemId() + " recorded as RETURNED via transaction!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    refreshAllData();
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Transaction error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handleLogout() {
        int res = JOptionPane.showConfirmDialog(this, "Are you sure you want to sign out from Admin Control Center?", "Sign Out", JOptionPane.YES_NO_OPTION);
        if (res == JOptionPane.YES_OPTION) {
            SessionManager.logout();
            new LoginFrame("ADMIN").setVisible(true);
            dispose();
        }
    }
}
