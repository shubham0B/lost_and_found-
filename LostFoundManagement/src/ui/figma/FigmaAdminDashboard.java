package ui.figma;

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
import ui.ItemDetailsFrame;
import ui.components.PlaceholderTextField;
import ui.components.RoundedPanel;
import util.ExportUtil;
import util.SessionManager;

import java.awt.Component;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Screen: Complete Figma Administrator Workspace (App Shell + Topbar + Sidebar + All Admin Views)
 */
public class FigmaAdminDashboard extends JFrame {

    private final UserDAO userDAO;
    private final ItemDAO itemDAO;
    private final ClaimDAO claimDAO;
    private final HistoryDAO historyDAO;
    private final ItemService itemService;
    private final ClaimService claimService;

    private User currentAdmin;

    // Shell
    private CardLayout cardLayout;
    private JPanel mainContent;
    private JLabel topbarTitle;
    private JLabel topbarSubtitle;
    private List<JButton> sidebarNavBtns = new ArrayList<>();
    private JLabel claimsBadgeLabel;
    private JButton bellBtn;
    private boolean hasUnreadNotifications = true;

    // Dashboard Metric Cards & Charts
    private FigmaComponents.StatCard totalStudentsStat;
    private FigmaComponents.StatCard totalReportsStat;
    private FigmaComponents.StatCard lostStat;
    private FigmaComponents.StatCard foundStat;
    private FigmaComponents.StatCard pendingClaimsStat;
    private FigmaComponents.StatCard returnedStat;
    private FigmaComponents.DonutChart donutChart;
    private FigmaComponents.BarChart adminBarChart;

    // Tables
    private JTable recentSubmissionsTable;
    private DefaultTableModel recentSubmissionsModel;
    private List<Item> recentItemList = new ArrayList<>();

    private JTable manageItemsTable;
    private DefaultTableModel manageItemsModel;
    private List<Item> manageItemList = new ArrayList<>();
    private JComboBox<String> itemsFilterCombo;

    private JTable manageClaimsTable;
    private DefaultTableModel manageClaimsModel;
    private List<Claim> manageClaimsList = new ArrayList<>();
    private JComboBox<String> claimsFilterCombo;

    private JTable studentsTable;
    private DefaultTableModel studentsModel;
    private List<User> studentsList = new ArrayList<>();

