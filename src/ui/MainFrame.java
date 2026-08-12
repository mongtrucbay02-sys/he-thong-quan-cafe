package ui;

import java.awt.*;
import java.awt.event.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import model.Shift;
import model.Staff;

public class MainFrame extends JFrame {

    private Staff       currentStaff;
    private JPanel      contentArea;
    private CardLayout  cardLayout;
    private JLabel      lblClock;
    private JButton     activeNavBtn;

    // Panels (lazy-loaded)
    private DashboardPanel   dashboardPanel;
    private OrderPanel       orderPanel;
    private MenuPanel        menuPanel;
    private StaffPanel       staffPanel;
    private InventoryPanel   inventoryPanel;
    private FinancePanel     financePanel;
    private ReportPanel      reportPanel;
    private TablePanel       tablePanel;

    public MainFrame(Staff staff) {
        this.currentStaff = staff;
        setTitle("QuanCafe Manager v2.0  ☕");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1280, 780);
        setMinimumSize(new Dimension(1100, 660));
        setLocationRelativeTo(null);
        buildUI();
        startClock();
    }

    private void buildUI() {
        setLayout(new BorderLayout());
        add(buildSidebar(), BorderLayout.WEST);
        add(buildMain(),    BorderLayout.CENTER);
    }

    // ── SIDEBAR ──────────────────────────────────────────────────────
    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(UITheme.SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(220, 0));

        // ================= LOGO =================
        JPanel logoPanel = new JPanel(new BorderLayout());
        logoPanel.setBackground(new Color(20, 27, 42));
        logoPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel logoIcon = new JLabel("☕", SwingConstants.CENTER);
        logoIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 30));

        JLabel logoText = new JLabel("QuanCafe", SwingConstants.CENTER);
        logoText.setFont(new Font("Segoe UI", Font.BOLD, 18));
        logoText.setForeground(Color.WHITE);

        JLabel logoSub = new JLabel("Manager v2.0", SwingConstants.CENTER);
        logoSub.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        logoSub.setForeground(new Color(150,170,200));

        JPanel logoBox = new JPanel();
        logoBox.setOpaque(false);
        logoBox.setLayout(new BoxLayout(logoBox, BoxLayout.Y_AXIS));

        logoIcon.setAlignmentX(CENTER_ALIGNMENT);
        logoText.setAlignmentX(CENTER_ALIGNMENT);
        logoSub.setAlignmentX(CENTER_ALIGNMENT);

        logoBox.add(logoIcon);
        logoBox.add(logoText);
        logoBox.add(logoSub);

        logoPanel.add(logoBox, BorderLayout.CENTER);

        // ================= NAV =================
        JPanel nav = new JPanel();
        nav.setBackground(UITheme.SIDEBAR_BG);
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        nav.setBorder(new EmptyBorder(8, 0, 8, 0));

        navSection(nav, "CHÍNH");
        JButton btnDash  = navBtn(nav, "", "Dashboard", "DASHBOARD");
        JButton btnOrder = navBtn(nav, "", "Bán hàng & Order", "ORDER");
        JButton btnTable = navBtn(nav, "", "Quản lý bàn", "TABLE");

        // Các chức năng quản trị chỉ hiển thị cho tài khoản Quản lý.
        if (currentStaff.getRole() == Staff.Role.QUAN_LY) {
            navSection(nav, "QUẢN LÝ");
            navBtn(nav, "", "Thực đơn", "MENU");
            navBtn(nav, "", "Nhân sự & Ca", "STAFF");
            navBtn(nav, "", "Kho nguyên liệu", "INVENTORY");

            navSection(nav, "TÀI CHÍNH");
            navBtn(nav, "", "Thu chi", "FINANCE");
            navBtn(nav, "", "Báo cáo", "REPORT");
        }

        // ================= USER PANEL =================
        JPanel userPanel = new JPanel(new BorderLayout(10, 0));
        userPanel.setBackground(new Color(20, 27, 42));
        userPanel.setBorder(new EmptyBorder(14, 16, 14, 16));
        userPanel.setPreferredSize(new Dimension(220, 70)); // giữ chiều cao cố định

        JPanel userInfo = new JPanel();
        userInfo.setLayout(new BoxLayout(userInfo, BoxLayout.Y_AXIS));
        userInfo.setOpaque(false);

        JLabel uName = new JLabel(currentStaff.getName());
        uName.setFont(new Font("Segoe UI", Font.BOLD, 12));
        uName.setForeground(Color.WHITE);

        JLabel uRole = new JLabel(currentStaff.getRoleDisplay());
        uRole.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        uRole.setForeground(new Color(150, 170, 200));

        userInfo.add(uName);
        userInfo.add(uRole);

        JButton btnLogout = new JButton("Đăng xuất");
        btnLogout.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnLogout.setForeground(new Color(200,200,200));
        btnLogout.setBackground(new Color(20,27,42));
        btnLogout.setBorderPainted(false);
        btnLogout.setFocusPainted(false);
        btnLogout.setContentAreaFilled(false);
        btnLogout.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        btnLogout.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btnLogout.setForeground(Color.WHITE);
            }
            public void mouseExited(MouseEvent e) {
                btnLogout.setForeground(new Color(200,200,200));
            }
        });

        btnLogout.addActionListener(e -> logout());

        userPanel.add(userInfo, BorderLayout.CENTER);
        userPanel.add(btnLogout, BorderLayout.EAST);

        // ================= SCROLL NAV =================
        JScrollPane scroll = new JScrollPane(nav);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        // ================= ADD =================
        sidebar.add(logoPanel, BorderLayout.NORTH);
        sidebar.add(scroll, BorderLayout.CENTER);
        sidebar.add(userPanel, BorderLayout.SOUTH);

        // Default active
        setActive(btnDash);

        return sidebar;
    }
    private void navSection(JPanel nav, String title) {
        JLabel lbl = new JLabel(title);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lbl.setForeground(new Color(90,110,140));
        lbl.setBorder(new EmptyBorder(14, 20, 4, 20));
        lbl.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        nav.add(lbl);
    }

    private JButton navBtn(JPanel nav, String icon, String label, String card) {
        JButton btn = new JButton(icon + "  " + label) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getBackground() == UITheme.SIDEBAR_ACTIVE) {
                    g2.setColor(UITheme.SIDEBAR_ACTIVE);
                    g2.fillRoundRect(8, 2, getWidth()-16, getHeight()-4, 8, 8);
                } else if (getModel().isRollover()) {
                    g2.setColor(UITheme.SIDEBAR_HOVER);
                    g2.fillRoundRect(8, 2, getWidth()-16, getHeight()-4, 8, 8);
                }
                super.paintComponent(g);
            }
        };
        btn.setFont(UITheme.FONT_SIDEBAR);
        btn.setForeground(new Color(180, 195, 215));
        btn.setBackground(UITheme.SIDEBAR_BG);
        btn.setBorderPainted(false); btn.setFocusPainted(false); btn.setContentAreaFilled(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(new EmptyBorder(10, 20, 10, 20));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setOpaque(false);

        btn.addActionListener(e -> {
            setActive(btn);
            showPanel(card);
        });
        nav.add(btn);
        return btn;
    }

    private void setActive(JButton btn) {
        if (activeNavBtn != null) {
            activeNavBtn.setBackground(UITheme.SIDEBAR_BG);
            activeNavBtn.setForeground(new Color(180, 195, 215));
        }
        activeNavBtn = btn;
        btn.setBackground(UITheme.SIDEBAR_ACTIVE);
        btn.setForeground(Color.WHITE);
    }

    // ── MAIN CONTENT ─────────────────────────────────────────────────
    private JPanel buildMain() {
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(UITheme.CONTENT_BG);

        // Top bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(UITheme.HEADER_BG);
        topBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0,0,1,0, UITheme.BORDER_COLOR),
                new EmptyBorder(0, 24, 0, 24)));
        topBar.setPreferredSize(new Dimension(0, 56));

        Shift cur = Shift.getCurrentShift();
        JLabel lblShift = new JLabel("  " + cur.getName() + "  (" + cur.getTimeRange() + ")");
        lblShift.setFont(UITheme.FONT_SMALL);
        lblShift.setForeground(UITheme.TEXT_SECONDARY);

        lblClock = new JLabel();
        lblClock.setFont(UITheme.FONT_BOLD);
        lblClock.setForeground(UITheme.TEXT_PRIMARY);

        JPanel topRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 0));
        topRight.setOpaque(false);
        topRight.add(lblShift);
        topRight.add(lblClock);

        topBar.add(topRight, BorderLayout.EAST);

        // Card content
        cardLayout  = new CardLayout();
        contentArea = new JPanel(cardLayout);
        contentArea.setBackground(UITheme.CONTENT_BG);

        dashboardPanel  = new DashboardPanel(currentStaff);
        orderPanel      = new OrderPanel(currentStaff);
        menuPanel       = new MenuPanel();
        staffPanel      = new StaffPanel(currentStaff);
        inventoryPanel  = new InventoryPanel(currentStaff);
        financePanel    = new FinancePanel(currentStaff);
        reportPanel     = new ReportPanel();
        tablePanel      = new TablePanel();

        contentArea.add(dashboardPanel,  "DASHBOARD");
        contentArea.add(orderPanel,      "ORDER");
        contentArea.add(menuPanel,       "MENU");
        contentArea.add(staffPanel,      "STAFF");
        contentArea.add(inventoryPanel,  "INVENTORY");
        contentArea.add(financePanel,    "FINANCE");
        contentArea.add(reportPanel,     "REPORT");
        contentArea.add(tablePanel,      "TABLE");

        main.add(topBar,     BorderLayout.NORTH);
        main.add(contentArea, BorderLayout.CENTER);
        return main;
    }

    private void showPanel(String name) {
        boolean managerOnly = name.equals("MENU")
                || name.equals("STAFF")
                || name.equals("INVENTORY")
                || name.equals("FINANCE")
                || name.equals("REPORT");

        // Không chỉ ẩn menu: chặn luôn truy cập trái quyền tại điểm điều hướng.
        if (managerOnly && currentStaff.getRole() != Staff.Role.QUAN_LY) {
            JOptionPane.showMessageDialog(
                    this,
                    "Bạn không có quyền truy cập chức năng này!",
                    "Từ chối truy cập",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        cardLayout.show(contentArea, name);
        // Refresh data when switching panels
        switch (name) {
            case "DASHBOARD":  dashboardPanel.refresh();  break;
            case "ORDER":      orderPanel.refresh();      break;
            case "MENU":       menuPanel.refresh();       break;
            case "STAFF":      staffPanel.refresh();      break;
            case "INVENTORY":  inventoryPanel.refresh();  break;
            case "FINANCE":    financePanel.refresh();    break;
            case "REPORT":     reportPanel.refresh();     break;
            case "TABLE":      tablePanel.refresh();      break;
        }
    }

    private void startClock() {
        Timer t = new Timer(1000, e -> {
            lblClock.setText(LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("HH:mm:ss  dd/MM/yyyy")));
        });
        t.start();
    }

    private void logout() {
        int r = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc muốn đăng xuất?", "Đăng xuất",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (r == JOptionPane.YES_OPTION) {
            dispose();
            SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
        }
    }
}