package View;

import DAO.ProductDAO;
import model.Product;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

/**
 * Dark glassmorphic Swing inventory dashboard over a live 3D animated background.
 */
public class DashboardFrame extends JFrame {
    private static final Color TEXT_LIGHT = new Color(248, 250, 252);
    private static final Color TEXT_SILVER = new Color(203, 213, 225);
    private static final Color TEXT_SLATE = new Color(148, 163, 184);
    private static final Color GLASS_TOP = new Color(30, 41, 59, 178);
    private static final Color GLASS_BOTTOM = new Color(15, 23, 42, 140);
    private static final Color GLASS_BORDER = new Color(148, 163, 184, 68);
    private static final Color GLASS_RIM = new Color(255, 255, 255, 42);

    private final String currentUsername;
    private final String currentRole;

    private JTable productsTable;
    private DefaultTableModel tableModel;
    private int hoveredRow = -1;

    private JTextField searchField;
    private JComboBox<String> categoryCombo;
    private JComboBox<String> statusCombo;

    private JLabel pageTitleLabel;
    private JLabel pageSubLabel;
    private JLabel modeBadgeLabel;

    private JLabel totalSkusLabel;
    private JLabel totalSkusSubLabel;
    private JLabel totalUnitsLabel;
    private JLabel totalUnitsSubLabel;
    private JLabel totalValueLabel;
    private JLabel totalValueSubLabel;
    private JLabel lowStockCountLabel;
    private JLabel lowStockSubLabel;

    private int targetSkus = 0;
    private int targetUnits = 0;
    private double targetValue = 0.0;
    private int targetAlerts = 0;
    private float kpiAnimProgress = 0f;
    private Timer kpiTimer;

    private JPanel kpiRowPanel;
    private JPanel chartsRowPanel;
    private UITheme.Animated3DBackgroundPanel workspace3D;
    private UITheme.RoundedPanel tableCardPanel;
    private AnalyticsPanels.CategoryValuationChartPanel categoryChart;
    private AnalyticsPanels.StockHealthChartPanel healthChart;

    private UITheme.SidebarNavButton navOverviewBtn;
    private UITheme.SidebarNavButton navInventoryBtn;
    private UITheme.SidebarNavButton navAlertsBtn;
    private UITheme.SidebarNavButton navAnalyticsBtn;
    private String activeView = "overview";

    private UITheme.RoundedPanel toastPanel;
    private JLabel toastLabel;
    private Timer toastHideTimer;

    private List<Product> allCachedProducts = new ArrayList<>();

    public DashboardFrame() {
        this("admin", "Administrator");
    }

    public DashboardFrame(String username, String role) {
        this.currentUsername = username;
        this.currentRole = role;

        setTitle("StockFlow — Inventory Management");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1360, 860);
        setMinimumSize(new Dimension(1120, 700));
        setLocationRelativeTo(null);
        setIconImage(LoginFrame.createAppIcon());

