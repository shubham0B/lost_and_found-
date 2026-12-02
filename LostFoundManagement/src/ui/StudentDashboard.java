package ui;

import dao.ClaimDAO;
import dao.ItemDAO;
import model.Claim;
import model.Item;
import model.User;
import service.AuthService;
import service.ClaimService;
import service.ItemService;
import ui.components.PlaceholderPasswordField;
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
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Screen 4: Student Dashboard
 * Complete student workspace with modern sidebar navigation, metrics, reports, claims and profile.
 */
public class StudentDashboard extends JFrame {

    private final ItemDAO itemDAO;
    private final ClaimDAO claimDAO;
    private final ItemService itemService;
    private final ClaimService claimService;
    private final AuthService authService;

    private User currentUser;

    // Navigation Cards
    private CardLayout cardLayout;
    private JPanel contentPanel;
    private List<JButton> navButtons = new ArrayList<>();

    // Metrics Cards
    private StatCard lostStat;
    private StatCard foundStat;
    private StatCard pendingClaimsStat;
    private StatCard returnedStat;

    // Tables
    private JTable recentTable;
    private DefaultTableModel recentModel;
    private List<Item> recentItems = new ArrayList<>();

    private JTable myReportsTable;
    private DefaultTableModel myReportsModel;
    private List<Item> myReportsList = new ArrayList<>();

    private JTable myClaimsTable;
    private DefaultTableModel myClaimsModel;
    private List<Claim> myClaimsList = new ArrayList<>();

    // Search Panel inside Student Dashboard
    private PlaceholderTextField searchKeywordField;
    private JComboBox<String> searchTypeCombo;
    private JComboBox<String> searchCatCombo;
    private JTable searchTable;
    private DefaultTableModel searchModel;
    private List<Item> searchItemList = new ArrayList<>();

    // Profile Fields
    private PlaceholderTextField profNameField;
    private PlaceholderTextField profPhoneField;
    private JComboBox<String> profDeptCombo;
    private JComboBox<String> profSemCombo;

    public StudentDashboard() {
        super("Student Dashboard • Campus Lost & Found");
        this.currentUser = SessionManager.getCurrentUser();
        if (this.currentUser == null) {
            JOptionPane.showMessageDialog(null, "No active student session. Redirecting to login.");
            new LoginFrame().setVisible(true);
            dispose();
        }

        this.itemDAO = new ItemDAO();
        this.claimDAO = new ClaimDAO();
        this.itemService = new ItemService();
        this.claimService = new ClaimService();
        this.authService = new AuthService();

        initComponents();
        refreshAllData();
    }