    public FigmaAdminDashboard() {
        super("FindIt • Administrator Workspace");
        this.currentAdmin = SessionManager.getCurrentUser();
        if (this.currentAdmin == null || !this.currentAdmin.isAdmin()) {
            this.currentAdmin = new User(1, "Arjun Rao", null, "admin@college.edu", "", "9876543210", "Campus Administration", "Staff", "ADMIN", null);
            SessionManager.login(currentAdmin);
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
        setSize(1240, 820);
        setMinimumSize(new Dimension(1080, 720));
        setLocationRelativeTo(null);
        getContentPane().setBackground(FigmaTheme.BG);
        setLayout(new BorderLayout());

        // =====================================================================
        // 1. Sidebar (Figma `.sidebar` 230px, White background, line border)
        // =====================================================================
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(230, 820));
        sidebar.setBackground(Color.WHITE);
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, FigmaTheme.LINE));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(16, 12, 16, 12));

        // Logo
        sidebar.add(FigmaTheme.createLogo(false));
        sidebar.add(Box.createVerticalStrut(14));

        // Workspace Label
        JLabel wsLabel = new JLabel("ADMIN WORKSPACE");
        wsLabel.setFont(FigmaTheme.FONT_EYEBROW);
        wsLabel.setForeground(new Color(0xA2, 0xAD, 0xBC));
        wsLabel.setBorder(BorderFactory.createEmptyBorder(0, 8, 8, 8));
        sidebar.add(wsLabel);
        sidebar.add(Box.createVerticalStrut(4));

        // Nav Items from Figma
        addSidebarBtn(sidebar, "Dashboard", "admin", true, null);
        addSidebarBtn(sidebar, "Manage Students", "students", false, null);
        addSidebarBtn(sidebar, "Manage Lost Items", "manage-lost", false, null);
        addSidebarBtn(sidebar, "Manage Found Items", "manage-found", false, null);
        addSidebarBtn(sidebar, "Manage Claims", "manage-claims", false, "0");
        addSidebarBtn(sidebar, "Returned Items", "manage-returned", false, null);

        sidebar.add(Box.createVerticalGlue());

        // Bottom profile & logout
        JPanel sideBottom = new JPanel();
        sideBottom.setLayout(new BoxLayout(sideBottom, BoxLayout.Y_AXIS));
        sideBottom.setOpaque(false);
        sideBottom.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(0xEE, 0xF1, 0xF5)));

        JButton logoutBtn = new JButton("Log out");
        logoutBtn.setFont(FigmaTheme.FONT_BODY);
        logoutBtn.setForeground(FigmaTheme.MUTED);
        logoutBtn.setContentAreaFilled(false);
        logoutBtn.setBorderPainted(false);
        logoutBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logoutBtn.setHorizontalAlignment(JButton.LEFT);
        logoutBtn.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        logoutBtn.setMaximumSize(new Dimension(206, 36));
        logoutBtn.addActionListener(e -> handleLogout());

        sideBottom.add(Box.createVerticalStrut(10));
        sideBottom.add(logoutBtn);
        sidebar.add(sideBottom);

        add(sidebar, BorderLayout.WEST);

        // =====================================================================
        // 2. Right Main Column (Topbar + Views)
        // =====================================================================
        JPanel mainColumn = new JPanel(new BorderLayout());
        mainColumn.setOpaque(false);

        // Topbar
        JPanel topbar = new JPanel(new BorderLayout());
        topbar.setPreferredSize(new Dimension(0, 68));
        topbar.setBackground(Color.WHITE);
        topbar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, FigmaTheme.LINE),
                BorderFactory.createEmptyBorder(0, 28, 0, 28)
        ));

        JPanel topTitles = new JPanel();
        topTitles.setLayout(new BoxLayout(topTitles, BoxLayout.Y_AXIS));
        topTitles.setOpaque(false);
        topbarTitle = new JLabel("Dashboard");
        topbarTitle.setFont(new Font("Inter", Font.BOLD, 17));
        topbarTitle.setForeground(FigmaTheme.INK);

        topbarSubtitle = new JLabel("Administrator workspace");
        topbarSubtitle.setFont(FigmaTheme.FONT_SMALL);
        topbarSubtitle.setForeground(FigmaTheme.MUTED);

        topTitles.add(Box.createVerticalStrut(14));
        topTitles.add(topbarTitle);
        topTitles.add(topbarSubtitle);
        topbar.add(topTitles, BorderLayout.WEST);

        // Topbar Profile
        JPanel topActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 16));
        topActions.setOpaque(false);

        // Bell Icon button with amber dot
        bellBtn = new JButton("🔔") {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (hasUnreadNotifications) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(FigmaTheme.AMBER);
                    g2.fillOval(getWidth() - 10, 6, 6, 6);
                    g2.dispose();
                }
            }
        };
        bellBtn.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
        bellBtn.setPreferredSize(new Dimension(36, 36));
        bellBtn.setBackground(Color.WHITE);
        bellBtn.setBorder(BorderFactory.createLineBorder(FigmaTheme.LINE, 1));
        bellBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        bellBtn.setToolTipText("Admin Alerts");
        bellBtn.addActionListener(e -> showAdminNotificationCenter(bellBtn));
        topActions.add(bellBtn);

        JLabel avatar = new JLabel("AR", JLabel.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(FigmaTheme.BLUE_LIGHT);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        avatar.setPreferredSize(new Dimension(36, 36));
        avatar.setFont(new Font("Inter", Font.BOLD, 12));
        avatar.setForeground(FigmaTheme.BLUE);
        topActions.add(avatar);

        JPanel userMeta = new JPanel();
        userMeta.setLayout(new BoxLayout(userMeta, BoxLayout.Y_AXIS));
        userMeta.setOpaque(false);

        JLabel nameLbl = new JLabel(currentAdmin.getName());
        nameLbl.setFont(FigmaTheme.FONT_BODY_BOLD);
        nameLbl.setForeground(FigmaTheme.INK);

        JLabel deptLbl = new JLabel("System Administrator");
        deptLbl.setFont(new Font("Inter", Font.PLAIN, 10));
        deptLbl.setForeground(FigmaTheme.MUTED);

        userMeta.add(nameLbl);
        userMeta.add(deptLbl);
        topActions.add(userMeta);

        topbar.add(topActions, BorderLayout.EAST);
        mainColumn.add(topbar, BorderLayout.NORTH);

        // CardLayout Area
        cardLayout = new CardLayout();
        mainContent = new JPanel(cardLayout);
        mainContent.setOpaque(false);

        mainContent.add(buildAdminOverview(), "admin");
        mainContent.add(buildManageItemsView(), "manage-items");
        mainContent.add(buildManageClaimsView(), "manage-claims");
        mainContent.add(buildStudentsView(), "students");

        mainColumn.add(mainContent, BorderLayout.CENTER);
        add(mainColumn, BorderLayout.CENTER);
    }

    private void addSidebarBtn(JPanel sidebar, String label, String pageKey, boolean active, String badgeCount) {
        JPanel btnPanel = new JPanel(new BorderLayout());
        btnPanel.setOpaque(false);
        btnPanel.setMaximumSize(new Dimension(206, 40));

        JButton btn = new JButton(label);
        btn.setFont(FigmaTheme.FONT_BODY);
        btn.setForeground(active ? FigmaTheme.BLUE : FigmaTheme.MUTED);
        btn.setBackground(active ? FigmaTheme.BLUE_LIGHT : Color.WHITE);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setHorizontalAlignment(JButton.LEFT);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));

        btn.addActionListener(e -> navigateTo(pageKey));
        sidebarNavBtns.add(btn);
        btnPanel.add(btn, BorderLayout.CENTER);

        if (badgeCount != null) {
            JLabel b = new JLabel(badgeCount);
            b.setFont(new Font("Inter", Font.BOLD, 10));
            b.setForeground(FigmaTheme.AMBER_TEXT);
            b.setOpaque(true);
            b.setBackground(FigmaTheme.AMBER_BG);
            b.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
            b.setVisible(!"0".equals(badgeCount));
            if ("manage-claims".equals(pageKey)) {
                claimsBadgeLabel = b;
            }
            btnPanel.add(b, BorderLayout.EAST);
        }

        sidebar.add(btnPanel);
        sidebar.add(Box.createVerticalStrut(4));
    }

    public void navigateTo(String pageKey) {
        for (JButton b : sidebarNavBtns) {
            b.setBackground(Color.WHITE);
            b.setForeground(FigmaTheme.MUTED);
        }

        if ("admin".equalsIgnoreCase(pageKey)) {
            topbarTitle.setText("Dashboard");
            cardLayout.show(mainContent, "admin");
            setBtnActive("Dashboard");
        } else if (pageKey.startsWith("manage-lost") || pageKey.startsWith("manage-found") || pageKey.startsWith("manage-returned") || "manage-items".equalsIgnoreCase(pageKey)) {
            topbarTitle.setText("Manage Items");
            if (pageKey.contains("lost")) itemsFilterCombo.setSelectedItem("LOST");
            else if (pageKey.contains("found")) itemsFilterCombo.setSelectedItem("FOUND");
            else if (pageKey.contains("returned")) itemsFilterCombo.setSelectedItem("RETURNED");
            else itemsFilterCombo.setSelectedItem("ALL ITEMS");
            cardLayout.show(mainContent, "manage-items");
            setBtnActive(pageKey.contains("lost") ? "Manage Lost Items" : pageKey.contains("found") ? "Manage Found Items" : "Returned Items");
        } else if ("manage-claims".equalsIgnoreCase(pageKey)) {
            topbarTitle.setText("Manage Claims");
            cardLayout.show(mainContent, "manage-claims");
            setBtnActive("Manage Claims");
        } else if ("students".equalsIgnoreCase(pageKey)) {
            topbarTitle.setText("Manage Students");
            cardLayout.show(mainContent, "students");
            setBtnActive("Manage Students");
        }
        refreshAllData();
    }

    private void setBtnActive(String label) {
        for (JButton b : sidebarNavBtns) {
            if (b.getText().equalsIgnoreCase(label)) {
                b.setBackground(FigmaTheme.BLUE_LIGHT);
                b.setForeground(FigmaTheme.BLUE);
            }
        }
    }

    // =========================================================================
    // View 1: Admin Overview
    // =========================================================================
    private JPanel buildAdminOverview() {
        JPanel p = new JPanel(new BorderLayout(0, 16));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(22, 28, 28, 28));

        JPanel scrollWrapper = new JPanel();
        scrollWrapper.setLayout(new BoxLayout(scrollWrapper, BoxLayout.Y_AXIS));
        scrollWrapper.setOpaque(false);

        // Header
        JPanel headRow = new JPanel(new BorderLayout());
        headRow.setOpaque(false);
        headRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));

        JPanel ht = new JPanel();
        ht.setLayout(new BoxLayout(ht, BoxLayout.Y_AXIS));
        ht.setOpaque(false);
        JLabel eye = new JLabel("ADMIN OVERVIEW · LIVE");
        eye.setFont(FigmaTheme.FONT_EYEBROW);
        eye.setForeground(FigmaTheme.BLUE);
        JLabel tit = new JLabel("Good morning, " + currentAdmin.getName().split(" ")[0]);
        tit.setFont(FigmaTheme.FONT_TITLE);
        tit.setForeground(FigmaTheme.INK);
        ht.add(eye);
        ht.add(tit);
        headRow.add(ht, BorderLayout.WEST);

        JPanel headBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        headBtns.setOpaque(false);
        JButton printReportBtn = FigmaTheme.createButton("🖨️ Print report", "secondary");
        printReportBtn.addActionListener(e -> ExportUtil.printTableReport(recentSubmissionsTable, "Campus Lost & Found Overview Report", this));
        JButton exportBtn = FigmaTheme.createButton("Export report", "outline");
        exportBtn.addActionListener(e -> ExportUtil.exportTableToCSV(recentSubmissionsTable, this, "admin_overview_export.csv"));
        headBtns.add(printReportBtn);
        headBtns.add(exportBtn);
        headRow.add(headBtns, BorderLayout.EAST);
        scrollWrapper.add(headRow);
        scrollWrapper.add(Box.createVerticalStrut(18));

        // 6 Stats Cards Grid (3x2)
        JPanel statsGrid = new JPanel(new GridLayout(2, 3, 14, 14));
        statsGrid.setOpaque(false);
        statsGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));

        totalStudentsStat = new FigmaComponents.StatCard("Total Students", "0", "👥", FigmaTheme.BLUE_LIGHT, FigmaTheme.BLUE, "Registered accounts");
        totalReportsStat = new FigmaComponents.StatCard("Total Reports", "0", "📄", FigmaTheme.VIOLET_BG, FigmaTheme.VIOLET, "0 lost · 0 found");
        lostStat = new FigmaComponents.StatCard("Lost Items", "0", "🔍", FigmaTheme.RED_BG, FigmaTheme.RED, null);
        foundStat = new FigmaComponents.StatCard("Found Items", "0", "📦", FigmaTheme.BLUE_LIGHT, FigmaTheme.BLUE, null);
        pendingClaimsStat = new FigmaComponents.StatCard("Pending Claims", "0", "⏳", FigmaTheme.AMBER_BG, FigmaTheme.AMBER, "All caught up");
        returnedStat = new FigmaComponents.StatCard("Returned Items", "0", "✓", FigmaTheme.GREEN_BG, FigmaTheme.GREEN, "0% return rate");

        statsGrid.add(totalStudentsStat);
        statsGrid.add(totalReportsStat);
        statsGrid.add(lostStat);
        statsGrid.add(foundStat);
        statsGrid.add(pendingClaimsStat);
        statsGrid.add(returnedStat);
        scrollWrapper.add(statsGrid);
        scrollWrapper.add(Box.createVerticalStrut(20));

        // Middle Split: Dual Bar Chart + Donut Distribution Chart
        JPanel chartSplit = new JPanel(new GridLayout(1, 2, 16, 0));
        chartSplit.setOpaque(false);
        chartSplit.setMaximumSize(new Dimension(Integer.MAX_VALUE, 210));

        adminBarChart = new FigmaComponents.BarChart();
        donutChart = new FigmaComponents.DonutChart();

        chartSplit.add(adminBarChart);
        chartSplit.add(donutChart);
        scrollWrapper.add(chartSplit);
        scrollWrapper.add(Box.createVerticalStrut(20));

        // Lower Submissions Table
        RoundedPanel tableCard = new RoundedPanel(14, Color.WHITE, FigmaTheme.LINE, 1);
        tableCard.setLayout(new BorderLayout());
        tableCard.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        tableCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 220));

        JLabel subTit = new JLabel("Recent Submissions Across Campus");
        subTit.setFont(FigmaTheme.FONT_SECTION);
        subTit.setForeground(FigmaTheme.INK);
        tableCard.add(subTit, BorderLayout.NORTH);

        recentSubmissionsModel = new DefaultTableModel(new String[]{"#", "Case ID", "Item Name", "Type", "Location", "Date", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        recentSubmissionsTable = new JTable(recentSubmissionsModel);
        FigmaTheme.styleTable(recentSubmissionsTable);
        recentSubmissionsTable.setAutoCreateRowSorter(true);
        recentSubmissionsTable.getColumnModel().getColumn(0).setMaxWidth(50);
        recentSubmissionsTable.getColumnModel().getColumn(0).setPreferredWidth(45);
        recentSubmissionsTable.getColumnModel().getColumn(1).setPreferredWidth(85);
        recentSubmissionsTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int r = recentSubmissionsTable.getSelectedRow();
                    if (r >= 0) {
                        int m = recentSubmissionsTable.convertRowIndexToModel(r);
                        if (m >= 0 && m < recentItemList.size()) {
                            new ItemDetailsFrame(recentItemList.get(m), FigmaAdminDashboard.this::refreshAllData).setVisible(true);
                        }
                    }
                }
            }
        });

        JScrollPane scroll = new JScrollPane(recentSubmissionsTable);
        scroll.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        FigmaTheme.styleScrollPane(scroll);
        tableCard.add(scroll, BorderLayout.CENTER);
        scrollWrapper.add(tableCard);

        JScrollPane outer = new JScrollPane(scrollWrapper);
        FigmaTheme.enableSmartMouseWheel(outer, scroll, recentSubmissionsTable, tableCard, adminBarChart, donutChart);
        p.add(outer, BorderLayout.CENTER);
        return p;
    }

    // =========================================================================
    // View 2: Manage Items (Approve / Reject / Return)
    // =========================================================================
    private JPanel buildManageItemsView() {
        JPanel p = new JPanel(new BorderLayout(0, 16));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(22, 28, 28, 28));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel title = new JLabel("Manage Items");
        title.setFont(FigmaTheme.FONT_TITLE);
        title.setForeground(FigmaTheme.INK);

        itemsFilterCombo = new JComboBox<>(new String[]{"ALL ITEMS", "LOST", "FOUND", "PENDING", "AVAILABLE", "RETURNED"});
        FigmaTheme.styleSelect(itemsFilterCombo);
        itemsFilterCombo.addActionListener(e -> loadManageItems());

        top.add(title, BorderLayout.WEST);
        top.add(itemsFilterCombo, BorderLayout.EAST);
        p.add(top, BorderLayout.NORTH);

        RoundedPanel tableCard = new RoundedPanel(16, Color.WHITE, FigmaTheme.LINE, 1);
        tableCard.setLayout(new BorderLayout());
        tableCard.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        manageItemsModel = new DefaultTableModel(new String[]{"#", "Case ID", "Item Name", "Type", "Category", "Location", "Date", "Status", "Reporter"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        manageItemsTable = new JTable(manageItemsModel);
        FigmaTheme.styleTable(manageItemsTable);
        manageItemsTable.setAutoCreateRowSorter(true);

        JScrollPane scroll = new JScrollPane(manageItemsTable);
        FigmaTheme.styleScrollPane(scroll);
        tableCard.add(scroll, BorderLayout.CENTER);

        // Actions: View, Locker Tag, Approve, Reject
        JPanel bottomRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        bottomRow.setOpaque(false);

        JButton viewBtn = FigmaTheme.createButton("View Details", "secondary");
        viewBtn.addActionListener(e -> viewSelectedManageItem());

        JButton tagBtn = FigmaTheme.createButton("🏷️ Locker Tag", "secondary");
        tagBtn.setToolTipText("Generate printable physical vault custody slip");
        tagBtn.addActionListener(e -> {
            int r = manageItemsTable.getSelectedRow();
            if (r >= 0) {
                int m = manageItemsTable.convertRowIndexToModel(r);
                if (m >= 0 && m < manageItemList.size()) {
                    ExportUtil.printLockerTag(manageItemList.get(m), this);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select an item from the table first.", "Selection Required", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        JButton approveBtn = FigmaTheme.createButton("✓ Approve", "primary");
        approveBtn.addActionListener(e -> approveSelectedItem());

        JButton rejectBtn = FigmaTheme.createButton("✕ Reject", "danger");
        rejectBtn.addActionListener(e -> rejectSelectedItem());

        bottomRow.add(tagBtn);
        bottomRow.add(viewBtn);
        bottomRow.add(approveBtn);
        bottomRow.add(rejectBtn);
        tableCard.add(bottomRow, BorderLayout.SOUTH);

        p.add(tableCard, BorderLayout.CENTER);
        return p;
    }

    // =========================================================================
    // View 3: Manage Claims (Adjudicate Claims with ACID transactions)
    // =========================================================================
    private JPanel buildManageClaimsView() {
        JPanel p = new JPanel(new BorderLayout(0, 16));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(22, 28, 28, 28));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel title = new JLabel("Manage Ownership Claims");
        title.setFont(FigmaTheme.FONT_TITLE);
        title.setForeground(FigmaTheme.INK);

        claimsFilterCombo = new JComboBox<>(new String[]{"ALL CLAIMS", "PENDING", "APPROVED", "REJECTED"});
        FigmaTheme.styleSelect(claimsFilterCombo);
        claimsFilterCombo.addActionListener(e -> loadManageClaims());

        top.add(title, BorderLayout.WEST);
        top.add(claimsFilterCombo, BorderLayout.EAST);
        p.add(top, BorderLayout.NORTH);

        RoundedPanel tableCard = new RoundedPanel(16, Color.WHITE, FigmaTheme.LINE, 1);
        tableCard.setLayout(new BorderLayout());
        tableCard.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        manageClaimsModel = new DefaultTableModel(new String[]{"#", "Claim ID", "Case ID", "Item Name", "Student", "Student ID", "Claim Date", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        manageClaimsTable = new JTable(manageClaimsModel);
        FigmaTheme.styleTable(manageClaimsTable);
        manageClaimsTable.setAutoCreateRowSorter(true);

        JScrollPane scroll = new JScrollPane(manageClaimsTable);
        FigmaTheme.styleScrollPane(scroll);
        tableCard.add(scroll, BorderLayout.CENTER);

        JPanel bottomRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        bottomRow.setOpaque(false);

        JButton slipBtn = FigmaTheme.createButton("📄 Return Receipt", "secondary");
        slipBtn.setToolTipText("Generate official signed handover receipt");
        slipBtn.addActionListener(e -> {
            int r = manageClaimsTable.getSelectedRow();
            if (r >= 0) {
                int m = manageClaimsTable.convertRowIndexToModel(r);
                if (m >= 0 && m < manageClaimsList.size()) {
                    Claim c = manageClaimsList.get(m);
                    try {
                        Item item = itemDAO.findById(c.getItemId());
                        if (item != null) {
                            ExportUtil.printHandoverReceipt(item, c.getUserName(), c.getStudentId(), c.getAdminRemarks(), this);
                        }
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(this, "Could not load item details: " + ex.getMessage());
                    }
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please select a claim from the table first.", "Selection Required", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        JButton reviewBtn = FigmaTheme.createButton("Review Proof & Decide", "primary");
        reviewBtn.addActionListener(e -> reviewSelectedClaim());

        JButton returnBtn = FigmaTheme.createButton("Mark Handed Over (Returned)", "outline");
        returnBtn.addActionListener(e -> markClaimReturned());

        bottomRow.add(slipBtn);
        bottomRow.add(returnBtn);
        bottomRow.add(reviewBtn);
        tableCard.add(bottomRow, BorderLayout.SOUTH);

        p.add(tableCard, BorderLayout.CENTER);
        return p;
    }

    // =========================================================================
    // View 4: Student Accounts
    // =========================================================================
    private JPanel buildStudentsView() {
        JPanel p = new JPanel(new BorderLayout(0, 16));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(22, 28, 28, 28));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel title = new JLabel("Student Management");
        title.setFont(FigmaTheme.FONT_TITLE);
        title.setForeground(FigmaTheme.INK);

        JButton exportBtn = FigmaTheme.createButton("📥 Export Registry", "outline");
        exportBtn.addActionListener(e -> ExportUtil.exportTableToCSV(studentsTable, this, "students_registry.csv"));
        top.add(title, BorderLayout.WEST);
        top.add(exportBtn, BorderLayout.EAST);
        p.add(top, BorderLayout.NORTH);

        RoundedPanel tableCard = new RoundedPanel(16, Color.WHITE, FigmaTheme.LINE, 1);
        tableCard.setLayout(new BorderLayout());
        tableCard.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        studentsModel = new DefaultTableModel(new String[]{"#", "Student ID", "Full Name", "College Email", "Department", "Semester"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        studentsTable = new JTable(studentsModel);
        FigmaTheme.styleTable(studentsTable);
        studentsTable.setAutoCreateRowSorter(true);

        JScrollPane scroll = new JScrollPane(studentsTable);
        FigmaTheme.styleScrollPane(scroll);
        tableCard.add(scroll, BorderLayout.CENTER);

        p.add(tableCard, BorderLayout.CENTER);
        return p;
    }

    // =========================================================================
    // Data Loading & Handlers
    // =========================================================================
    public void refreshAllData() {
        try {
            int students = userDAO.countTotalStudents();
            int lost = itemDAO.countByType("LOST");
            int found = itemDAO.countByType("FOUND");
            int pendingClaims = claimDAO.countPendingClaims();
            int returned = itemDAO.countByStatus("RETURNED");
            int totalReports = lost + found;

            long adminReturnRate = totalReports > 0 ? Math.round((returned * 100.0) / totalReports) : 0;

            totalStudentsStat.setValue(String.valueOf(students));
            totalStudentsStat.setTrend("Registered accounts");
            totalReportsStat.setValue(String.valueOf(totalReports));
            totalReportsStat.setTrend(lost + " lost · " + found + " found");
            lostStat.setValue(String.valueOf(lost));
            foundStat.setValue(String.valueOf(found));
            pendingClaimsStat.setValue(String.valueOf(pendingClaims));
            pendingClaimsStat.setTrend(pendingClaims > 0 ? "Needs review" : "All reviewed");
            returnedStat.setValue(String.valueOf(returned));
            returnedStat.setTrend(adminReturnRate + "% return rate");

            if (claimsBadgeLabel != null) {
                claimsBadgeLabel.setText(String.valueOf(pendingClaims));
                claimsBadgeLabel.setVisible(pendingClaims > 0);
            }

            donutChart.setCounts(found, lost);
            adminBarChart.setValues(lost, found);

            loadRecentSubmissions();
            loadManageItems();
            loadManageClaims();
            loadStudents();

        } catch (SQLException e) {
            System.err.println("[FigmaAdminDashboard] Refresh error: " + e.getMessage());
        }
    }

    private void loadRecentSubmissions() {
        try {
            recentItemList = itemDAO.searchItems(null, null, null, null, null, null);
            recentSubmissionsModel.setRowCount(0);
            int rowNumber = 1;
            for (Item item : recentItemList) {
                if (rowNumber > 8) break;
                String caseId = String.format("#LF-%03d", item.getItemId());
                recentSubmissionsModel.addRow(new Object[]{
                        rowNumber++, caseId, item.getItemName(), item.getItemType(),
                        item.getLocation(), item.getItemDate(), item.getStatus()
                });
            }
        } catch (SQLException ignored) {}
    }

    private void loadManageItems() {
        String filter = itemsFilterCombo != null ? (String) itemsFilterCombo.getSelectedItem() : "ALL ITEMS";
        try {
            List<Item> all = itemService.getAllItems();
            manageItemList.clear();
            for (Item i : all) {
                if ("ALL ITEMS".equalsIgnoreCase(filter) || i.getItemType().equalsIgnoreCase(filter) || i.getStatus().equalsIgnoreCase(filter)) {
                    manageItemList.add(i);
                }
            }

            manageItemsModel.setRowCount(0);
            int seq = 1;
            for (Item i : manageItemList) {
                manageItemsModel.addRow(new Object[]{
                        seq++,
                        String.format("#LF-%03d", i.getItemId()),
                        i.getItemName(),
                        i.getItemType(),
                        i.getCategory(),
                        i.getLocation(),
                        i.getItemDate(),
                        i.getStatus(),
                        i.getUserName() != null ? i.getUserName() : "User #" + i.getUserId()
                });
            }
        } catch (SQLException ignored) {}
    }

    private void loadManageClaims() {
        String filter = claimsFilterCombo != null ? (String) claimsFilterCombo.getSelectedItem() : "ALL CLAIMS";
        try {
            List<Claim> all = claimService.getAllClaims();
            manageClaimsList.clear();
            for (Claim c : all) {
                if ("ALL CLAIMS".equalsIgnoreCase(filter) || c.getClaimStatus().equalsIgnoreCase(filter)) {
                    manageClaimsList.add(c);
                }
            }

            manageClaimsModel.setRowCount(0);
            int seq = 1;
            for (Claim c : manageClaimsList) {
                manageClaimsModel.addRow(new Object[]{
                        seq++,
                        String.format("#CLM-%03d", c.getClaimId()),
                        String.format("#LF-%03d", c.getItemId()),
                        c.getItemName(),
                        c.getUserName(),
                        c.getStudentId(),
                        c.getClaimDate(),
                        c.getClaimStatus()
                });
            }
        } catch (SQLException ignored) {}
    }

    private void loadStudents() {
        try {
            studentsList = userDAO.getAllStudents();
            studentsModel.setRowCount(0);
            int seq = 1;
            for (User s : studentsList) {
                studentsModel.addRow(new Object[]{
                        seq++,
                        s.getStudentId() != null ? s.getStudentId() : "N/A",
                        s.getName(),
                        s.getEmail(),
                        s.getDepartment(),
                        s.getSemester()
                });
            }
        } catch (SQLException ignored) {}
    }

    private void viewSelectedManageItem() {
        int r = manageItemsTable.getSelectedRow();
        if (r >= 0) {
            int m = manageItemsTable.convertRowIndexToModel(r);
            if (m >= 0 && m < manageItemList.size()) {
                new ItemDetailsFrame(manageItemList.get(m), this::refreshAllData).setVisible(true);
            }
        }
    }

    private void approveSelectedItem() {
        int r = manageItemsTable.getSelectedRow();
        if (r >= 0) {
            int m = manageItemsTable.convertRowIndexToModel(r);
            if (m >= 0 && m < manageItemList.size()) {
                Item item = manageItemList.get(m);
                try {
                    itemService.approveItemReport(item.getItemId(), currentAdmin.getUserId(), "Approved by " + currentAdmin.getName());
                    JOptionPane.showMessageDialog(this, "Report #" + item.getItemId() + " approved and marked AVAILABLE.", "Success", JOptionPane.INFORMATION_MESSAGE);
                    refreshAllData();
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }

    private void rejectSelectedItem() {
        int r = manageItemsTable.getSelectedRow();
        if (r >= 0) {
            int m = manageItemsTable.convertRowIndexToModel(r);
            if (m >= 0 && m < manageItemList.size()) {
                Item item = manageItemList.get(m);
                try {
                    itemService.rejectItemReport(item.getItemId(), currentAdmin.getUserId(), "Rejected by administrator");
                    JOptionPane.showMessageDialog(this, "Report #" + item.getItemId() + " rejected.", "Success", JOptionPane.INFORMATION_MESSAGE);
                    refreshAllData();
                } catch (SQLException ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }

    private void reviewSelectedClaim() {
        int r = manageClaimsTable.getSelectedRow();
        if (r < 0) return;
        int m = manageClaimsTable.convertRowIndexToModel(r);
        if (m < 0 || m >= manageClaimsList.size()) return;

        Claim claim = manageClaimsList.get(m);

        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setPreferredSize(new Dimension(460, 320));

        JPanel info = new JPanel(new GridLayout(3, 2, 6, 4));
        info.add(new JLabel("Claim ID: " + claim.getClaimId()));
        info.add(new JLabel("Status: " + claim.getClaimStatus()));
        info.add(new JLabel("Item: " + claim.getItemName()));
        info.add(new JLabel("Student: " + claim.getUserName()));
        info.add(new JLabel("Student ID: " + claim.getStudentId()));
        info.add(new JLabel("Contact: " + claim.getUserPhone()));
        p.add(info, BorderLayout.NORTH);

        JTextArea proofArea = new JTextArea(claim.getProofDescription());
        proofArea.setEditable(false);
        proofArea.setLineWrap(true);
        proofArea.setWrapStyleWord(true);
        proofArea.setBackground(new Color(0xF8, 0xFA, 0xFC));
        proofArea.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));

        p.add(new JScrollPane(proofArea), BorderLayout.CENTER);

        PlaceholderTextField remarksField = new PlaceholderTextField("Enter review remarks...");
        p.add(remarksField, BorderLayout.SOUTH);

        Object[] options = {"Approve Claim", "Reject Claim", "Close"};
        int res = JOptionPane.showOptionDialog(this, p, "Review Claim #" + claim.getClaimId(),
                JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE, null, options, options[2]);

        String remarks = remarksField.getText().trim();
        if (remarks.isEmpty()) remarks = "Decided by " + currentAdmin.getName();

        if (res == 0) { // Approve
            try {
                claimService.approveClaim(claim.getClaimId(), claim.getItemId(), currentAdmin.getUserId(), remarks);
                JOptionPane.showMessageDialog(this, "Claim approved via database transaction!\nItem updated to CLAIM_PENDING.", "Approved", JOptionPane.INFORMATION_MESSAGE);
                refreshAllData();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else if (res == 1) { // Reject
            try {
                claimService.rejectClaim(claim.getClaimId(), claim.getItemId(), currentAdmin.getUserId(), remarks);
                JOptionPane.showMessageDialog(this, "Claim rejected.", "Rejected", JOptionPane.INFORMATION_MESSAGE);
                refreshAllData();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void markClaimReturned() {
        int r = manageClaimsTable.getSelectedRow();
        if (r < 0 || r >= manageClaimsList.size()) return;

        Claim claim = manageClaimsList.get(r);
        String remarks = JOptionPane.showInputDialog(this, "Enter handover notes (e.g. Verified student signature & ID):", "Complete Handover");
        if (remarks != null) {
            try {
                claimService.markItemReturned(claim.getItemId(), currentAdmin.getUserId(), remarks);
                JOptionPane.showMessageDialog(this, "Item marked as RETURNED in database transaction!", "Success", JOptionPane.INFORMATION_MESSAGE);
                refreshAllData();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void handleLogout() {
        int res = JOptionPane.showConfirmDialog(this, "Are you sure you want to sign out from Admin Control Center?", "Sign Out", JOptionPane.YES_NO_OPTION);
        if (res == JOptionPane.YES_OPTION) {
            SessionManager.logout();
            new FigmaLoginFrame("ADMIN").setVisible(true);
            dispose();
        }
    }

    private void showAdminNotificationCenter(Component anchor) {
        JDialog dlg = new JDialog(this, "Admin System Alerts", false);
        dlg.setSize(420, 480);
        try {
            Point p = anchor.getLocationOnScreen();
            dlg.setLocation(Math.max(10, p.x - 360), p.y + anchor.getHeight() + 6);
        } catch (Exception ignored) {
            dlg.setLocationRelativeTo(this);
        }
        dlg.setLayout(new BorderLayout());

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        JLabel title = new JLabel("Admin Alert Center");
        title.setFont(FigmaTheme.FONT_SUBTITLE);
        title.setForeground(FigmaTheme.INK);
        header.add(title, BorderLayout.WEST);

        JButton clearBtn = new JButton("Mark all as read");
        clearBtn.setFont(FigmaTheme.FONT_SMALL);
        clearBtn.setForeground(FigmaTheme.BLUE);
        clearBtn.setBorder(null);
        clearBtn.setContentAreaFilled(false);
        clearBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        clearBtn.addActionListener(e -> {
            hasUnreadNotifications = false;
            bellBtn.repaint();
            dlg.dispose();
            JOptionPane.showMessageDialog(this, "Alerts marked as reviewed.", "Notifications", JOptionPane.INFORMATION_MESSAGE);
        });
        header.add(clearBtn, BorderLayout.EAST);
        dlg.add(header, BorderLayout.NORTH);

        JPanel listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBackground(FigmaTheme.BG);
        listPanel.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        try {
            int students = userDAO.countTotalStudents();
            int lost = itemDAO.countByType("LOST");
            int found = itemDAO.countByType("FOUND");
            int pending = claimDAO.countPendingClaims();

            // Alert 1: Claims Awaiting Adjudication
            listPanel.add(createNotificationCard(
                    "⏳ Pending Ownership Claims",
                    pending > 0 ? pending + " student claim(s) require review and proof verification."
                                : "All ownership claims have been reviewed.",
                    pending > 0 ? "Action Required" : "Cleared",
                    pending > 0 ? new Color(0xDC, 0x26, 0x26) : new Color(0x16, 0xA3, 0x4A)
            ));
            listPanel.add(Box.createVerticalStrut(10));

            // Alert 2: Submissions Summary
            listPanel.add(createNotificationCard(
                    "📊 Campus Registry Volume",
                    lost + " lost reports and " + found + " found reports recorded in lost_found_db.",
                    "Active",
                    new Color(0x25, 0x63, 0xEB)
            ));
            listPanel.add(Box.createVerticalStrut(10));

            // Alert 3: Students Registered
            listPanel.add(createNotificationCard(
                    "👥 Registered Student Directory",
                    students + " students active on the campus lost & found platform.",
                    "Directory",
                    new Color(0x8B, 0x5C, 0xF6)
            ));

        } catch (Exception ex) {
            listPanel.add(new JLabel("No alerts available."));
        }

        JScrollPane scroll = new JScrollPane(listPanel);
        FigmaTheme.styleScrollPane(scroll);
        dlg.add(scroll, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        footer.setBackground(Color.WHITE);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, FigmaTheme.LINE));
        JButton closeBtn = FigmaTheme.createButton("Close", "secondary");
        closeBtn.addActionListener(e -> dlg.dispose());
        footer.add(closeBtn);
        dlg.add(footer, BorderLayout.SOUTH);

        dlg.setVisible(true);
    }

    private JPanel createNotificationCard(String title, String message, String badge, Color badgeColor) {
        JPanel card = new RoundedPanel(12, Color.WHITE, FigmaTheme.LINE, 1);
        card.setLayout(new BorderLayout(8, 6));
        card.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel tit = new JLabel(title);
        tit.setFont(FigmaTheme.FONT_BODY_BOLD);
        tit.setForeground(FigmaTheme.INK);

        JLabel b = new JLabel(" " + badge + " ");
        b.setFont(FigmaTheme.FONT_SMALL);
        b.setForeground(badgeColor);
        b.setOpaque(true);
        b.setBackground(new Color(badgeColor.getRed(), badgeColor.getGreen(), badgeColor.getBlue(), 25));
        b.setBorder(BorderFactory.createLineBorder(new Color(badgeColor.getRed(), badgeColor.getGreen(), badgeColor.getBlue(), 60), 1));

        top.add(tit, BorderLayout.WEST);
        top.add(b, BorderLayout.EAST);
        card.add(top, BorderLayout.NORTH);

        JLabel msg = new JLabel("<html><body style='width: 280px;'>" + message + "</body></html>");
        msg.setFont(FigmaTheme.FONT_SMALL);
        msg.setForeground(FigmaTheme.MUTED);
        card.add(msg, BorderLayout.CENTER);

        return card;
    }
}