        initUI();
        loadProducts();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.SIDEBAR_BG);

        root.add(buildSidebar(), BorderLayout.WEST);

        workspace3D = new UITheme.Animated3DBackgroundPanel(true);
        workspace3D.setLayout(new BorderLayout(0, 14));
        workspace3D.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        workspace3D.add(buildTopHeader(), BorderLayout.NORTH);

        JPanel contentStack = new JPanel(new BorderLayout(0, 14));
        contentStack.setOpaque(false);

        JPanel topVisuals = new JPanel(new BorderLayout(0, 14));
        topVisuals.setOpaque(false);

        kpiRowPanel = buildKpiCards();
        chartsRowPanel = buildChartsRow();
        topVisuals.add(kpiRowPanel, BorderLayout.NORTH);
        topVisuals.add(chartsRowPanel, BorderLayout.CENTER);

        tableCardPanel = buildTableCard();

        contentStack.add(topVisuals, BorderLayout.NORTH);
        contentStack.add(tableCardPanel, BorderLayout.CENTER);

        workspace3D.add(contentStack, BorderLayout.CENTER);
        root.add(workspace3D, BorderLayout.CENTER);

        JLayeredPane layered = new JLayeredPane() {
            @Override
            public void doLayout() {
                root.setBounds(0, 0, getWidth(), getHeight());
                if (toastPanel != null && toastPanel.isVisible()) {
                    Dimension d = toastPanel.getPreferredSize();
                    toastPanel.setBounds(getWidth() - d.width - 26, getHeight() - d.height - 22, d.width, d.height);
                }
            }
        };
        layered.add(root, JLayeredPane.DEFAULT_LAYER);

        toastPanel = new UITheme.RoundedPanel(10, new Color(15, 23, 42, 235), UITheme.PRIMARY, true);
        toastPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 10));
        toastPanel.setVisible(false);
        toastLabel = new JLabel("");
        toastLabel.setFont(UITheme.font(Font.BOLD, 12));
        toastLabel.setForeground(TEXT_LIGHT);
        toastPanel.add(toastLabel);
        layered.add(toastPanel, JLayeredPane.POPUP_LAYER);

        setContentPane(layered);
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(new Color(13, 17, 28));
        sidebar.setPreferredSize(new Dimension(240, 0));
        sidebar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(51, 65, 85, 130)),
                BorderFactory.createEmptyBorder(20, 10, 16, 10)
        ));

        JPanel brandPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        brandPanel.setOpaque(false);
        brandPanel.setBorder(BorderFactory.createEmptyBorder(0, 6, 18, 6));

        JLabel logoIcon = new JLabel(new ImageIcon(LoginFrame.createAppIcon()));
        JPanel brandText = new JPanel(new GridLayout(2, 1));
        brandText.setOpaque(false);
        JLabel nameLbl = new JLabel("StockFlow");
        nameLbl.setFont(UITheme.font(Font.BOLD, 17));
        nameLbl.setForeground(Color.WHITE);
        JLabel tagLbl = new JLabel("Inventory Suite");
        tagLbl.setFont(UITheme.font(Font.PLAIN, 11));
        tagLbl.setForeground(TEXT_SLATE);
        brandText.add(nameLbl);
        brandText.add(tagLbl);

        brandPanel.add(logoIcon);
        brandPanel.add(brandText);

        JPanel navList = new JPanel();
        navList.setLayout(new BoxLayout(navList, BoxLayout.Y_AXIS));
        navList.setOpaque(false);

        JLabel menuHeader = new JLabel("NAVIGATION");
        menuHeader.setFont(UITheme.font(Font.BOLD, 10));
        menuHeader.setForeground(TEXT_SLATE);
        menuHeader.setBorder(BorderFactory.createEmptyBorder(4, 16, 8, 8));
        menuHeader.setAlignmentX(Component.LEFT_ALIGNMENT);

        navOverviewBtn = new UITheme.SidebarNavButton("Overview");
        navInventoryBtn = new UITheme.SidebarNavButton("Inventory");
        navAlertsBtn = new UITheme.SidebarNavButton("Low Stock");
        navAnalyticsBtn = new UITheme.SidebarNavButton("Analytics");

        navOverviewBtn.setActive(true);
        navOverviewBtn.addActionListener(e -> switchView("overview"));
        navInventoryBtn.addActionListener(e -> switchView("inventory"));
        navAlertsBtn.addActionListener(e -> switchView("alerts"));
        navAnalyticsBtn.addActionListener(e -> switchView("analytics"));

        navList.add(menuHeader);
        navList.add(navOverviewBtn);
        navList.add(Box.createRigidArea(new Dimension(0, 3)));
        navList.add(navInventoryBtn);
        navList.add(Box.createRigidArea(new Dimension(0, 3)));
        navList.add(navAlertsBtn);
        navList.add(Box.createRigidArea(new Dimension(0, 3)));
        navList.add(navAnalyticsBtn);

        JPanel topSection = new JPanel(new BorderLayout());
        topSection.setOpaque(false);
        topSection.add(brandPanel, BorderLayout.NORTH);
        topSection.add(navList, BorderLayout.CENTER);

        UITheme.RoundedPanel userCard = new UITheme.RoundedPanel(12, new Color(30, 41, 59, 170),
                new Color(71, 85, 105, 140), false);
        userCard.setLayout(new BorderLayout(8, 10));
        userCard.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel userRow = new JPanel(new BorderLayout(10, 0));
        userRow.setOpaque(false);

        String initials = currentUsername.isEmpty() ? "A" : currentUsername.substring(0, 1).toUpperCase();
        JLabel avatar = new JLabel(initials, SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UITheme.PRIMARY);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        avatar.setFont(UITheme.font(Font.BOLD, 14));
        avatar.setForeground(Color.WHITE);
        avatar.setPreferredSize(new Dimension(32, 32));

        JPanel userMeta = new JPanel(new GridLayout(2, 1));
        userMeta.setOpaque(false);
        JLabel uName = new JLabel(currentUsername);
        uName.setFont(UITheme.font(Font.BOLD, 13));
        uName.setForeground(Color.WHITE);
        JLabel uRole = new JLabel(currentRole);
        uRole.setFont(UITheme.font(Font.PLAIN, 11));
        uRole.setForeground(TEXT_SLATE);
        userMeta.add(uName);
        userMeta.add(uRole);

        userRow.add(avatar, BorderLayout.WEST);
        userRow.add(userMeta, BorderLayout.CENTER);

        modeBadgeLabel = new JLabel("MySQL Connected", SwingConstants.CENTER);
        modeBadgeLabel.setFont(UITheme.font(Font.BOLD, 11));
        modeBadgeLabel.setOpaque(true);
        modeBadgeLabel.setBackground(new Color(16, 185, 129, 32));
        modeBadgeLabel.setForeground(new Color(52, 211, 153));
        modeBadgeLabel.setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8));

        UITheme.ModernButton logoutBtn = UITheme.ModernButton.darkGlassSecondary("Sign Out");
        logoutBtn.setFont(UITheme.font(Font.BOLD, 12));
        logoutBtn.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });

        userCard.add(userRow, BorderLayout.NORTH);
        userCard.add(modeBadgeLabel, BorderLayout.CENTER);
        userCard.add(logoutBtn, BorderLayout.SOUTH);

        sidebar.add(topSection, BorderLayout.NORTH);
        sidebar.add(userCard, BorderLayout.SOUTH);
        return sidebar;
    }

    private JPanel buildTopHeader() {
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setOpaque(false);

        JPanel titleStack = new JPanel(new GridLayout(2, 1, 0, 2));
        titleStack.setOpaque(false);

        pageTitleLabel = new JLabel("Overview");
        pageTitleLabel.setFont(UITheme.font(Font.BOLD, 21));
        pageTitleLabel.setForeground(TEXT_LIGHT);

        pageSubLabel = new JLabel("Inventory valuation, stock health, and product catalog");
        pageSubLabel.setFont(UITheme.font(Font.PLAIN, 12));
        pageSubLabel.setForeground(TEXT_SLATE);

        titleStack.add(pageTitleLabel);
        titleStack.add(pageSubLabel);

        JPanel rightControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        rightControls.setOpaque(false);

        searchField = new JTextField(20);
        UITheme.styleDarkTextField(searchField);
        searchField.setPreferredSize(new Dimension(250, 34));
        searchField.setToolTipText("Search by product name, ID, or description");
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { applyClientFilter(); }
            @Override public void removeUpdate(DocumentEvent e) { applyClientFilter(); }
            @Override public void changedUpdate(DocumentEvent e) { applyClientFilter(); }
        });

        JLabel searchHint = new JLabel("Search");
        searchHint.setFont(UITheme.font(Font.BOLD, 12));
        searchHint.setForeground(TEXT_SILVER);

        UITheme.ModernButton addBtn = new UITheme.ModernButton("+ Add Product", UITheme.PRIMARY, UITheme.PRIMARY_DARK);
        addBtn.setPreferredSize(new Dimension(130, 34));
        addBtn.addActionListener(e -> showAddDialog());

        rightControls.add(searchHint);
        rightControls.add(searchField);
        rightControls.add(addBtn);

        header.add(titleStack, BorderLayout.CENTER);
        header.add(rightControls, BorderLayout.EAST);
        return header;
    }

    private JPanel buildKpiCards() {
        JPanel grid = new JPanel(new GridLayout(1, 4, 14, 0));
        grid.setOpaque(false);

        totalSkusLabel = new JLabel("0");
        totalSkusSubLabel = new JLabel("Active catalog items");

        totalUnitsLabel = new JLabel("0");
        totalUnitsSubLabel = new JLabel("Units across all SKUs");

        totalValueLabel = new JLabel("$0.00");
        totalValueSubLabel = new JLabel("Total stock valuation");

        lowStockCountLabel = new JLabel("0");
        lowStockSubLabel = new JLabel("Items below 10 units");

        grid.add(createKpiCard("TOTAL PRODUCTS", totalSkusLabel, totalSkusSubLabel, new Color(96, 165, 250)));
        grid.add(createKpiCard("UNITS IN STOCK", totalUnitsLabel, totalUnitsSubLabel, new Color(45, 212, 191)));
        grid.add(createKpiCard("INVENTORY VALUE", totalValueLabel, totalValueSubLabel, new Color(52, 211, 153)));
        grid.add(createKpiCard("REORDER ALERTS", lowStockCountLabel, lowStockSubLabel, new Color(251, 146, 60)));
        return grid;
    }

    private UITheme.RoundedPanel createKpiCard(String title, JLabel valueLabel, JLabel subLabel, Color accent) {
        UITheme.RoundedPanel card = new UITheme.RoundedPanel(14, new Color(22, 30, 48, 172), GLASS_BORDER, true);
        card.setGlassGradient(GLASS_TOP, GLASS_BOTTOM);
        card.setSpecularRimColor(GLASS_RIM);
        card.setLayout(new BorderLayout(0, 6));
        card.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JPanel topRow = new JPanel(new BorderLayout(8, 0));
        topRow.setOpaque(false);

        JPanel accentDot = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(accent);
                g2.fillOval(0, 4, 7, 7);
                g2.dispose();
            }
        };
        accentDot.setOpaque(false);
        accentDot.setPreferredSize(new Dimension(9, 14));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(UITheme.font(Font.BOLD, 11));
        titleLbl.setForeground(TEXT_SLATE);

        topRow.add(accentDot, BorderLayout.WEST);
        topRow.add(titleLbl, BorderLayout.CENTER);

        valueLabel.setFont(UITheme.font(Font.BOLD, 25));
        valueLabel.setForeground(TEXT_LIGHT);

        subLabel.setFont(UITheme.font(Font.PLAIN, 11));
        subLabel.setForeground(TEXT_SLATE);

        card.add(topRow, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        card.add(subLabel, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildChartsRow() {
        JPanel row = new JPanel(new GridLayout(1, 2, 14, 0));
        row.setOpaque(false);
        categoryChart = new AnalyticsPanels.CategoryValuationChartPanel();
        healthChart = new AnalyticsPanels.StockHealthChartPanel();
        row.add(categoryChart);
        row.add(healthChart);
        return row;
    }

    private UITheme.RoundedPanel buildTableCard() {
        UITheme.RoundedPanel card = new UITheme.RoundedPanel(14, new Color(22, 30, 48, 175), GLASS_BORDER, true);
        card.setGlassGradient(GLASS_TOP, GLASS_BOTTOM);
        card.setSpecularRimColor(GLASS_RIM);
        card.setLayout(new BorderLayout(0, 10));
        card.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JPanel toolbar = new JPanel(new BorderLayout(10, 0));
        toolbar.setOpaque(false);

        JPanel filterGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        filterGroup.setOpaque(false);

        JLabel tableHeading = new JLabel("Product Catalog");
        tableHeading.setFont(UITheme.font(Font.BOLD, 14));
        tableHeading.setForeground(TEXT_LIGHT);
        tableHeading.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));

        categoryCombo = new JComboBox<>();
        UITheme.styleDarkComboBox(categoryCombo);
        categoryCombo.setPreferredSize(new Dimension(148, 32));
        categoryCombo.addActionListener(e -> {
            if (categoryCombo.getItemCount() > 0) applyClientFilter();
        });

        statusCombo = new JComboBox<>(new String[]{
                "All Statuses", "In Stock", "Low Stock", "Critical", "Out of Stock"
        });
        UITheme.styleDarkComboBox(statusCombo);
        statusCombo.setPreferredSize(new Dimension(128, 32));
        statusCombo.addActionListener(e -> applyClientFilter());

        UITheme.ModernButton resetBtn = UITheme.ModernButton.darkGlassSecondary("Reset");
        resetBtn.setPreferredSize(new Dimension(74, 32));
        resetBtn.addActionListener(e -> {
            searchField.setText("");
            categoryCombo.setSelectedIndex(0);
            statusCombo.setSelectedIndex(0);
            if ("alerts".equals(activeView)) {
                switchView("overview");
            } else {
                loadProducts();
            }
        });

        filterGroup.add(tableHeading);
        filterGroup.add(categoryCombo);
        filterGroup.add(statusCombo);
        filterGroup.add(resetBtn);

        JPanel actionGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        actionGroup.setOpaque(false);

        UITheme.ModernButton editBtn = UITheme.ModernButton.darkGlassSecondary("Edit");
        editBtn.setPreferredSize(new Dimension(72, 32));
        editBtn.addActionListener(e -> showEditDialog());

        UITheme.ModernButton deleteBtn = UITheme.ModernButton.darkGlassDanger("Delete");
        deleteBtn.setPreferredSize(new Dimension(80, 32));
        deleteBtn.addActionListener(e -> deleteSelectedProduct());

        UITheme.ModernButton exportBtn = UITheme.ModernButton.darkGlassSecondary("Export CSV");
        exportBtn.setPreferredSize(new Dimension(102, 32));
        exportBtn.addActionListener(e -> exportTableToCsv());

        UITheme.ModernButton refreshBtn = UITheme.ModernButton.darkGlassSecondary("Refresh");
        refreshBtn.setPreferredSize(new Dimension(84, 32));
        refreshBtn.addActionListener(e -> loadProducts());

        actionGroup.add(editBtn);
        actionGroup.add(deleteBtn);
        actionGroup.add(exportBtn);
        actionGroup.add(refreshBtn);

        toolbar.add(filterGroup, BorderLayout.WEST);
        toolbar.add(actionGroup, BorderLayout.EAST);

        String[] columns = {"ID", "Product Name", "Category", "Qty", "Unit Price", "Description", "Total Value", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        productsTable = new JTable(tableModel);
        productsTable.setOpaque(false);
        productsTable.setRowHeight(36);
        productsTable.setFont(UITheme.font(Font.PLAIN, 13));
        productsTable.getTableHeader().setOpaque(false);
        productsTable.getTableHeader().setPreferredSize(new Dimension(0, 34));
        productsTable.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            { setOpaque(false); }
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setFont(UITheme.font(Font.BOLD, 12));
                setForeground(TEXT_SLATE);
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(71, 85, 105, 160)),
                        BorderFactory.createEmptyBorder(0, 10, 0, 10)
                ));
                setHorizontalAlignment((column == 0 || column == 3 || column == 4 || column == 6)
                        ? SwingConstants.RIGHT : SwingConstants.LEFT);
                return this;
            }
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(new Color(15, 23, 42, 185));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        });
        productsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        productsTable.setShowVerticalLines(false);
        productsTable.setShowHorizontalLines(true);
        productsTable.setGridColor(new Color(71, 85, 105, 90));
        productsTable.setFillsViewportHeight(true);
        productsTable.setIntercellSpacing(new Dimension(0, 0));

        productsTable.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int r = productsTable.rowAtPoint(e.getPoint());
                if (r != hoveredRow) {
                    hoveredRow = r;
                    productsTable.repaint();
                }
            }
        });
        productsTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseExited(MouseEvent e) {
                hoveredRow = -1;
                productsTable.repaint();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && productsTable.getSelectedRow() != -1) {
                    showEditDialog();
                }
            }
        });

        configureTableColumnsAndRenderers();

        JScrollPane scrollPane = new JScrollPane(productsTable);
        UITheme.styleScrollPane(scrollPane);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(71, 85, 105, 140), 1));

        card.add(toolbar, BorderLayout.NORTH);
        card.add(scrollPane, BorderLayout.CENTER);
        return card;
    }

    private void configureTableColumnsAndRenderers() {
        TableColumnModel cm = productsTable.getColumnModel();
        cm.getColumn(0).setPreferredWidth(48);
        cm.getColumn(0).setMaxWidth(60);
        cm.getColumn(1).setPreferredWidth(210);
        cm.getColumn(2).setPreferredWidth(115);
        cm.getColumn(3).setPreferredWidth(60);
        cm.getColumn(3).setMaxWidth(80);
        cm.getColumn(4).setPreferredWidth(95);
        cm.getColumn(5).setPreferredWidth(275);
        cm.getColumn(6).setPreferredWidth(110);
        cm.getColumn(7).setPreferredWidth(120);
        cm.getColumn(7).setMinWidth(116);

        DefaultTableCellRenderer standardRenderer = new DefaultTableCellRenderer() {
            private Color cellBg = new Color(15, 23, 42, 95);
            { setOpaque(false); }

            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));

                if (isSelected) {
                    cellBg = new Color(37, 99, 235, 110);
                    c.setForeground(Color.WHITE);
                } else if (row == hoveredRow) {
                    cellBg = new Color(30, 41, 59, 155);
                    c.setForeground(TEXT_LIGHT);
                } else {
                    cellBg = row % 2 == 0 ? new Color(15, 23, 42, 105) : new Color(15, 23, 42, 65);
                    c.setForeground(TEXT_SILVER);
                }

                if (column == 1 || column == 6) {
                    setFont(UITheme.font(Font.BOLD, 13));
                    if (!isSelected) c.setForeground(TEXT_LIGHT);
                } else if (column == 0 || column == 5) {
                    setFont(UITheme.font(Font.PLAIN, 12));
                    if (!isSelected) c.setForeground(TEXT_SLATE);
                } else {
                    setFont(UITheme.font(Font.PLAIN, 13));
                }

                if (column == 0 || column == 3 || column == 4 || column == 6) {
                    setHorizontalAlignment(SwingConstants.RIGHT);
                } else {
                    setHorizontalAlignment(SwingConstants.LEFT);
                }
                return c;
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(cellBg);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };

        StatusPillRenderer pillRenderer = new StatusPillRenderer();
        for (int i = 0; i < productsTable.getColumnCount(); i++) {
            cm.getColumn(i).setCellRenderer(i == 7 ? pillRenderer : standardRenderer);
        }
    }

    private class StatusPillRenderer extends JPanel implements javax.swing.table.TableCellRenderer {
        private String status = "";
        private Color rowBg = new Color(15, 23, 42, 95);
        private Color pillBg = new Color(16, 185, 129, 38);
        private Color pillFg = new Color(110, 231, 183);
        private Color dotColor = new Color(52, 211, 153);

        StatusPillRenderer() {
            setOpaque(false);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            status = value != null ? value.toString() : "";
            if (isSelected) {
                rowBg = new Color(37, 99, 235, 110);
            } else if (row == hoveredRow) {
                rowBg = new Color(30, 41, 59, 155);
            } else {
                rowBg = row % 2 == 0 ? new Color(15, 23, 42, 105) : new Color(15, 23, 42, 65);
            }

            if ("In Stock".equals(status)) {
                pillBg = new Color(16, 185, 129, 44);
                pillFg = new Color(110, 231, 183);
                dotColor = new Color(52, 211, 153);
            } else if ("Low Stock".equals(status)) {
                pillBg = new Color(245, 158, 11, 46);
                pillFg = new Color(253, 224, 71);
                dotColor = new Color(251, 191, 36);
            } else if ("Critical".equals(status)) {
                pillBg = new Color(249, 115, 22, 48);
                pillFg = new Color(253, 186, 116);
                dotColor = new Color(251, 146, 60);
            } else {
                pillBg = new Color(239, 68, 68, 48);
                pillFg = new Color(252, 165, 165);
                dotColor = new Color(248, 113, 113);
            }
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(rowBg);
            g2.fillRect(0, 0, getWidth(), getHeight());

            g2.setFont(UITheme.font(Font.BOLD, 11));
            FontMetrics fm = g2.getFontMetrics();
            int pillW = Math.min(getWidth() - 12, fm.stringWidth(status) + 24);
            int pillH = 22;
            int px = (getWidth() - pillW) / 2;
            int py = (getHeight() - pillH) / 2;

            g2.setColor(pillBg);
            g2.fill(new RoundRectangle2D.Double(px, py, pillW, pillH, 12, 12));

            g2.setColor(dotColor);
            g2.fillOval(px + 8, py + 8, 6, 6);

            g2.setColor(pillFg);
            int textY = py + ((pillH - fm.getHeight()) / 2) + fm.getAscent();
            g2.drawString(status, px + 18, textY);

            g2.dispose();
        }
    }

    private void switchView(String view) {
        activeView = view;
        navOverviewBtn.setActive("overview".equals(view));
        navInventoryBtn.setActive("inventory".equals(view));
        navAlertsBtn.setActive("alerts".equals(view));
        navAnalyticsBtn.setActive("analytics".equals(view));

        if ("overview".equals(view)) {
            pageTitleLabel.setText("Overview");
            pageSubLabel.setText("Inventory valuation, stock health, and product catalog");
            kpiRowPanel.setVisible(true);
            chartsRowPanel.setVisible(true);
            tableCardPanel.setVisible(true);
        } else if ("inventory".equals(view)) {
            pageTitleLabel.setText("Inventory");
            pageSubLabel.setText("Catalog management, search, and CSV export");
            kpiRowPanel.setVisible(false);
            chartsRowPanel.setVisible(false);
            tableCardPanel.setVisible(true);
        } else if ("alerts".equals(view)) {
            pageTitleLabel.setText("Low Stock");
            pageSubLabel.setText("Items below reorder threshold (< 10 units)");
            kpiRowPanel.setVisible(true);
            chartsRowPanel.setVisible(false);
            tableCardPanel.setVisible(true);
        } else if ("analytics".equals(view)) {
            pageTitleLabel.setText("Analytics");
            pageSubLabel.setText("Category valuation breakdown and stock distribution");
            kpiRowPanel.setVisible(true);
            chartsRowPanel.setVisible(true);
            tableCardPanel.setVisible(false);
        }

        applyClientFilter();
        revalidate();
        repaint();
    }

    private void loadCategories() {
        String previous = (String) categoryCombo.getSelectedItem();
        var listeners = categoryCombo.getActionListeners();
        for (var l : listeners) categoryCombo.removeActionListener(l);

        categoryCombo.removeAllItems();
        for (String cat : ProductDAO.getAllCategories()) {
            categoryCombo.addItem(cat);
        }
        if (previous != null) {
            categoryCombo.setSelectedItem(previous);
        }
        if (categoryCombo.getSelectedIndex() == -1 && categoryCombo.getItemCount() > 0) {
            categoryCombo.setSelectedIndex(0);
        }
        for (var l : listeners) categoryCombo.addActionListener(l);
    }

    private void loadProducts() {
        new SwingWorker<List<Product>, Void>() {
            @Override
            protected List<Product> doInBackground() {
                return ProductDAO.getAllProducts();
            }

            @Override
            protected void done() {
                try {
                    allCachedProducts = get();
                    loadCategories();
                    updateModeBadge();
                    applyClientFilter();
                    categoryChart.updateData(allCachedProducts);
                    healthChart.updateData(allCachedProducts);
                } catch (Exception e) {
                    showToast("Error loading inventory: " + e.getMessage(), false);
                }
            }
        }.execute();
    }

    private void updateModeBadge() {
        if (ProductDAO.isDemoMode()) {
            modeBadgeLabel.setText("Local SQL Mode");
            modeBadgeLabel.setBackground(new Color(37, 99, 235, 36));
            modeBadgeLabel.setForeground(new Color(147, 197, 253));
        } else {
            modeBadgeLabel.setText("MySQL Connected");
            modeBadgeLabel.setBackground(new Color(16, 185, 129, 32));
            modeBadgeLabel.setForeground(new Color(52, 211, 153));
        }
    }

    private void applyClientFilter() {
        String searchText = searchField.getText().trim().toLowerCase();
        String selectedCategory = (String) categoryCombo.getSelectedItem();
        String selectedStatus = (String) statusCombo.getSelectedItem();

        List<Product> filtered = new ArrayList<>();
        for (Product p : allCachedProducts) {
            if ("alerts".equals(activeView) && p.getQuantity() >= 10) {
                continue;
            }
            boolean matchesSearch = searchText.isEmpty()
                    || p.getName().toLowerCase().contains(searchText)
                    || p.toStringId().contains(searchText)
                    || (p.getDescription() != null && p.getDescription().toLowerCase().contains(searchText));

            boolean matchesCategory = selectedCategory == null
                    || "All Categories".equals(selectedCategory)
                    || selectedCategory.equals(p.getCategory());

            boolean matchesStatus = selectedStatus == null
                    || "All Statuses".equals(selectedStatus)
                    || selectedStatus.equals(p.getStatus());

            if (matchesSearch && matchesCategory && matchesStatus) {
                filtered.add(p);
            }
        }

        tableModel.setRowCount(0);
        for (Product p : filtered) {
            tableModel.addRow(p.toTableRow());
        }

        updateKpiMetrics(allCachedProducts);
    }

    private void updateKpiMetrics(List<Product> products) {
        int units = 0;
        double value = 0.0;
        int alerts = 0;
        int outOfStock = 0;
        int critical = 0;

        for (Product p : products) {
            units += p.getQuantity();
            value += p.getTotalValue();
            if (p.getQuantity() <= 0) {
                outOfStock++;
                alerts++;
            } else if (p.getQuantity() < 5) {
                critical++;
                alerts++;
            } else if (p.getQuantity() < 10) {
                alerts++;
            }
        }

        navAlertsBtn.setBadgeCount(alerts);

        int categoriesCount = Math.max(0, categoryCombo.getItemCount() - 1);
        totalSkusSubLabel.setText(categoriesCount + " active categories");
        totalUnitsSubLabel.setText(String.format("%.1f avg units / SKU", products.isEmpty() ? 0.0 : (double) units / products.size()));
        totalValueSubLabel.setText(String.format("$%,.2f avg unit price", units == 0 ? 0.0 : value / units));
        lowStockSubLabel.setText(critical + " critical · " + outOfStock + " out of stock");

        targetSkus = products.size();
        targetUnits = units;
        targetValue = value;
        targetAlerts = alerts;

        if (kpiTimer != null && kpiTimer.isRunning()) {
            kpiTimer.stop();
        }
        kpiAnimProgress = 0f;
        kpiTimer = new Timer(16, e -> {
            kpiAnimProgress = Math.min(1f, kpiAnimProgress + 0.08f);
            float eased = 1f - (float) Math.pow(1f - kpiAnimProgress, 3);
            totalSkusLabel.setText(String.valueOf(Math.round(targetSkus * eased)));
            totalUnitsLabel.setText(String.format("%,d", Math.round(targetUnits * eased)));
            totalValueLabel.setText(String.format("$%,.2f", targetValue * eased));
            lowStockCountLabel.setText(String.valueOf(Math.round(targetAlerts * eased)));
            if (kpiAnimProgress >= 1f) {
                ((Timer) e.getSource()).stop();
            }
        });
        kpiTimer.start();
    }

    public void finishAnimationsNow() {
        if (kpiTimer != null) kpiTimer.stop();
        kpiAnimProgress = 1f;
        totalSkusLabel.setText(String.valueOf(targetSkus));
        totalUnitsLabel.setText(String.format("%,d", targetUnits));
        totalValueLabel.setText(String.format("$%,.2f", targetValue));
        lowStockCountLabel.setText(String.valueOf(targetAlerts));
        categoryChart.finishAnimationNow();
        healthChart.finishAnimationNow();
        repaint();
    }

    private void showToast(String message, boolean success) {
        toastLabel.setText((success ? "✓  " : "!  ") + message);
        toastPanel.setBorderColor(success ? UITheme.EMERALD : UITheme.ROSE);
        toastPanel.setVisible(true);
        getContentPane().doLayout();
        toastPanel.repaint();

        if (toastHideTimer != null && toastHideTimer.isRunning()) {
            toastHideTimer.stop();
        }
        toastHideTimer = new Timer(3200, e -> toastPanel.setVisible(false));
        toastHideTimer.setRepeats(false);
        toastHideTimer.start();
    }

    private void showAddDialog() {
        AddEditProductDialog dialog = new AddEditProductDialog(this, null);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            loadProducts();
            showToast("Product added to catalog.", true);
        }
    }

    private void showEditDialog() {
        int row = productsTable.getSelectedRow();
        if (row == -1) {
            showToast("Select a product row first to edit.", false);
            return;
        }
        int id = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
        Product product = ProductDAO.getProductById(id);
        if (product == null) {
            showToast("Could not load selected product.", false);
            return;
        }
        AddEditProductDialog dialog = new AddEditProductDialog(this, product);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            loadProducts();
            showToast("Product #" + id + " updated.", true);
        }
    }

    private void deleteSelectedProduct() {
        int row = productsTable.getSelectedRow();
        if (row == -1) {
            showToast("Select a product row first to delete.", false);
            return;
        }

        int id = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
        String name = tableModel.getValueAt(row, 1).toString();

        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete \"" + name + "\" (ID #" + id + ")?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            if (ProductDAO.deleteProduct(id)) {
                loadProducts();
                showToast("Deleted \"" + name + "\".", true);
            } else {
                showToast("Failed to delete product.", false);
            }
        }
    }

    private void exportTableToCsv() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Export Inventory to CSV");
        chooser.setSelectedFile(new File("stockflow_inventory.csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();
        try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
            for (int c = 0; c < tableModel.getColumnCount(); c++) {
                pw.print(escapeCsv(tableModel.getColumnName(c)));
                if (c < tableModel.getColumnCount() - 1) pw.print(",");
            }
            pw.println();

            for (int r = 0; r < tableModel.getRowCount(); r++) {
                for (int c = 0; c < tableModel.getColumnCount(); c++) {
                    Object val = tableModel.getValueAt(r, c);
                    pw.print(escapeCsv(val != null ? val.toString() : ""));
                    if (c < tableModel.getColumnCount() - 1) pw.print(",");
                }
                pw.println();
            }
            showToast("Exported " + tableModel.getRowCount() + " rows to CSV.", true);
        } catch (Exception ex) {
            showToast("Export failed: " + ex.getMessage(), false);
        }
    }

    private String escapeCsv(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    @Override
    public void dispose() {
        if (workspace3D != null) workspace3D.stopAnimation();
        if (kpiTimer != null) kpiTimer.stop();
        if (toastHideTimer != null) toastHideTimer.stop();
        super.dispose();
    }
}
