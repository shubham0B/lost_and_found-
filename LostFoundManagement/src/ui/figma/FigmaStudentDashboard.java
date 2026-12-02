package ui.figma;

import dao.ClaimDAO;
import dao.ItemDAO;
import model.Claim;
import model.Item;
import model.User;
import service.AuthService;
import service.ClaimService;
import service.ItemService;
import ui.ItemDetailsFrame;
import ui.MatchingSuggestionsDialog;
import ui.components.PlaceholderTextField;
import ui.components.RoundedPanel;
import util.ExportUtil;
import util.ImageUtil;
import util.MatchEngine;
import util.SessionManager;
import util.Validation;

import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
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
import java.io.File;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Screen: Complete Figma Student Workspace (App Shell + Topbar + Sidebar + All Views)
 * Directly translates Figma's React App Shell and Student Views into pure Java Swing.
 */
public class FigmaStudentDashboard extends JFrame {

    private final ItemDAO itemDAO;
    private final ClaimDAO claimDAO;
    private final ItemService itemService;
    private final ClaimService claimService;
    private final AuthService authService;

    private User currentUser;

    // Shell Components
    private CardLayout cardLayout;
    private JPanel mainContent;
    private JLabel topbarTitle;
    private JLabel topbarSubtitle;
    private List<JButton> sidebarNavBtns = new ArrayList<>();
    private JButton bellBtn;
    private boolean hasUnreadNotifications = true;

    // Dashboard Metric Cards & Chart
    private FigmaComponents.StatCard lostStat;
    private FigmaComponents.StatCard foundStat;
    private FigmaComponents.StatCard pendingStat;
    private FigmaComponents.StatCard returnedStat;
    private FigmaComponents.BarChart barChart;

    // Tables
    private JTable recentActivityTable;
    private DefaultTableModel recentModel;
    private List<Item> recentItemList = new ArrayList<>();

    private JTable searchTable;
    private DefaultTableModel searchModel;
    private List<Item> searchItemList = new ArrayList<>();
    private PlaceholderTextField searchInput;
    private String searchTypeTab = "All";
    private JComboBox<String> searchCatSelect;

    private JTable myReportsTable;
    private DefaultTableModel myReportsModel;
    private List<Item> myReportsList = new ArrayList<>();

    private JTable myClaimsTable;
    private DefaultTableModel myClaimsModel;
    private List<Claim> myClaimsList = new ArrayList<>();

    // Report Form state
    private JLabel reportEyebrow;
    private JLabel reportTitle;
    private JLabel reportDesc;
    private JLabel reportDateLabel;
    private JLabel reportLocLabel;
    private JLabel reportDescLabel;
    private JButton reportSubmitBtn;

    private PlaceholderTextField reportNameField;
    private JComboBox<String> reportCatCombo;
    private PlaceholderTextField reportDateField;
    private PlaceholderTextField reportLocField;
    private JTextArea reportDescArea;
    private JLabel reportImgPreview;
    private File reportSelectedImage = null;
    private String currentReportType = "Lost";

    // Claim Form state
    private Item targetClaimItem = null;
    private JTextArea claimProofArea;
    private JTextArea claimExtraArea;
    private JLabel claimItemTitle;
    private JLabel claimItemLocation;
    private JLabel claimItemImg;

    // Profile state
    private PlaceholderTextField profNameField;
    private PlaceholderTextField profPhoneField;
    private JComboBox<String> profDeptCombo;
    private JComboBox<String> profSemCombo;

