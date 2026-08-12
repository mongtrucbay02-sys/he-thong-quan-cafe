package ui;

import model.*;
import dao.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class DashboardPanel extends JPanel {

    private final Staff staff;
    private final OrderDAO orderDAO;
    private final TableDAO tableDAO;
    private final StaffDAO staffDAO;
    private final IngredientDAO ingredientDAO;

    private JPanel statsRow;
    private JPanel activeOrdersPanel;
    private JPanel lowStockPanel;

    public DashboardPanel(Staff staff) {
        this.staff = staff;
        this.orderDAO = new OrderDAO();
        this.tableDAO = new TableDAO();
        this.staffDAO = new StaffDAO();
        this.ingredientDAO = new IngredientDAO();

        setLayout(new BorderLayout());
        setBackground(UITheme.CONTENT_BG);
        build();
    }

    private void build() {
        JPanel inner = new JPanel();
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        inner.setBackground(UITheme.CONTENT_BG);
        inner.setBorder(new EmptyBorder(24, 24, 24, 24));

        // Page header
        JPanel ph = new JPanel(new BorderLayout());
        ph.setOpaque(false);
        ph.setBorder(new EmptyBorder(0, 0, 20, 0));
        JLabel title = UITheme.titleLabel("Dashboard");
        JLabel sub   = UITheme.secondaryLabel("Tổng quan hoạt động kinh doanh hôm nay");
        JPanel phLeft = new JPanel(new GridLayout(2,1,0,2));
        phLeft.setOpaque(false); phLeft.add(title); phLeft.add(sub);
        ph.add(phLeft, BorderLayout.WEST);

        // Shift badge
        Shift cur = Shift.getCurrentShift();
        JLabel shiftBadge = new JLabel("  " + cur.getName() + "  ");
        shiftBadge.setFont(UITheme.FONT_BOLD);
        shiftBadge.setForeground(Color.WHITE);
        shiftBadge.setBackground(UITheme.ACCENT);
        shiftBadge.setOpaque(true);
        shiftBadge.setBorder(new EmptyBorder(6, 12, 6, 12));
        ph.add(shiftBadge, BorderLayout.EAST);

        inner.add(ph);

        // Stats row (4 cards)
        statsRow = new JPanel(new GridLayout(1, 4, 16, 0));
        statsRow.setOpaque(false);
        statsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        inner.add(statsRow);
        inner.add(Box.createVerticalStrut(20));

        // Two columns: active orders + low stock
        JPanel cols = new JPanel(new GridLayout(1, 2, 16, 0));
        cols.setOpaque(false);

        activeOrdersPanel = new JPanel(new BorderLayout());
        activeOrdersPanel.setBackground(UITheme.CARD_BG);
        activeOrdersPanel.setBorder(new javax.swing.border.LineBorder(UITheme.BORDER_COLOR, 1, true));

        lowStockPanel = new JPanel(new BorderLayout());
        lowStockPanel.setBackground(UITheme.CARD_BG);
        lowStockPanel.setBorder(new javax.swing.border.LineBorder(UITheme.BORDER_COLOR, 1, true));

        cols.add(activeOrdersPanel);
        cols.add(lowStockPanel);
        inner.add(cols);

        add(new JScrollPane(inner) {{
            setBorder(null); getViewport().setOpaque(false);
            setBackground(UITheme.CONTENT_BG);
        }}, BorderLayout.CENTER);
    }

    public void refresh() {
        // Load dữ liệu từ SQL Server ở luồng nền để tránh khóa EDT
        // và làm đứng giao diện Swing; chỉ cập nhật UI khi có kết quả.
        new SwingWorker<Void, Void>() {
            private List<Order> orders;
            private List<Table> tables;
            private List<Staff> staffList;
            private List<Ingredient> ingredients;

            @Override
            protected Void doInBackground() {
                // Gọi DB 1 lần duy nhất cho mỗi loại dữ liệu, dùng bản nhẹ (không kèm order_items)
                orders = orderDAO.getAllOrders();
                tables = tableDAO.getAllTables();
                staffList = staffDAO.getAllStaff();
                ingredients = ingredientDAO.getAllIngredients();
                return null;
            }

            @Override
            protected void done() {
                refreshStats(orders, tables, staffList);
                refreshActiveOrders(orders);
                refreshLowStock(ingredients);
                revalidate();
                repaint();
            }
        }.execute();
    }

    private void refreshStats(List<Order> orders, List<Table> tables, List<Staff> staffList) {
        statsRow.removeAll();
        LocalDate today = LocalDate.now();

        long todayOrders = orders.stream()
                .filter(o -> o.getStatus() == Order.Status.DA_THANH_TOAN
                        && o.getCreatedAt().toLocalDate().equals(today)).count();
        double todayRevenue = orders.stream()
                .filter(o -> o.getStatus() == Order.Status.DA_THANH_TOAN
                        && o.getCreatedAt().toLocalDate().equals(today))
                .mapToDouble(Order::getTotal).sum();

        long activeTables = tables.stream()
                .filter(t -> t.getStatus() == Table.Status.CO_KHACH).count();

        long activeStaff = staffList.stream().filter(Staff::isActive).count();

        statsRow.add(UITheme.statCard("Đơn hàng hôm nay", String.valueOf(todayOrders), UITheme.INFO));
        statsRow.add(UITheme.statCard("Doanh thu hôm nay", String.format("%,.0fd", todayRevenue), UITheme.SUCCESS));
        statsRow.add(UITheme.statCard("Bàn đang phục vụ", activeTables + "/" + tables.size(), UITheme.ACCENT));
        statsRow.add(UITheme.statCard("Nhân viên hoạt động", String.valueOf(activeStaff), UITheme.WARNING));
    }

    private void refreshActiveOrders(List<Order> orders) {
        activeOrdersPanel.removeAll();
        JPanel header = sectionHeader("Đơn hàng đang phục vụ", UITheme.SUCCESS);
        activeOrdersPanel.add(header, BorderLayout.NORTH);

        List<Order> active = orders.stream()
                .filter(o -> o.getStatus() == Order.Status.DANG_PHUC_VU)
                .collect(Collectors.toList());

        String[] cols = {"Mã ĐH","Bàn","Ca","Giờ tạo","Tổng tiền","Nhân viên"};
        Object[][] data = new Object[active.size()][6];
        for (int i = 0; i < active.size(); i++) {
            Order o = active.get(i);
            data[i] = new Object[]{o.getOrderId(),"Bàn "+o.getTableNumber(),
                    o.getShift().getName(), o.getCreatedAtFormatted(),
                    String.format("%,.0fd", o.getTotal()), o.getStaffName()};
        }

        JTable table = new JTable(data, cols) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        UITheme.styleTable(table);
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(null); sp.getViewport().setBackground(Color.WHITE);
        activeOrdersPanel.add(sp, BorderLayout.CENTER);

        JLabel total = new JLabel("  " + active.size() + "đơn đang phục vụ");
        total.setFont(UITheme.FONT_SMALL); total.setForeground(UITheme.TEXT_SECONDARY);
        total.setBorder(new EmptyBorder(8,12,8,12));
        activeOrdersPanel.add(total, BorderLayout.SOUTH);
    }

    private void refreshLowStock(List<Ingredient> ingredients) {
        lowStockPanel.removeAll();
        JPanel header = sectionHeader("Cảnh báo tồn kho", UITheme.WARNING);
        lowStockPanel.add(header, BorderLayout.NORTH);

        List<Ingredient> low = ingredients.stream()
                .filter(i -> i.isLowStock() || i.isOutOfStock()).collect(Collectors.toList());

        String[] cols = {"Nguyên liệu","ĐVT","Tồn kho","Tối thiểu","Tình trạng"};
        Object[][] data = new Object[low.size()][5];
        for (int i = 0; i < low.size(); i++) {
            Ingredient ing = low.get(i);
            data[i] = new Object[]{ing.getName(), ing.getUnit(),
                    String.format("%.2f", ing.getStockQty()),
                    String.format("%.2f", ing.getMinStockQty()),
                    ing.isOutOfStock() ? "Hết kho" : "Sắp hết"};
        }

        JTable table = new JTable(data, cols) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        UITheme.styleTable(table);
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(null); sp.getViewport().setBackground(Color.WHITE);
        lowStockPanel.add(sp, BorderLayout.CENTER);

        String msg = low.isEmpty() ? "Tất cả nguyên liệu đủ hàng " : low.size() + " loại cần nhập thêm";
        JLabel lbl = new JLabel("  " + msg);
        lbl.setFont(UITheme.FONT_SMALL);
        lbl.setForeground(low.isEmpty() ? UITheme.SUCCESS : UITheme.WARNING);
        lbl.setBorder(new EmptyBorder(8,12,8,12));
        lowStockPanel.add(lbl, BorderLayout.SOUTH);
    }

    private JPanel sectionHeader(String title, Color color) {
        JPanel h = new JPanel(new BorderLayout());
        h.setBackground(UITheme.CARD_BG);
        h.setBorder(new EmptyBorder(12, 16, 12, 16));
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);
        JPanel dot = new JPanel();
        dot.setBackground(color); dot.setPreferredSize(new Dimension(10,10));
        dot.setBorder(new EmptyBorder(0,0,0,0));
        JLabel lbl = new JLabel(title);
        lbl.setFont(UITheme.FONT_HEADER);
        left.add(dot); left.add(lbl);
        h.add(left, BorderLayout.WEST);
        JSeparator sep = new JSeparator();
        sep.setForeground(UITheme.BORDER_COLOR);
        h.add(sep, BorderLayout.SOUTH);
        return h;
    }
}