    private void initComponents() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1180, 760);
        setMinimumSize(new Dimension(1000, 650));
        setLocationRelativeTo(null);
        getContentPane().setBackground(UITheme.BG_MAIN);
        setLayout(new BorderLayout());

        // 1. Modern Sidebar Navigation (Navy Blue)
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(240, 760));
        sidebar.setBackground(UITheme.NAVY_DARK);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(24, 16, 24, 16));

        // Brand & User Profile in Sidebar
        JLabel appBrand = new JLabel("Lost & Found");
        appBrand.setFont(UITheme.FONT_HEADER);
        appBrand.setForeground(Color.WHITE);
        appBrand.setAlignmentX(LEFT_ALIGNMENT);
        sidebar.add(appBrand);

        JLabel studentBadge = new JLabel("STUDENT PORTAL");
        studentBadge.setFont(UITheme.FONT_SMALL);
        studentBadge.setForeground(UITheme.ACCENT_BLUE);
        studentBadge.setAlignmentX(LEFT_ALIGNMENT);
        sidebar.add(studentBadge);
        sidebar.add(Box.createVerticalStrut(20));

        // User info box
        JPanel userBox = new JPanel();
        userBox.setLayout(new BoxLayout(userBox, BoxLayout.Y_AXIS));
        userBox.setBackground(UITheme.NAVY_PRIMARY);
        userBox.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        userBox.setAlignmentX(LEFT_ALIGNMENT);
        userBox.setMaximumSize(new Dimension(210, 70));

        JLabel userName = new JLabel(currentUser != null ? currentUser.getName() : "Student");
        userName.setFont(UITheme.FONT_BODY_BOLD);
        userName.setForeground(Color.WHITE);

        JLabel userId = new JLabel(currentUser != null && currentUser.getStudentId() != null ? currentUser.getStudentId() : "CS2024");
        userId.setFont(UITheme.FONT_SMALL);
        userId.setForeground(UITheme.TEXT_LIGHT);

        userBox.add(userName);
        userBox.add(Box.createVerticalStrut(2));
        userBox.add(userId);
        sidebar.add(userBox);
        sidebar.add(Box.createVerticalStrut(24));

        // Nav Buttons
        addNavButton(sidebar, "📊 Dashboard", "DASHBOARD", true);
        addNavButton(sidebar, "🔍 Search Directory", "SEARCH", false);
        addNavButton(sidebar, "📝 My Reports", "MY_REPORTS", false);
        addNavButton(sidebar, "🏷️ My Claims", "MY_CLAIMS", false);
        addNavButton(sidebar, "👤 My Profile", "PROFILE", false);

        sidebar.add(Box.createVerticalGlue());

        // Quick Action Buttons
        JButton reportLostBtn = UITheme.createButton("+ Report Lost", UITheme.WARNING, Color.WHITE, new Color(217, 119, 6));
        reportLostBtn.setAlignmentX(LEFT_ALIGNMENT);
        reportLostBtn.setMaximumSize(new Dimension(208, 38));
        reportLostBtn.addActionListener(e -> new ReportLostFrame(this::refreshAllData).setVisible(true));
        sidebar.add(reportLostBtn);
        sidebar.add(Box.createVerticalStrut(8));

        JButton reportFoundBtn = UITheme.createButton("+ Report Found", UITheme.SUCCESS, Color.WHITE, new Color(5, 150, 105));
        reportFoundBtn.setAlignmentX(LEFT_ALIGNMENT);
        reportFoundBtn.setMaximumSize(new Dimension(208, 38));
        reportFoundBtn.addActionListener(e -> new ReportFoundFrame(this::refreshAllData).setVisible(true));
        sidebar.add(reportFoundBtn);
        sidebar.add(Box.createVerticalStrut(14));

        // Logout Button
        JButton logoutBtn = UITheme.createButton("🚪 Sign Out", UITheme.NAVY_LIGHT, Color.WHITE, UITheme.NAVY_PRIMARY);
        logoutBtn.setAlignmentX(LEFT_ALIGNMENT);
        logoutBtn.setMaximumSize(new Dimension(208, 38));
        logoutBtn.addActionListener(e -> handleLogout());
        sidebar.add(logoutBtn);

        add(sidebar, BorderLayout.WEST);

        // 2. Main Content Cards Panel
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setOpaque(false);

        contentPanel.add(buildDashboardOverviewPanel(), "DASHBOARD");
        contentPanel.add(buildSearchPanel(), "SEARCH");
        contentPanel.add(buildMyReportsPanel(), "MY_REPORTS");
        contentPanel.add(buildMyClaimsPanel(), "MY_CLAIMS");
        contentPanel.add(buildProfilePanel(), "PROFILE");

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
        btn.setMaximumSize(new Dimension(208, 42));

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
    // Card 1: Dashboard Overview Panel
    // =========================================================================
    private JPanel buildDashboardOverviewPanel() {
        JPanel p = new JPanel(new BorderLayout(0, 16));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        // Top Header
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel title = new JLabel("Welcome back, " + (currentUser != null ? currentUser.getName().split(" ")[0] : "Student") + " 👋");
        title.setFont(UITheme.FONT_HEADER);
        title.setForeground(UITheme.NAVY_DARK);
        JLabel sub = new JLabel("Overview of your campus lost & found activity");
        sub.setFont(UITheme.FONT_BODY);
        sub.setForeground(UITheme.TEXT_MUTED);
        top.add(title, BorderLayout.NORTH);
        top.add(sub, BorderLayout.SOUTH);
        p.add(top, BorderLayout.NORTH);

        // Center: Stats Cards + Recent Reports
        JPanel center = new JPanel(new BorderLayout(0, 20));
        center.setOpaque(false);

        // Stats Grid
        JPanel statsGrid = new JPanel(new GridLayout(1, 4, 16, 0));
        statsGrid.setOpaque(false);
        statsGrid.setPreferredSize(new Dimension(0, 105));

        lostStat = new StatCard("My Lost Reports", "0", UITheme.WARNING, "📦");
        foundStat = new StatCard("My Found Reports", "0", UITheme.SUCCESS, "🎁");
        pendingClaimsStat = new StatCard("Active Claims", "0", UITheme.ACCENT_BLUE, "⏳");
        returnedStat = new StatCard("Resolved / Returned", "0", UITheme.PURPLE, "✅");

        statsGrid.add(lostStat);
        statsGrid.add(foundStat);
        statsGrid.add(pendingClaimsStat);
        statsGrid.add(returnedStat);
        center.add(statsGrid, BorderLayout.NORTH);

        // Recent Campus Reports Section
        RoundedPanel tableCard = new RoundedPanel(16, Color.WHITE, UITheme.BORDER, 1);
        tableCard.setLayout(new BorderLayout());
        tableCard.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JPanel tableHeader = new JPanel(new BorderLayout());
        tableHeader.setOpaque(false);
        JLabel recentTitle = new JLabel("Recent Campus Items");
        recentTitle.setFont(UITheme.FONT_SUBHEADER);
        recentTitle.setForeground(UITheme.NAVY_DARK);

        JButton seeAllBtn = UITheme.createSecondaryButton("Browse All →");
        seeAllBtn.addActionListener(e -> switchCard("SEARCH"));
        tableHeader.add(recentTitle, BorderLayout.WEST);
        tableHeader.add(seeAllBtn, BorderLayout.EAST);
        tableCard.add(tableHeader, BorderLayout.NORTH);

        String[] cols = {"ID", "Type", "Item Name", "Category", "Location", "Date", "Status"};
        recentModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        recentTable = new JTable(recentModel);
        UITheme.styleTable(recentTable);
        recentTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    viewSelectedRecentItem();
                }
            }
        });

        JScrollPane scroll = new JScrollPane(recentTable);
        scroll.setBorder(BorderFactory.createEmptyBorder(12, 0, 10, 0));
        tableCard.add(scroll, BorderLayout.CENTER);

        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomBar.setOpaque(false);
        JButton viewItemBtn = UITheme.createPrimaryButton("View Item Details");
        viewItemBtn.addActionListener(e -> viewSelectedRecentItem());
        bottomBar.add(viewItemBtn);
        tableCard.add(bottomBar, BorderLayout.SOUTH);

        center.add(tableCard, BorderLayout.CENTER);
        p.add(center, BorderLayout.CENTER);
        return p;
    }

    // =========================================================================
    // Card 2: Search Directory Panel
    // =========================================================================
    private JPanel buildSearchPanel() {
        JPanel p = new JPanel(new BorderLayout(0, 14));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel title = new JLabel("Campus Directory & Search");
        title.setFont(UITheme.FONT_HEADER);
        title.setForeground(UITheme.NAVY_DARK);

        JButton exportBtn = UITheme.createSecondaryButton("📥 Export CSV");
        exportBtn.addActionListener(e -> ExportUtil.exportTableToCSV(searchTable, this, "campus_items.csv"));
        top.add(title, BorderLayout.WEST);
        top.add(exportBtn, BorderLayout.EAST);
        p.add(top, BorderLayout.NORTH);

        // Filter Bar
        RoundedPanel filterCard = new RoundedPanel(14, Color.WHITE, UITheme.BORDER, 1);
        filterCard.setLayout(new GridLayout(1, 4, 12, 0));
        filterCard.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        filterCard.setPreferredSize(new Dimension(0, 72));

        searchKeywordField = new PlaceholderTextField("Search item name or details...");
        searchKeywordField.addActionListener(e -> loadSearchItems());

        searchTypeCombo = new JComboBox<>(new String[]{"ALL TYPES", "LOST", "FOUND"});
        UITheme.styleComboBox(searchTypeCombo);
        searchTypeCombo.addActionListener(e -> loadSearchItems());

        searchCatCombo = new JComboBox<>(new String[]{
                "ALL CATEGORIES", "Electronics", "ID Cards & Documents", "Books & Stationery",
                "Wallets & Bags", "Keys", "Clothing & Accessories", "Bottles & Containers", "Other"
        });
        UITheme.styleComboBox(searchCatCombo);
        searchCatCombo.addActionListener(e -> loadSearchItems());

        JPanel filterBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 4));
        filterBtns.setOpaque(false);
        JButton searchBtn = UITheme.createPrimaryButton("Search");
        searchBtn.addActionListener(e -> loadSearchItems());
        filterBtns.add(searchBtn);

        filterCard.add(createMiniField("Keyword", searchKeywordField));
        filterCard.add(createMiniField("Type", searchTypeCombo));
        filterCard.add(createMiniField("Category", searchCatCombo));
        filterCard.add(filterBtns);

        // Table Card
        RoundedPanel tableCard = new RoundedPanel(16, Color.WHITE, UITheme.BORDER, 1);
        tableCard.setLayout(new BorderLayout());
        tableCard.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        String[] cols = {"ID", "Type", "Item Name", "Category", "Location", "Date", "Status"};
        searchModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        searchTable = new JTable(searchModel);
        UITheme.styleTable(searchTable);
        searchTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    viewSelectedSearchItem();
                }
            }
        });

        JScrollPane scroll = new JScrollPane(searchTable);
        scroll.setBorder(null);
        tableCard.add(scroll, BorderLayout.CENTER);

        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        actionRow.setOpaque(false);
        JButton detailsBtn = UITheme.createPrimaryButton("View Full Details & Claim");
        detailsBtn.addActionListener(e -> viewSelectedSearchItem());
        actionRow.add(detailsBtn);
        tableCard.add(actionRow, BorderLayout.SOUTH);

        JPanel centerWrapper = new JPanel(new BorderLayout(0, 14));
        centerWrapper.setOpaque(false);
        centerWrapper.add(filterCard, BorderLayout.NORTH);
        centerWrapper.add(tableCard, BorderLayout.CENTER);

        p.add(centerWrapper, BorderLayout.CENTER);
        return p;
    }

    // =========================================================================
    // Card 3: My Reports Panel
    // =========================================================================
    private JPanel buildMyReportsPanel() {
        JPanel p = new JPanel(new BorderLayout(0, 16));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel title = new JLabel("My Submitted Reports");
        title.setFont(UITheme.FONT_HEADER);
        title.setForeground(UITheme.NAVY_DARK);
        JLabel sub = new JLabel("Track the status of items you reported lost or found");
        sub.setFont(UITheme.FONT_BODY);
        sub.setForeground(UITheme.TEXT_MUTED);
        top.add(title, BorderLayout.NORTH);
        top.add(sub, BorderLayout.SOUTH);
        p.add(top, BorderLayout.NORTH);

        RoundedPanel tableCard = new RoundedPanel(16, Color.WHITE, UITheme.BORDER, 1);
        tableCard.setLayout(new BorderLayout());
        tableCard.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        String[] cols = {"ID", "Type", "Item Name", "Category", "Location", "Date", "Status"};
        myReportsModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        myReportsTable = new JTable(myReportsModel);
        UITheme.styleTable(myReportsTable);
        myReportsTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    viewSelectedMyReport();
                }
            }
        });

        JScrollPane scroll = new JScrollPane(myReportsTable);
        scroll.setBorder(null);
        tableCard.add(scroll, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        actions.setOpaque(false);
        JButton refreshBtn = UITheme.createSecondaryButton("Refresh");
        refreshBtn.addActionListener(e -> loadMyReports());
        JButton viewBtn = UITheme.createPrimaryButton("View Details");
        viewBtn.addActionListener(e -> viewSelectedMyReport());

        actions.add(refreshBtn);
        actions.add(viewBtn);
        tableCard.add(actions, BorderLayout.SOUTH);

        p.add(tableCard, BorderLayout.CENTER);
        return p;
    }

    // =========================================================================
    // Card 4: My Claims Panel
    // =========================================================================
    private JPanel buildMyClaimsPanel() {
        JPanel p = new JPanel(new BorderLayout(0, 16));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel title = new JLabel("My Ownership Claims");
        title.setFont(UITheme.FONT_HEADER);
        title.setForeground(UITheme.NAVY_DARK);
        JLabel sub = new JLabel("Review administrator decisions, remarks and verification progress");
        sub.setFont(UITheme.FONT_BODY);
        sub.setForeground(UITheme.TEXT_MUTED);
        top.add(title, BorderLayout.NORTH);
        top.add(sub, BorderLayout.SOUTH);
        p.add(top, BorderLayout.NORTH);

        RoundedPanel tableCard = new RoundedPanel(16, Color.WHITE, UITheme.BORDER, 1);
        tableCard.setLayout(new BorderLayout());
        tableCard.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        String[] cols = {"Claim ID", "Item ID", "Item Name", "Claim Date", "Status", "Admin Remarks"};
        myClaimsModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        myClaimsTable = new JTable(myClaimsModel);
        UITheme.styleTable(myClaimsTable);
        myClaimsTable.getColumnModel().getColumn(5).setPreferredWidth(260);

        JScrollPane scroll = new JScrollPane(myClaimsTable);
        scroll.setBorder(null);
        tableCard.add(scroll, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        actions.setOpaque(false);
        JButton refreshBtn = UITheme.createSecondaryButton("Refresh");
        refreshBtn.addActionListener(e -> loadMyClaims());
        actions.add(refreshBtn);
        tableCard.add(actions, BorderLayout.SOUTH);

        p.add(tableCard, BorderLayout.CENTER);
        return p;
    }

    // =========================================================================
    // Card 5: Profile Panel
    // =========================================================================
    private JPanel buildProfilePanel() {
        JPanel p = new JPanel(new BorderLayout(0, 16));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel title = new JLabel("My Student Profile");
        title.setFont(UITheme.FONT_HEADER);
        title.setForeground(UITheme.NAVY_DARK);
        p.add(top, BorderLayout.NORTH);

        JPanel centerWrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 10));
        centerWrapper.setOpaque(false);

        // Edit Profile Card
        RoundedPanel card = new RoundedPanel(16, Color.WHITE, UITheme.BORDER, 1);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        card.setPreferredSize(new Dimension(560, 480));

        profNameField = new PlaceholderTextField(currentUser != null ? currentUser.getName() : "");
        profPhoneField = new PlaceholderTextField(currentUser != null ? currentUser.getPhone() : "");

        String[] departments = {
                "Computer Science & Engineering", "Information Technology", "Electronics & Communication",
                "Electrical Engineering", "Mechanical Engineering", "Civil Engineering",
                "Biotechnology", "Management & Commerce", "Basic Sciences", "Other Department"
        };
        profDeptCombo = new JComboBox<>(departments);
        UITheme.styleComboBox(profDeptCombo);
        if (currentUser != null && currentUser.getDepartment() != null) {
            profDeptCombo.setSelectedItem(currentUser.getDepartment());
        }

        String[] semesters = {
                "1st Semester", "2nd Semester", "3rd Semester", "4th Semester",
                "5th Semester", "6th Semester", "7th Semester", "8th Semester", "Postgraduate"
        };
        profSemCombo = new JComboBox<>(semesters);
        UITheme.styleComboBox(profSemCombo);
        if (currentUser != null && currentUser.getSemester() != null) {
            profSemCombo.setSelectedItem(currentUser.getSemester());
        }

        card.add(createMiniField("Full Name", profNameField));
        card.add(Box.createVerticalStrut(10));
        card.add(createMiniField("Phone Number", profPhoneField));
        card.add(Box.createVerticalStrut(10));
        card.add(createMiniField("Department", profDeptCombo));
        card.add(Box.createVerticalStrut(10));
        card.add(createMiniField("Semester", profSemCombo));
        card.add(Box.createVerticalStrut(18));

        JButton saveProfileBtn = UITheme.createPrimaryButton("Save Profile Changes");
        saveProfileBtn.addActionListener(e -> handleUpdateProfile());
        card.add(saveProfileBtn);
        card.add(Box.createVerticalStrut(24));

        // Change Password Section
        JLabel pwdHeader = new JLabel("Change Password");
        pwdHeader.setFont(UITheme.FONT_SUBHEADER);
        pwdHeader.setForeground(UITheme.NAVY_DARK);
        card.add(pwdHeader);
        card.add(Box.createVerticalStrut(8));

        JButton changePwdBtn = UITheme.createSecondaryButton("Update Password...");
        changePwdBtn.addActionListener(e -> showChangePasswordDialog());
        card.add(changePwdBtn);

        centerWrapper.add(card);
        p.add(centerWrapper, BorderLayout.CENTER);
        return p;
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

    private void switchCard(String cardName) {
        cardLayout.show(contentPanel, cardName);
        for (JButton b : navButtons) {
            if (b.getText().toUpperCase().contains(cardName)) {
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
        if (currentUser == null) return;
        try {
            // Stats
            int lostCount = itemDAO.countUserReportsByType(currentUser.getUserId(), "LOST");
            int foundCount = itemDAO.countUserReportsByType(currentUser.getUserId(), "FOUND");
            int pendingClaimsCount = claimDAO.countUserPendingClaims(currentUser.getUserId());
            int returnedCount = itemDAO.countUserReturnedItems(currentUser.getUserId());

            lostStat.setValue(String.valueOf(lostCount));
            foundStat.setValue(String.valueOf(foundCount));
            pendingClaimsStat.setValue(String.valueOf(pendingClaimsCount));
            returnedStat.setValue(String.valueOf(returnedCount));

            // Load Tables
            loadRecentItems();
            loadSearchItems();
            loadMyReports();
            loadMyClaims();

        } catch (SQLException e) {
            System.err.println("[StudentDashboard] Error refreshing data: " + e.getMessage());
        }
    }

    private void loadRecentItems() {
        try {
            recentItems = itemDAO.searchItems(null, null, null, null, null, "AVAILABLE");
            recentModel.setRowCount(0);
            int count = 0;
            for (Item item : recentItems) {
                if (count++ >= 8) break; // Top 8 recent
                recentModel.addRow(new Object[]{
                        item.getItemId(), item.getItemType(), item.getItemName(),
                        item.getCategory(), item.getLocation(), item.getItemDate(), item.getStatus()
                });
            }
        } catch (SQLException e) {
            System.err.println("Failed to load recent items: " + e.getMessage());
        }
    }

    private void loadSearchItems() {
        String kw = searchKeywordField != null ? searchKeywordField.getText() : null;
        String type = searchTypeCombo != null ? (String) searchTypeCombo.getSelectedItem() : null;
        String cat = searchCatCombo != null ? (String) searchCatCombo.getSelectedItem() : null;

        if ("ALL TYPES".equals(type)) type = null;
        if ("ALL CATEGORIES".equals(cat)) cat = null;

        try {
            searchItemList = itemService.searchItems(kw, cat, null, type, null, null);
            searchModel.setRowCount(0);
            for (Item item : searchItemList) {
                searchModel.addRow(new Object[]{
                        item.getItemId(), item.getItemType(), item.getItemName(),
                        item.getCategory(), item.getLocation(), item.getItemDate(), item.getStatus()
                });
            }
        } catch (SQLException e) {
            System.err.println("Search load failed: " + e.getMessage());
        }
    }

    private void loadMyReports() {
        try {
            myReportsList = itemDAO.findByUserId(currentUser.getUserId());
            myReportsModel.setRowCount(0);
            for (Item item : myReportsList) {
                myReportsModel.addRow(new Object[]{
                        item.getItemId(), item.getItemType(), item.getItemName(),
                        item.getCategory(), item.getLocation(), item.getItemDate(), item.getStatus()
                });
            }
        } catch (SQLException e) {
            System.err.println("My reports load failed: " + e.getMessage());
        }
    }

    private void loadMyClaims() {
        try {
            myClaimsList = claimDAO.findByUserId(currentUser.getUserId());
            myClaimsModel.setRowCount(0);
            for (Claim claim : myClaimsList) {
                myClaimsModel.addRow(new Object[]{
                        claim.getClaimId(),
                        claim.getItemId(),
                        claim.getItemName() != null ? claim.getItemName() : "Item #" + claim.getItemId(),
                        claim.getClaimDate(),
                        claim.getClaimStatus(),
                        claim.getAdminRemarks() != null ? claim.getAdminRemarks() : "Under review"
                });
            }
        } catch (SQLException e) {
            System.err.println("My claims load failed: " + e.getMessage());
        }
    }

    private void viewSelectedRecentItem() {
        int r = recentTable.getSelectedRow();
        if (r >= 0 && r < recentItems.size()) {
            new ItemDetailsFrame(recentItems.get(r), this::refreshAllData).setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "Please select an item from the table.", "Notice", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void viewSelectedSearchItem() {
        int r = searchTable.getSelectedRow();
        if (r >= 0 && r < searchItemList.size()) {
            new ItemDetailsFrame(searchItemList.get(r), this::refreshAllData).setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "Please select an item from the search table.", "Notice", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void viewSelectedMyReport() {
        int r = myReportsTable.getSelectedRow();
        if (r >= 0 && r < myReportsList.size()) {
            new ItemDetailsFrame(myReportsList.get(r), this::refreshAllData).setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "Please select a report.", "Notice", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void handleUpdateProfile() {
        String name = profNameField.getText();
        String phone = profPhoneField.getText();
        String dept = (String) profDeptCombo.getSelectedItem();
        String sem = (String) profSemCombo.getSelectedItem();

        currentUser.setName(name);
        currentUser.setPhone(phone);
        currentUser.setDepartment(dept);
        currentUser.setSemester(sem);

        try {
            boolean ok = authService.updateProfile(currentUser);
            if (ok) {
                JOptionPane.showMessageDialog(this, "Profile updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Failed to update profile.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Notice", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void showChangePasswordDialog() {
        PlaceholderPasswordField oldPass = new PlaceholderPasswordField("Current password");
        PlaceholderPasswordField newPass = new PlaceholderPasswordField("New password (min 6 chars)");
        PlaceholderPasswordField confPass = new PlaceholderPasswordField("Confirm new password");

        JPanel p = new JPanel(new GridLayout(3, 2, 8, 8));
        p.add(new JLabel("Current Password:"));
        p.add(oldPass);
        p.add(new JLabel("New Password:"));
        p.add(newPass);
        p.add(new JLabel("Confirm Password:"));
        p.add(confPass);

        int res = JOptionPane.showConfirmDialog(this, p, "Change Password", JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            try {
                boolean ok = authService.changePassword(
                        currentUser.getUserId(),
                        new String(oldPass.getPassword()),
                        new String(newPass.getPassword()),
                        new String(confPass.getPassword())
                );
                if (ok) {
                    JOptionPane.showMessageDialog(this, "Password changed successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void handleLogout() {
        int res = JOptionPane.showConfirmDialog(this, "Are you sure you want to log out?", "Confirm Sign Out", JOptionPane.YES_NO_OPTION);
        if (res == JOptionPane.YES_OPTION) {
            SessionManager.logout();
            new LoginFrame().setVisible(true);
            dispose();
        }
    }
}