    public FigmaStudentDashboard() {
        super("FindIt • Student Workspace");
        this.currentUser = SessionManager.getCurrentUser();
        if (this.currentUser == null) {
            this.currentUser = new User(1, "Ananya Sharma", "CS2024038", "ananya@college.edu", "", "9876543210", "Computer Science", "Semester 6", "STUDENT", null);
            SessionManager.login(currentUser);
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
        setSize(1220, 800);
        setMinimumSize(new Dimension(1080, 700));
        setLocationRelativeTo(null);
        getContentPane().setBackground(FigmaTheme.BG);
        setLayout(new BorderLayout());

        // =====================================================================
        // 1. Sidebar (Figma `.sidebar` 230px, White background, line border)
        // =====================================================================
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(230, 800));
        sidebar.setBackground(Color.WHITE);
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, FigmaTheme.LINE));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(16, 12, 16, 12));

        // Logo
        sidebar.add(FigmaTheme.createLogo(false));
        sidebar.add(Box.createVerticalStrut(14));

        // Workspace Label
        JLabel wsLabel = new JLabel("STUDENT WORKSPACE");
        wsLabel.setFont(FigmaTheme.FONT_EYEBROW);
        wsLabel.setForeground(new Color(0xA2, 0xAD, 0xBC));
        wsLabel.setBorder(BorderFactory.createEmptyBorder(0, 8, 8, 8));
        sidebar.add(wsLabel);
        sidebar.add(Box.createVerticalStrut(4));

        // Nav Buttons
        addSidebarBtn(sidebar, "Dashboard", "dashboard", true);
        addSidebarBtn(sidebar, "Report Lost Item", "lost", false);
        addSidebarBtn(sidebar, "Report Found Item", "found", false);
        addSidebarBtn(sidebar, "Search Items", "search", false);
        addSidebarBtn(sidebar, "My Reports", "reports", false);
        addSidebarBtn(sidebar, "My Claims", "claims", false);

        sidebar.add(Box.createVerticalGlue());

        // Sidebar Bottom Section
        JPanel sideBottom = new JPanel();
        sideBottom.setLayout(new BoxLayout(sideBottom, BoxLayout.Y_AXIS));
        sideBottom.setOpaque(false);
        sideBottom.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(0xEE, 0xF1, 0xF5)));

        JButton profBtn = createSidebarActionBtn("Profile & Settings", e -> navigateTo("profile"));
        JButton logoutBtn = createSidebarActionBtn("Log out", e -> handleLogout());
        sideBottom.add(Box.createVerticalStrut(10));
        sideBottom.add(profBtn);
        sideBottom.add(logoutBtn);
        sideBottom.add(Box.createVerticalStrut(10));

        // Help Card
        RoundedPanel helpCard = new RoundedPanel(9, new Color(0xF7, 0xFA, 0xFF), new Color(0xE4, 0xED, 0xFB), 1);
        helpCard.setLayout(new BorderLayout(8, 0));
        helpCard.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        helpCard.setMaximumSize(new Dimension(206, 52));

        JLabel helpIcon = new JLabel("🛡️");
        helpIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        JPanel helpText = new JPanel();
        helpText.setLayout(new BoxLayout(helpText, BoxLayout.Y_AXIS));
        helpText.setOpaque(false);
        JLabel ht1 = new JLabel("Need help?");
        ht1.setFont(FigmaTheme.FONT_BODY_BOLD);
        ht1.setForeground(FigmaTheme.BLUE);
        JLabel ht2 = new JLabel("Visit the support desk");
        ht2.setFont(new Font("Inter", Font.PLAIN, 9));
        ht2.setForeground(new Color(0x83, 0x90, 0xA3));
        helpText.add(ht1);
        helpText.add(ht2);

        helpCard.add(helpIcon, BorderLayout.WEST);
        helpCard.add(helpText, BorderLayout.CENTER);
        sideBottom.add(helpCard);

        sidebar.add(sideBottom);
        add(sidebar, BorderLayout.WEST);

        // =====================================================================
        // 2. Right Main Column (Topbar + Dynamic Card Content)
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

        topbarSubtitle = new JLabel("FindIt · College Community");
        topbarSubtitle.setFont(FigmaTheme.FONT_SMALL);
        topbarSubtitle.setForeground(FigmaTheme.MUTED);

        topTitles.add(Box.createVerticalStrut(14));
        topTitles.add(topbarTitle);
        topTitles.add(topbarSubtitle);
        topbar.add(topTitles, BorderLayout.WEST);

        // Topbar Right Profile & Actions
        JPanel topActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 16));
        topActions.setOpaque(false);

        // Bell Icon button with red dot
        bellBtn = new JButton("🔔") {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (hasUnreadNotifications) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(FigmaTheme.RED);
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
        bellBtn.setToolTipText("Notifications & Alerts");
        bellBtn.addActionListener(e -> showNotificationCenter(bellBtn));
        topActions.add(bellBtn);

        // Avatar Initials ("AS")
        String initials = "ST";
        if (currentUser.getName() != null && !currentUser.getName().isEmpty()) {
            String[] parts = currentUser.getName().split(" ");
            initials = parts.length > 1 ? ("" + parts[0].charAt(0) + parts[1].charAt(0)).toUpperCase() : ("" + parts[0].charAt(0)).toUpperCase();
        }
        JLabel avatar = new JLabel(initials, JLabel.CENTER) {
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

        // User Meta
        JPanel userMeta = new JPanel();
        userMeta.setLayout(new BoxLayout(userMeta, BoxLayout.Y_AXIS));
        userMeta.setOpaque(false);

        JLabel nameLbl = new JLabel(currentUser.getName());
        nameLbl.setFont(FigmaTheme.FONT_BODY_BOLD);
        nameLbl.setForeground(FigmaTheme.INK);

        JLabel deptLbl = new JLabel((currentUser.getDepartment() != null ? currentUser.getDepartment() : "Student") + " · " + (currentUser.getSemester() != null ? currentUser.getSemester() : "Sem 6"));
        deptLbl.setFont(new Font("Inter", Font.PLAIN, 10));
        deptLbl.setForeground(FigmaTheme.MUTED);

        userMeta.add(nameLbl);
        userMeta.add(deptLbl);
        topActions.add(userMeta);

        topbar.add(topActions, BorderLayout.EAST);
        mainColumn.add(topbar, BorderLayout.NORTH);

        // =====================================================================
        // 3. Central CardLayout Area
        // =====================================================================
        cardLayout = new CardLayout();
        mainContent = new JPanel(cardLayout);
        mainContent.setOpaque(false);

        mainContent.add(buildDashboardView(), "dashboard");
        mainContent.add(buildReportFormView(), "report-form");
        mainContent.add(buildSearchView(), "search");
        mainContent.add(buildClaimFormView(), "claim-form");
        mainContent.add(buildMyReportsView(), "reports");
        mainContent.add(buildMyClaimsView(), "claims");
        mainContent.add(buildProfileView(), "profile");

        mainColumn.add(mainContent, BorderLayout.CENTER);
        add(mainColumn, BorderLayout.CENTER);
    }

    private void addSidebarBtn(JPanel sidebar, String label, String pageKey, boolean active) {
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
        btn.setMaximumSize(new Dimension(206, 40));

        btn.addActionListener(e -> navigateTo(pageKey));
        sidebarNavBtns.add(btn);
        sidebar.add(btn);
        sidebar.add(Box.createVerticalStrut(4));
    }

    private JButton createSidebarActionBtn(String label, java.awt.event.ActionListener al) {
        JButton btn = new JButton(label);
        btn.setFont(FigmaTheme.FONT_BODY);
        btn.setForeground(FigmaTheme.MUTED);
        btn.setBackground(Color.WHITE);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setHorizontalAlignment(JButton.LEFT);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        btn.setMaximumSize(new Dimension(206, 36));
        btn.addActionListener(al);
        return btn;
    }

    public void navigateTo(String pageKey) {
        for (JButton b : sidebarNavBtns) {
            b.setBackground(Color.WHITE);
            b.setForeground(FigmaTheme.MUTED);
        }

        switch (pageKey) {
            case "dashboard":
                topbarTitle.setText("Dashboard");
                cardLayout.show(mainContent, "dashboard");
                setBtnActive("Dashboard");
                break;
            case "lost":
                currentReportType = "Lost";
                topbarTitle.setText("Report Lost Item");
                updateReportFormUI("Lost");
                cardLayout.show(mainContent, "report-form");
                setBtnActive("Report Lost Item");
                break;
            case "found":
                currentReportType = "Found";
                topbarTitle.setText("Report Found Item");
                updateReportFormUI("Found");
                cardLayout.show(mainContent, "report-form");
                setBtnActive("Report Found Item");
                break;
            case "search":
                topbarTitle.setText("Search Items");
                cardLayout.show(mainContent, "search");
                setBtnActive("Search Items");
                break;
            case "reports":
                topbarTitle.setText("My Reports");
                cardLayout.show(mainContent, "reports");
                setBtnActive("My Reports");
                break;
            case "claims":
                topbarTitle.setText("My Claims");
                cardLayout.show(mainContent, "claims");
                setBtnActive("My Claims");
                break;
            case "profile":
                topbarTitle.setText("Profile & Settings");
                cardLayout.show(mainContent, "profile");
                break;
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
    // View 1: Student Dashboard View
    // =========================================================================
    private JPanel buildDashboardView() {
        JPanel p = new JPanel(new BorderLayout(0, 16));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(22, 28, 28, 28));

        JPanel scrollWrapper = new JPanel();
        scrollWrapper.setLayout(new BoxLayout(scrollWrapper, BoxLayout.Y_AXIS));
        scrollWrapper.setOpaque(false);

        // 1. Navy Welcome Banner
        FigmaComponents.HeroBanner banner = new FigmaComponents.HeroBanner(
                LocalDate.now().getDayOfWeek() + ", " + LocalDate.now(),
                "Welcome back, " + currentUser.getName().split(" ")[0] + "!",
                "Manage your lost and found reports in one place.",
                "+ Create new report",
                () -> navigateTo("lost")
        );
        banner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        scrollWrapper.add(banner);
        scrollWrapper.add(Box.createVerticalStrut(18));

        // 2. Four Stat Cards Grid
        JPanel statsRow = new JPanel(new GridLayout(1, 4, 14, 0));
        statsRow.setOpaque(false);
        statsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));

        lostStat = new FigmaComponents.StatCard("My Lost Reports", "0", "🔍", FigmaTheme.BLUE_LIGHT, FigmaTheme.BLUE, "0 campus-wide");
        foundStat = new FigmaComponents.StatCard("Campus Found Items", "0", "📦", FigmaTheme.VIOLET_BG, FigmaTheme.VIOLET, "0 reported by you");
        pendingStat = new FigmaComponents.StatCard("My Pending Claims", "0", "⏳", FigmaTheme.AMBER_BG, FigmaTheme.AMBER, "All caught up");
        returnedStat = new FigmaComponents.StatCard("Successfully Returned", "0", "✓", FigmaTheme.GREEN_BG, FigmaTheme.GREEN, "0% return rate");

        statsRow.add(lostStat);
        statsRow.add(foundStat);
        statsRow.add(pendingStat);
        statsRow.add(returnedStat);
        scrollWrapper.add(statsRow);
        scrollWrapper.add(Box.createVerticalStrut(22));

        // 3. Quick Action Cards
        JLabel qHeader = new JLabel("What would you like to do?");
        qHeader.setFont(FigmaTheme.FONT_SUBTITLE);
        qHeader.setForeground(FigmaTheme.INK);
        scrollWrapper.add(qHeader);
        scrollWrapper.add(Box.createVerticalStrut(10));

        JPanel quickGrid = new JPanel(new GridLayout(1, 3, 14, 0));
        quickGrid.setOpaque(false);
        quickGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 84));

        quickGrid.add(new FigmaComponents.QuickCard("Report a lost item", "Tell the community what you're looking for.", "🔍", FigmaTheme.BLUE_LIGHT, FigmaTheme.BLUE, () -> navigateTo("lost")));
        quickGrid.add(new FigmaComponents.QuickCard("Report a found item", "Help return something you've discovered.", "📦", FigmaTheme.GREEN_BG, FigmaTheme.GREEN, () -> navigateTo("found")));
        quickGrid.add(new FigmaComponents.QuickCard("Search all items", "Browse reports from across campus.", "📑", FigmaTheme.VIOLET_BG, FigmaTheme.VIOLET, () -> navigateTo("search")));
        scrollWrapper.add(quickGrid);
        scrollWrapper.add(Box.createVerticalStrut(22));

        // 4. Split Dashboard Grid: Recent Activity Table + Bar Chart
        JPanel lowerSplit = new JPanel(new BorderLayout(16, 0));
        lowerSplit.setOpaque(false);
        lowerSplit.setMaximumSize(new Dimension(Integer.MAX_VALUE, 300));

        // Recent Activity Table Panel
        RoundedPanel activityCard = new RoundedPanel(14, Color.WHITE, FigmaTheme.LINE, 1);
        activityCard.setLayout(new BorderLayout());
        activityCard.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JPanel actHead = new JPanel(new BorderLayout());
        actHead.setOpaque(false);
        JLabel at1 = new JLabel("Recent activity");
        at1.setFont(FigmaTheme.FONT_SECTION);
        at1.setForeground(FigmaTheme.INK);

        JButton seeAll = new JButton("View all ›");
        seeAll.setFont(FigmaTheme.FONT_BODY_BOLD);
        seeAll.setForeground(FigmaTheme.BLUE);
        seeAll.setBorder(null);
        seeAll.setContentAreaFilled(false);
        seeAll.setCursor(new Cursor(Cursor.HAND_CURSOR));
        seeAll.addActionListener(e -> navigateTo("reports"));

        actHead.add(at1, BorderLayout.WEST);
        actHead.add(seeAll, BorderLayout.EAST);
        activityCard.add(actHead, BorderLayout.NORTH);

        recentModel = new DefaultTableModel(new String[]{"#", "Case ID", "Item Name", "Type", "Location", "Date", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        recentActivityTable = new JTable(recentModel);
        FigmaTheme.styleTable(recentActivityTable);
        recentActivityTable.setAutoCreateRowSorter(true);
        recentActivityTable.getColumnModel().getColumn(0).setMaxWidth(50);
        recentActivityTable.getColumnModel().getColumn(0).setPreferredWidth(45);
        recentActivityTable.getColumnModel().getColumn(1).setPreferredWidth(85);
        recentActivityTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    viewSelectedRecentItem();
                }
            }
        });

        JScrollPane actScroll = new JScrollPane(recentActivityTable);
        actScroll.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        FigmaTheme.styleScrollPane(actScroll);
        activityCard.add(actScroll, BorderLayout.CENTER);
        lowerSplit.add(activityCard, BorderLayout.CENTER);

        // Bar Chart on Right
        barChart = new FigmaComponents.BarChart();
        lowerSplit.add(barChart, BorderLayout.EAST);
        scrollWrapper.add(lowerSplit);

        JScrollPane outerScroll = new JScrollPane(scrollWrapper);
        FigmaTheme.enableSmartMouseWheel(outerScroll, actScroll, recentActivityTable, activityCard, barChart);
        p.add(outerScroll, BorderLayout.CENTER);
        return p;
    }

    // =========================================================================
    // View 2: Report Form View (Lost & Found)
    // =========================================================================
    private JPanel buildReportFormView() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(20, 36, 30, 36));

        JPanel formCard = new RoundedPanel(16, Color.WHITE, FigmaTheme.LINE, 1);
        formCard.setLayout(new BoxLayout(formCard, BoxLayout.Y_AXIS));
        formCard.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        formCard.setPreferredSize(new Dimension(840, 680));
        formCard.setMaximumSize(new Dimension(880, 720));
        formCard.setAlignmentX(Component.CENTER_ALIGNMENT);

        reportEyebrow = new JLabel("REPORT LOST ITEM");
        reportEyebrow.setFont(FigmaTheme.FONT_EYEBROW);
        reportEyebrow.setForeground(new Color(0xDC, 0x26, 0x26));
        reportEyebrow.setAlignmentX(Component.LEFT_ALIGNMENT);
        formCard.add(reportEyebrow);
        formCard.add(Box.createVerticalStrut(4));

        reportTitle = new JLabel("Report a Lost Item");
        reportTitle.setFont(FigmaTheme.FONT_TITLE);
        reportTitle.setForeground(FigmaTheme.INK);
        reportTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        formCard.add(reportTitle);
        formCard.add(Box.createVerticalStrut(6));

        reportDesc = new JLabel("Provide details of your missing possession so our campus community and security can help locate it.");
        reportDesc.setFont(FigmaTheme.FONT_BODY);
        reportDesc.setForeground(FigmaTheme.MUTED);
        reportDesc.setAlignmentX(Component.LEFT_ALIGNMENT);
        formCard.add(reportDesc);
        formCard.add(Box.createVerticalStrut(20));

        // Form Fields
        reportNameField = new PlaceholderTextField("e.g. Dell XPS 15 Silver Laptop");
        FigmaTheme.styleField(reportNameField);
        JPanel nameGroup = createFieldGroup("Item Name *", reportNameField);
        nameGroup.setAlignmentX(Component.LEFT_ALIGNMENT);
        formCard.add(nameGroup);
        formCard.add(Box.createVerticalStrut(12));

        reportCatCombo = new JComboBox<>(new String[]{
                "Electronics", "ID Cards & Documents", "Books & Stationery", "Wallets & Bags",
                "Keys", "Clothing & Accessories", "Bottles & Containers", "Other"
        });
        FigmaTheme.styleSelect(reportCatCombo);

        reportDateField = new PlaceholderTextField("YYYY-MM-DD (e.g. " + LocalDate.now() + ")");
        reportDateField.setText(LocalDate.now().toString());
        FigmaTheme.styleField(reportDateField);

        JPanel row2 = new JPanel(new GridLayout(1, 2, 16, 0));
        row2.setOpaque(false);
        row2.setAlignmentX(Component.LEFT_ALIGNMENT);
        row2.setMaximumSize(new Dimension(Integer.MAX_VALUE, 65));

        JPanel catGroup = createFieldGroup("Category *", reportCatCombo);
        reportDateLabel = new JLabel("Date Lost (YYYY-MM-DD) *");
        JPanel dateGroup = createFieldGroup(reportDateLabel, reportDateField);
        row2.add(catGroup);
        row2.add(dateGroup);
        formCard.add(row2);
        formCard.add(Box.createVerticalStrut(12));

        reportLocField = new PlaceholderTextField("e.g. Central Library 2nd Floor");
        FigmaTheme.styleField(reportLocField);
        reportLocLabel = new JLabel("Where was it lost? *");
        JPanel locGroup = createFieldGroup(reportLocLabel, reportLocField);
        locGroup.setAlignmentX(Component.LEFT_ALIGNMENT);
        formCard.add(locGroup);
        formCard.add(Box.createVerticalStrut(12));

        reportDescArea = new JTextArea(4, 20);
        reportDescArea.setFont(FigmaTheme.FONT_BODY);
        reportDescArea.setLineWrap(true);
        reportDescArea.setWrapStyleWord(true);
        reportDescArea.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        JScrollPane descScroll = new JScrollPane(reportDescArea);
        descScroll.setBorder(BorderFactory.createLineBorder(FigmaTheme.INPUT_BORDER, 1));

        reportDescLabel = new JLabel("Item Description & Distinguishing Features *");
        JPanel descGroup = createFieldGroup(reportDescLabel, descScroll);
        descGroup.setAlignmentX(Component.LEFT_ALIGNMENT);
        formCard.add(descGroup);
        formCard.add(Box.createVerticalStrut(14));

        // Photo Uploader Box
        JPanel photoRow = new JPanel(new BorderLayout(14, 0));
        photoRow.setOpaque(false);
        photoRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        reportImgPreview = new JLabel();
        reportImgPreview.setPreferredSize(new Dimension(72, 72));
        reportImgPreview.setBorder(BorderFactory.createLineBorder(FigmaTheme.LINE, 1));
        reportImgPreview.setIcon(ImageUtil.createPlaceholder(72, 72, "No Image"));

        JPanel btnBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 8));
        btnBox.setOpaque(false);
        JButton pickImgBtn = FigmaTheme.createButton("Choose Image...", "secondary");
        pickImgBtn.addActionListener(e -> chooseReportImage());
        btnBox.add(pickImgBtn);

        photoRow.add(reportImgPreview, BorderLayout.WEST);
        photoRow.add(btnBox, BorderLayout.CENTER);

        JPanel photoGroup = createFieldGroup("Item Photograph (Optional)", photoRow);
        photoGroup.setAlignmentX(Component.LEFT_ALIGNMENT);
        formCard.add(photoGroup);
        formCard.add(Box.createVerticalStrut(22));

        // Footer Actions
        JPanel actRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actRow.setOpaque(false);
        actRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        actRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));

        JButton cancelBtn = FigmaTheme.createButton("Cancel", "secondary");
        cancelBtn.addActionListener(e -> navigateTo("dashboard"));

        reportSubmitBtn = FigmaTheme.createButton("Submit Lost Report  ›", "primary");
        reportSubmitBtn.addActionListener(e -> handleSubmitReport());

        actRow.add(cancelBtn);
        actRow.add(reportSubmitBtn);
        formCard.add(actRow);

        JPanel centerWrap = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 10));
        centerWrap.setOpaque(false);
        centerWrap.add(formCard);

        JScrollPane scroll = new JScrollPane(centerWrap);
        FigmaTheme.styleScrollPane(scroll);
        p.add(scroll, BorderLayout.CENTER);
        return p;
    }

    private void updateReportFormUI(String type) {
        this.currentReportType = type;
        boolean isLost = "Lost".equalsIgnoreCase(type);

        if (isLost) {
            reportEyebrow.setText("REPORT LOST ITEM");
            reportEyebrow.setForeground(new Color(0xDC, 0x26, 0x26)); // Red / Rose
            reportTitle.setText("Report a Lost Item");
            reportDesc.setText("Provide details of your missing possession so our campus community and security can help locate it.");
            reportDateLabel.setText("Date Lost (YYYY-MM-DD) *");
            reportLocLabel.setText("Where was it lost? *");
            reportLocField.setPlaceholder("e.g. Central Library 2nd Floor, Cafeteria, Science Block Lab 3");
            reportDescLabel.setText("Item Description & Distinguishing Features *");
            reportSubmitBtn.setText("Submit Lost Report  ›");
        } else {
            reportEyebrow.setText("REPORT FOUND ITEM");
            reportEyebrow.setForeground(new Color(0x16, 0xA3, 0x4A)); // Emerald Green
            reportTitle.setText("Report a Found Item");
            reportDesc.setText("Thank you for helping! Register the item you discovered so the rightful owner can safely claim it.");
            reportDateLabel.setText("Date Found (YYYY-MM-DD) *");
            reportLocLabel.setText("Where did you find it? *");
            reportLocField.setPlaceholder("e.g. Near Canteen Table 4, Ground Floor Hallway, Sports Complex");
            reportDescLabel.setText("Description of the Found Item *");
            reportSubmitBtn.setText("Submit Found Report  ›");
        }

        reportNameField.setText("");
        reportLocField.setText("");
        reportDescArea.setText("");
        reportDateField.setText(LocalDate.now().toString());
        if (reportCatCombo.getItemCount() > 0) reportCatCombo.setSelectedIndex(0);
        reportSelectedImage = null;
        reportImgPreview.setIcon(ImageUtil.createPlaceholder(72, 72, "No Image"));

        reportEyebrow.revalidate();
        reportEyebrow.repaint();
        reportTitle.revalidate();
        reportTitle.repaint();
        reportDesc.revalidate();
        reportDesc.repaint();
        reportDateLabel.revalidate();
        reportDateLabel.repaint();
        reportLocLabel.revalidate();
        reportLocLabel.repaint();
        reportDescLabel.revalidate();
        reportDescLabel.repaint();
        reportSubmitBtn.revalidate();
        reportSubmitBtn.repaint();
    }

    // =========================================================================
    // View 3: Search Directory View
    // =========================================================================
    private JPanel buildSearchView() {
        JPanel p = new JPanel(new BorderLayout(0, 16));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(22, 28, 28, 28));

        // Hero Search Header
        RoundedPanel searchHero = new RoundedPanel(16, Color.WHITE, FigmaTheme.LINE, 1);
        searchHero.setLayout(new BoxLayout(searchHero, BoxLayout.Y_AXIS));
        searchHero.setBorder(BorderFactory.createEmptyBorder(22, 26, 22, 26));

        JLabel eye = new JLabel("CAMPUS ITEM DIRECTORY");
        eye.setFont(FigmaTheme.FONT_EYEBROW);
        eye.setForeground(FigmaTheme.BLUE);
        searchHero.add(eye);
        searchHero.add(Box.createVerticalStrut(4));

        JLabel tit = new JLabel("Find your missing item");
        tit.setFont(FigmaTheme.FONT_TITLE);
        tit.setForeground(FigmaTheme.INK);
        searchHero.add(tit);
        searchHero.add(Box.createVerticalStrut(14));

        // Large Search Bar
        JPanel searchBar = new JPanel(new BorderLayout(10, 0));
        searchBar.setOpaque(false);
        searchInput = new PlaceholderTextField("Search by item name, category, or keyword...");
        FigmaTheme.styleField(searchInput);
        searchInput.addActionListener(e -> loadSearchItems());
        searchInput.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { loadSearchItems(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { loadSearchItems(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { loadSearchItems(); }
        });

        JButton searchBtn = FigmaTheme.createButton("Search items", "primary");
        searchBtn.addActionListener(e -> loadSearchItems());
        searchBar.add(searchInput, BorderLayout.CENTER);
        searchBar.add(searchBtn, BorderLayout.EAST);
        searchHero.add(searchBar);
        searchHero.add(Box.createVerticalStrut(10));

        // Quick Category Filter Chips
        JPanel chipsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        chipsRow.setOpaque(false);
        String[] chipLabels = new String[]{"All Categories", "Electronics", "ID Cards & Documents", "Books & Stationery", "Wallets & Bags", "Keys", "Other"};
        for (String chip : chipLabels) {
            String shortName = chip.contains("&") ? chip.split("&")[0].trim() : chip;
            if (chip.equals("All Categories")) shortName = "All";
            JButton chipBtn = FigmaTheme.createButton(shortName, "secondary");
            chipBtn.setFont(FigmaTheme.FONT_SMALL);
            final String targetCat = chip;
            chipBtn.addActionListener(e -> {
                if (searchCatSelect != null) {
                    searchCatSelect.setSelectedItem(targetCat);
                }
            });
            chipsRow.add(chipBtn);
        }
        searchHero.add(chipsRow);
        searchHero.add(Box.createVerticalStrut(12));

        // Filter Tabs (All, Lost, Found)
        JPanel filterRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filterRow.setOpaque(false);

        JButton tabAll = FigmaTheme.createButton("All items", "secondary");
        JButton tabLost = FigmaTheme.createButton("Lost items", "secondary");
        JButton tabFound = FigmaTheme.createButton("Found items", "secondary");

        tabAll.addActionListener(e -> { searchTypeTab = "All"; loadSearchItems(); });
        tabLost.addActionListener(e -> { searchTypeTab = "Lost"; loadSearchItems(); });
        tabFound.addActionListener(e -> { searchTypeTab = "Found"; loadSearchItems(); });

        searchCatSelect = new JComboBox<>(new String[]{
                "All Categories", "Electronics", "ID Cards & Documents", "Books & Stationery", "Wallets & Bags", "Keys", "Other"
        });
        FigmaTheme.styleSelect(searchCatSelect);
        searchCatSelect.addActionListener(e -> loadSearchItems());

        filterRow.add(tabAll);
        filterRow.add(tabLost);
        filterRow.add(tabFound);
        filterRow.add(Box.createHorizontalStrut(16));
        filterRow.add(new JLabel("Category:"));
        filterRow.add(searchCatSelect);

        searchHero.add(filterRow);
        p.add(searchHero, BorderLayout.NORTH);

        // Search Results Table Card
        RoundedPanel tableCard = new RoundedPanel(16, Color.WHITE, FigmaTheme.LINE, 1);
        tableCard.setLayout(new BorderLayout());
        tableCard.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        searchModel = new DefaultTableModel(new String[]{"#", "Case ID", "Item Name", "Type", "Category", "Location", "Date", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        searchTable = new JTable(searchModel);
        FigmaTheme.styleTable(searchTable);
        searchTable.setAutoCreateRowSorter(true);
        searchTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    viewSelectedSearchItem();
                }
            }
        });

        JScrollPane scroll = new JScrollPane(searchTable);
        FigmaTheme.styleScrollPane(scroll);
        tableCard.add(scroll, BorderLayout.CENTER);

        JPanel bottomRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        bottomRow.setOpaque(false);
        JButton printBtn = FigmaTheme.createButton("🖨️ Print Report", "secondary");
        printBtn.addActionListener(e -> ExportUtil.printTableReport(searchTable, "Campus Lost & Found Registry", this));
        JButton exportBtn = FigmaTheme.createButton("📥 Export CSV", "secondary");
        exportBtn.addActionListener(e -> ExportUtil.exportTableToCSV(searchTable, this, "search_results.csv"));

        JButton detailsBtn = FigmaTheme.createButton("View Full Details", "primary");
        detailsBtn.addActionListener(e -> viewSelectedSearchItem());

        bottomRow.add(printBtn);
        bottomRow.add(exportBtn);
        bottomRow.add(detailsBtn);
        tableCard.add(bottomRow, BorderLayout.SOUTH);

        p.add(tableCard, BorderLayout.CENTER);
        return p;
    }

    // =========================================================================
    // View 4: Claim Form View
    // =========================================================================
    private JPanel buildClaimFormView() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(20, 36, 30, 36));

        JPanel claimCard = new RoundedPanel(16, Color.WHITE, FigmaTheme.LINE, 1);
        claimCard.setLayout(new BoxLayout(claimCard, BoxLayout.Y_AXIS));
        claimCard.setBorder(BorderFactory.createEmptyBorder(28, 36, 28, 36));
        claimCard.setMaximumSize(new Dimension(860, 600));

        JLabel eye = new JLabel("OWNERSHIP VERIFICATION");
        eye.setFont(FigmaTheme.FONT_EYEBROW);
        eye.setForeground(FigmaTheme.BLUE);
        claimCard.add(eye);
        claimCard.add(Box.createVerticalStrut(4));

        JLabel title = new JLabel("Submit an Ownership Claim");
        title.setFont(FigmaTheme.FONT_TITLE);
        title.setForeground(FigmaTheme.INK);
        claimCard.add(title);
        claimCard.add(Box.createVerticalStrut(4));

        JLabel sub = new JLabel("Share distinguishing details and proof that only the true owner would know.");
        sub.setFont(FigmaTheme.FONT_BODY);
        sub.setForeground(FigmaTheme.MUTED);
        claimCard.add(sub);
        claimCard.add(Box.createVerticalStrut(18));

        // Selected Item Summary Pill
        JPanel itemPill = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 6));
        itemPill.setBackground(new Color(0xF8, 0xFA, 0xFC));
        itemPill.setBorder(BorderFactory.createLineBorder(FigmaTheme.LINE, 1));
        claimItemTitle = new JLabel("Selected Item: N/A");
        claimItemTitle.setFont(FigmaTheme.FONT_BODY_BOLD);
        claimItemLocation = new JLabel("Location: N/A");
        claimItemLocation.setFont(FigmaTheme.FONT_SMALL);
        itemPill.add(claimItemTitle);
        itemPill.add(new JLabel("•"));
        itemPill.add(claimItemLocation);
        claimCard.add(itemPill);
        claimCard.add(Box.createVerticalStrut(14));

        // Proof Description
        claimProofArea = new JTextArea(4, 20);
        claimProofArea.setFont(FigmaTheme.FONT_BODY);
        claimProofArea.setLineWrap(true);
        claimProofArea.setWrapStyleWord(true);
        claimProofArea.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        JScrollPane proofScroll = new JScrollPane(claimProofArea);
        proofScroll.setBorder(BorderFactory.createLineBorder(FigmaTheme.INPUT_BORDER, 1));
        FigmaTheme.styleScrollPane(proofScroll);
        claimCard.add(createFieldGroup("Ownership Proof Description *", proofScroll));
        claimCard.add(Box.createVerticalStrut(12));

        // Additional Identifiers
        claimExtraArea = new JTextArea(3, 20);
        claimExtraArea.setFont(FigmaTheme.FONT_BODY);
        claimExtraArea.setLineWrap(true);
        claimExtraArea.setWrapStyleWord(true);
        claimExtraArea.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        JScrollPane extraScroll = new JScrollPane(claimExtraArea);
        extraScroll.setBorder(BorderFactory.createLineBorder(FigmaTheme.INPUT_BORDER, 1));
        FigmaTheme.styleScrollPane(extraScroll);
        claimCard.add(createFieldGroup("Additional Identifying Details (Serial #, Wallpaper, Markings)", extraScroll));
        claimCard.add(Box.createVerticalStrut(20));

        // Actions
        JPanel actRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actRow.setOpaque(false);

        JButton cancelBtn = FigmaTheme.createButton("Cancel", "secondary");
        cancelBtn.addActionListener(e -> navigateTo("search"));

        JButton submitClaimBtn = FigmaTheme.createButton("Submit Claim  ›", "primary");
        submitClaimBtn.addActionListener(e -> handleSubmitClaim());

        actRow.add(cancelBtn);
        actRow.add(submitClaimBtn);
        claimCard.add(actRow);

        JPanel centerWrap = new JPanel(new FlowLayout(FlowLayout.CENTER));
        centerWrap.setOpaque(false);
        centerWrap.add(claimCard);

        JScrollPane scroll = new JScrollPane(centerWrap);
        FigmaTheme.styleScrollPane(scroll);
        p.add(scroll, BorderLayout.CENTER);
        return p;
    }

    // =========================================================================
    // View 5: My Reports View
    // =========================================================================
    private JPanel buildMyReportsView() {
        JPanel p = new JPanel(new BorderLayout(0, 16));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(22, 28, 28, 28));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel title = new JLabel("My Submitted Reports");
        title.setFont(FigmaTheme.FONT_TITLE);
        title.setForeground(FigmaTheme.INK);

        JButton newRepBtn = FigmaTheme.createButton("+ New report", "primary");
        newRepBtn.addActionListener(e -> navigateTo("lost"));
        top.add(title, BorderLayout.WEST);
        top.add(newRepBtn, BorderLayout.EAST);
        p.add(top, BorderLayout.NORTH);

        RoundedPanel tableCard = new RoundedPanel(16, Color.WHITE, FigmaTheme.LINE, 1);
        tableCard.setLayout(new BorderLayout());
        tableCard.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        myReportsModel = new DefaultTableModel(new String[]{"#", "Case ID", "Item Name", "Type", "Category", "Location", "Date", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        myReportsTable = new JTable(myReportsModel);
        FigmaTheme.styleTable(myReportsTable);
        myReportsTable.setAutoCreateRowSorter(true);

        JScrollPane scroll = new JScrollPane(myReportsTable);
        FigmaTheme.styleScrollPane(scroll);
        tableCard.add(scroll, BorderLayout.CENTER);

        JPanel bottomRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        bottomRow.setOpaque(false);
        JButton refreshBtn = FigmaTheme.createButton("Refresh", "secondary");
        refreshBtn.addActionListener(e -> loadMyReports());
        JButton viewBtn = FigmaTheme.createButton("View Details", "primary");
        viewBtn.addActionListener(e -> viewSelectedMyReport());

        bottomRow.add(refreshBtn);
        bottomRow.add(viewBtn);
        tableCard.add(bottomRow, BorderLayout.SOUTH);

        p.add(tableCard, BorderLayout.CENTER);
        return p;
    }

    // =========================================================================
    // View 6: My Claims View
    // =========================================================================
    private JPanel buildMyClaimsView() {
        JPanel p = new JPanel(new BorderLayout(0, 16));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(22, 28, 28, 28));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel title = new JLabel("My Ownership Claims");
        title.setFont(FigmaTheme.FONT_TITLE);
        title.setForeground(FigmaTheme.INK);

        JButton findBtn = FigmaTheme.createButton("Find an item", "outline");
        findBtn.addActionListener(e -> navigateTo("search"));
        top.add(title, BorderLayout.WEST);
        top.add(findBtn, BorderLayout.EAST);
        p.add(top, BorderLayout.NORTH);

        RoundedPanel tableCard = new RoundedPanel(16, Color.WHITE, FigmaTheme.LINE, 1);
        tableCard.setLayout(new BorderLayout());
        tableCard.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        myClaimsModel = new DefaultTableModel(new String[]{"#", "Claim ID", "Case ID", "Item Name", "Date Filed", "Status", "Security & Admin Review"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        myClaimsTable = new JTable(myClaimsModel);
        FigmaTheme.styleTable(myClaimsTable);
        myClaimsTable.setAutoCreateRowSorter(true);
        myClaimsTable.getColumnModel().getColumn(6).setPreferredWidth(260);

        JScrollPane scroll = new JScrollPane(myClaimsTable);
        FigmaTheme.styleScrollPane(scroll);
        tableCard.add(scroll, BorderLayout.CENTER);

        JPanel bottomRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 8));
        bottomRow.setOpaque(false);
        JButton refreshBtn = FigmaTheme.createButton("Refresh Claims", "secondary");
        refreshBtn.addActionListener(e -> loadMyClaims());
        bottomRow.add(refreshBtn);
        tableCard.add(bottomRow, BorderLayout.SOUTH);

        p.add(tableCard, BorderLayout.CENTER);
        return p;
    }

    // =========================================================================
    // View 7: Profile & Settings View
    // =========================================================================
    private JPanel buildProfileView() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(22, 36, 30, 36));

        RoundedPanel card = new RoundedPanel(16, Color.WHITE, FigmaTheme.LINE, 1);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(28, 36, 28, 36));
        card.setMaximumSize(new Dimension(860, 560));

        JLabel title = new JLabel("Profile & Settings");
        title.setFont(FigmaTheme.FONT_TITLE);
        title.setForeground(FigmaTheme.INK);
        card.add(title);
        card.add(Box.createVerticalStrut(16));

        profNameField = new PlaceholderTextField(currentUser.getName());
        profPhoneField = new PlaceholderTextField(currentUser.getPhone());
        FigmaTheme.styleField(profNameField);
        FigmaTheme.styleField(profPhoneField);

        profDeptCombo = new JComboBox<>(new String[]{
                "Computer Science & Engineering", "Information Technology", "Electronics & Communication",
                "Mechanical Engineering", "Civil Engineering", "Biotechnology", "Other"
        });
        FigmaTheme.styleSelect(profDeptCombo);
        if (currentUser.getDepartment() != null) profDeptCombo.setSelectedItem(currentUser.getDepartment());

        profSemCombo = new JComboBox<>(new String[]{
                "Semester 1", "Semester 2", "Semester 3", "Semester 4", "Semester 5", "Semester 6", "Semester 7", "Semester 8"
        });
        FigmaTheme.styleSelect(profSemCombo);
        if (currentUser.getSemester() != null) profSemCombo.setSelectedItem(currentUser.getSemester());

        card.add(createFieldGroup("Full Name", profNameField));
        card.add(Box.createVerticalStrut(10));
        card.add(createFieldGroup("Phone Number", profPhoneField));
        card.add(Box.createVerticalStrut(10));
        card.add(createFieldGroup("Department", profDeptCombo));
        card.add(Box.createVerticalStrut(10));
        card.add(createFieldGroup("Semester", profSemCombo));
        card.add(Box.createVerticalStrut(22));

        JButton saveBtn = FigmaTheme.createButton("Save changes", "primary");
        saveBtn.addActionListener(e -> handleUpdateProfile());
        card.add(saveBtn);

        JPanel centerWrap = new JPanel(new FlowLayout(FlowLayout.CENTER));
        centerWrap.setOpaque(false);
        centerWrap.add(card);

        JScrollPane scroll = new JScrollPane(centerWrap);
        FigmaTheme.styleScrollPane(scroll);
        p.add(scroll, BorderLayout.CENTER);
        return p;
    }

    private JPanel createFieldGroup(String label, javax.swing.JComponent comp) {
        return createFieldGroup(new JLabel(label), comp);
    }

    private JPanel createFieldGroup(JLabel labelComp, javax.swing.JComponent comp) {
        JPanel p = new JPanel(new BorderLayout(0, 5));
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        labelComp.setFont(FigmaTheme.FONT_BODY_BOLD);
        labelComp.setForeground(new Color(0x33, 0x41, 0x55));
        p.add(labelComp, BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    // =========================================================================
    // Data Loading & Handlers
    // =========================================================================
    public void refreshAllData() {
        if (currentUser == null) return;
        try {
            int lost = itemDAO.countUserReportsByType(currentUser.getUserId(), "LOST");
            int found = itemDAO.countUserReportsByType(currentUser.getUserId(), "FOUND");
            int pending = claimDAO.countUserPendingClaims(currentUser.getUserId());
            int userReturned = itemDAO.countUserReturnedItems(currentUser.getUserId());

            int campusLost = itemDAO.countByType("LOST");
            int campusFound = itemDAO.countByType("FOUND");
            int campusReturned = itemDAO.countByStatus("RETURNED");
            int totalCampus = campusLost + campusFound;
            long returnRate = totalCampus > 0 ? Math.round((campusReturned * 100.0) / totalCampus) : 0;

            lostStat.setValue(String.valueOf(lost));
            lostStat.setTrend(campusLost + " campus-wide");

            foundStat.setValue(String.valueOf(campusFound));
            foundStat.setTrend(found + " reported by you");

            pendingStat.setValue(String.valueOf(pending));
            pendingStat.setTrend(pending > 0 ? "Awaiting review" : "All caught up");

            returnedStat.setValue(String.valueOf(campusReturned));
            returnedStat.setTrend(userReturned + " yours · " + returnRate + "% rate");

            barChart.setValues(campusLost, campusFound);

            loadRecentItems();
            loadSearchItems();
            loadMyReports();
            loadMyClaims();

        } catch (SQLException e) {
            System.err.println("[FigmaStudentDashboard] Refresh error: " + e.getMessage());
        }
    }

    private void loadRecentItems() {
        try {
            recentItemList = itemDAO.searchItems(null, null, null, null, null, "AVAILABLE");
            recentModel.setRowCount(0);
            int rowNumber = 1;
            for (Item item : recentItemList) {
                if (rowNumber > 8) break;
                String caseId = String.format("#LF-%03d", item.getItemId());
                recentModel.addRow(new Object[]{
                        rowNumber++, caseId, item.getItemName(), item.getItemType(),
                        item.getLocation(), item.getItemDate(), item.getStatus()
                });
            }
        } catch (SQLException e) {
            System.err.println("Recent load failed: " + e.getMessage());
        }
    }

    private void loadSearchItems() {
        String kw = searchInput != null ? searchInput.getText() : null;
        String type = "All".equalsIgnoreCase(searchTypeTab) ? null : searchTypeTab.toUpperCase();
        String cat = (searchCatSelect != null && !"All Categories".equalsIgnoreCase((String) searchCatSelect.getSelectedItem()))
                ? (String) searchCatSelect.getSelectedItem() : null;

        try {
            searchItemList = itemService.searchItems(kw, cat, null, type, null, null);
            searchModel.setRowCount(0);
            int seq = 1;
            for (Item i : searchItemList) {
                searchModel.addRow(new Object[]{
                        seq++,
                        String.format("#LF-%03d", i.getItemId()),
                        i.getItemName(),
                        i.getItemType(),
                        i.getCategory(),
                        i.getLocation(),
                        i.getItemDate(),
                        i.getStatus()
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
            int seq = 1;
            for (Item item : myReportsList) {
                myReportsModel.addRow(new Object[]{
                        seq++,
                        String.format("#LF-%03d", item.getItemId()),
                        item.getItemName(),
                        item.getItemType(),
                        item.getCategory(),
                        item.getLocation(),
                        item.getItemDate(),
                        item.getStatus()
                });
            }
        } catch (SQLException e) {
            System.err.println("My reports failed: " + e.getMessage());
        }
    }

    private void loadMyClaims() {
        try {
            myClaimsList = claimDAO.findByUserId(currentUser.getUserId());
            myClaimsModel.setRowCount(0);
            int seq = 1;
            for (Claim c : myClaimsList) {
                myClaimsModel.addRow(new Object[]{
                        seq++,
                        String.format("#CLM-%03d", c.getClaimId()),
                        String.format("#LF-%03d", c.getItemId()),
                        c.getItemName() != null ? c.getItemName() : "Item #" + c.getItemId(),
                        c.getClaimDate(),
                        c.getClaimStatus(),
                        c.getAdminRemarks() != null ? c.getAdminRemarks() : "Under review by security desk"
                });
            }
        } catch (SQLException e) {
            System.err.println("My claims failed: " + e.getMessage());
        }
    }

    private void chooseReportImage() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Select Item Photograph");
        chooser.setFileFilter(new FileNameExtensionFilter("Image Files (*.jpg, *.png, *.jpeg)", "jpg", "png", "jpeg"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File f = chooser.getSelectedFile();
            try {
                if (ImageIO.read(f) != null) {
                    reportSelectedImage = f;
                    reportImgPreview.setIcon(ImageUtil.loadScaledImage(f.getAbsolutePath(), 72, 72, "Photo"));
                }
            } catch (Exception ignored) {}
        }
    }

    private void handleSubmitReport() {
        String name = reportNameField.getText();
        String cat = (String) reportCatCombo.getSelectedItem();
        String dateStr = reportDateField.getText();
        String loc = reportLocField.getText();
        String desc = reportDescArea.getText();

        if (!Validation.isValidDate(dateStr)) {
            JOptionPane.showMessageDialog(this, "Please enter a valid date in YYYY-MM-DD format.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Item createdItem;
            if ("Lost".equalsIgnoreCase(currentReportType)) {
                createdItem = itemService.reportLostItemWithResult(currentUser.getUserId(), name, cat, loc, Validation.parseDate(dateStr), desc, reportSelectedImage);
            } else {
                createdItem = itemService.reportFoundItemWithResult(currentUser.getUserId(), name, cat, loc, Validation.parseDate(dateStr), desc, reportSelectedImage);
            }

            if (createdItem != null) {
                refreshAllData();

                // Proactive Smart Match Detection upon submission
                List<MatchEngine.MatchResult> matches = MatchEngine.findMatches(createdItem);
                if (matches != null && !matches.isEmpty() && matches.get(0).getScore() >= 35) {
                    int choice = JOptionPane.showOptionDialog(this,
                            "<html><b>" + currentReportType + " Report Submitted Successfully!</b> (Case " + String.format("#LF-%03d", createdItem.getItemId()) + ")<br><br>" +
                            "🎉 <font color='#2563EB'><b>Smart Match Detected " + matches.size() + " Potential Match" + (matches.size() > 1 ? "es" : "") + "!</b></font><br>" +
                            "Top candidate: <b>" + matches.get(0).getItem().getItemName() + "</b> (" + matches.get(0).getScore() + "% similarity)<br><br>" +
                            "Would you like to review potential matches and claim your item now?</html>",
                            "Smart Match Engine",
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.QUESTION_MESSAGE,
                            null,
                            new Object[]{"Review Matches Now", "View Reports"},
                            "Review Matches Now");

                    if (choice == JOptionPane.YES_OPTION) {
                        new MatchingSuggestionsDialog(this, createdItem, matches).setVisible(true);
                    }
                } else {
                    JOptionPane.showMessageDialog(this,
                            currentReportType + " report registered successfully!\nAssigned Tracking Code: " + String.format("#LF-%03d", createdItem.getItemId()),
                            "Report Registered", JOptionPane.INFORMATION_MESSAGE);
                }

                navigateTo("reports");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void openClaimView(Item item) {
        this.targetClaimItem = item;
        claimItemTitle.setText("Item: " + item.getItemName() + " (#" + item.getItemId() + ")");
        claimItemLocation.setText("Found at: " + item.getLocation());
        claimProofArea.setText("");
        claimExtraArea.setText("");
        cardLayout.show(mainContent, "claim-form");
        topbarTitle.setText("Submit Ownership Claim");
    }

    private void handleSubmitClaim() {
        if (targetClaimItem == null) return;
        String proof = claimProofArea.getText();
        String extra = claimExtraArea.getText();

        if (proof.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter your ownership proof details.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String totalProof = proof.trim();
        if (!extra.trim().isEmpty()) {
            totalProof += "\n[Identifiers]: " + extra.trim();
        }

        try {
            boolean ok = claimService.submitClaim(targetClaimItem.getItemId(), currentUser.getUserId(), totalProof);
            if (ok) {
                JOptionPane.showMessageDialog(this, "Claim submitted successfully!\nCampus security will review your proof.", "Claim Registered", JOptionPane.INFORMATION_MESSAGE);
                navigateTo("claims");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Claim Notice", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void viewSelectedRecentItem() {
        int r = recentActivityTable.getSelectedRow();
        if (r >= 0) {
            int m = recentActivityTable.convertRowIndexToModel(r);
            if (m >= 0 && m < recentItemList.size()) {
                new ItemDetailsFrame(recentItemList.get(m), this::refreshAllData).setVisible(true);
            }
        }
    }

    private void viewSelectedSearchItem() {
        int r = searchTable.getSelectedRow();
        if (r >= 0) {
            int m = searchTable.convertRowIndexToModel(r);
            if (m >= 0 && m < searchItemList.size()) {
                Item item = searchItemList.get(m);
                new ItemDetailsFrame(item, this::refreshAllData).setVisible(true);
            }
        }
    }

    private void viewSelectedMyReport() {
        int r = myReportsTable.getSelectedRow();
        if (r >= 0) {
            int m = myReportsTable.convertRowIndexToModel(r);
            if (m >= 0 && m < myReportsList.size()) {
                new ItemDetailsFrame(myReportsList.get(m), this::refreshAllData).setVisible(true);
            }
        }
    }

    private void showNotificationCenter(Component anchor) {
        JDialog dlg = new JDialog(this, "Notifications & Alerts", false);
        dlg.setSize(420, 500);
        dlg.setLocationRelativeTo(anchor);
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
        JLabel title = new JLabel("Campus Notifications");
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
            JOptionPane.showMessageDialog(this, "All notifications marked as read.", "Notifications", JOptionPane.INFORMATION_MESSAGE);
        });
        header.add(clearBtn, BorderLayout.EAST);
        dlg.add(header, BorderLayout.NORTH);

        JPanel listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBackground(FigmaTheme.BG);
        listPanel.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        try {
            int userReports = itemDAO.countUserReportsByType(currentUser.getUserId(), "LOST") +
                              itemDAO.countUserReportsByType(currentUser.getUserId(), "FOUND");
            int pendingClaims = claimDAO.countUserPendingClaims(currentUser.getUserId());

            // 1. Submissions Alert
            listPanel.add(createNotificationCard(
                    "📦 Item Submissions Registry",
                    "You have " + userReports + " active item report(s) in the FindIt system.",
                    "Active",
                    new Color(0x25, 0x63, 0xEB)
            ));
            listPanel.add(Box.createVerticalStrut(10));

            // 2. Claims Update
            listPanel.add(createNotificationCard(
                    "⏳ Claim Adjudication Status",
                    pendingClaims > 0 ? "You have " + pendingClaims + " claim(s) currently awaiting verification by security."
                                      : "No pending claims. All your submitted claims are up to date.",
                    pendingClaims > 0 ? "Under Review" : "Up to date",
                    pendingClaims > 0 ? new Color(0xF5, 0x9E, 0x0B) : new Color(0x16, 0xA3, 0x4A)
            ));
            listPanel.add(Box.createVerticalStrut(10));

            // 3. Match Engine Alert
            listPanel.add(createNotificationCard(
                    "🔍 Auto-Match Detection",
                    "The automated similarity engine is scanning newly found items for possible matches.",
                    "Scanning Live",
                    new Color(0x8B, 0x5C, 0xF6)
            ));
            listPanel.add(Box.createVerticalStrut(10));

            // 4. Verification Protocol
            listPanel.add(createNotificationCard(
                    "🛡️ Security Handover Protocol",
                    "Approved claim handovers take place in-person at Campus Security Desk (Room 102).",
                    "Policy",
                    new Color(0x64, 0x74, 0x8B)
            ));

        } catch (Exception ex) {
            listPanel.add(new JLabel("No alerts at this time."));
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

    private void handleUpdateProfile() {
        currentUser.setName(profNameField.getText());
        currentUser.setPhone(profPhoneField.getText());
        currentUser.setDepartment((String) profDeptCombo.getSelectedItem());
        currentUser.setSemester((String) profSemCombo.getSelectedItem());

        try {
            authService.updateProfile(currentUser);
            JOptionPane.showMessageDialog(this, "Profile changes saved successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleLogout() {
        int res = JOptionPane.showConfirmDialog(this, "Are you sure you want to log out of FindIt?", "Sign Out", JOptionPane.YES_NO_OPTION);
        if (res == JOptionPane.YES_OPTION) {
            SessionManager.logout();
            new FigmaLoginFrame().setVisible(true);
            dispose();
        }
    }
}
