package ui;

import model.*;
import dao.OrderDAO;
import dao.MenuItemDAO;
import dao.TableDAO;
import dao.FinanceTransactionDAO;
import dao.RecipeDAO;
import dao.IngredientDAO;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.stream.Collectors;

public class OrderPanel extends JPanel {

    private final Staff staff;
    private final OrderDAO orderDAO = new OrderDAO();
    private final TableDAO tableDAO = new TableDAO();
    private final MenuItemDAO menuItemDAO = new MenuItemDAO();
    private final FinanceTransactionDAO financeDAO = new FinanceTransactionDAO();
    private final RecipeDAO recipeDAO = new RecipeDAO();
    private final IngredientDAO ingredientDAO = new IngredientDAO();

    private DefaultTableModel tableModel;
    private JTable dataTable;
    private JLabel lblStats;

    public OrderPanel(Staff staff) {
        this.staff = staff;
        setLayout(new BorderLayout());
        setBackground(UITheme.CONTENT_BG);
        build();
    }

    private void build() {
        JPanel header = buildHeader();
        add(header, BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 0));
        content.setBackground(UITheme.CONTENT_BG);
        content.setBorder(new EmptyBorder(0, 24, 24, 24));

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        toolbar.setBackground(UITheme.CONTENT_BG);

        JButton btnNew = UITheme.primaryButton("+ Tạo Order");
        JButton btnAdd = UITheme.successButton("Thêm món");
        JButton btnPay = UITheme.infoButton("Thanh toán");
        JButton btnCancel = UITheme.dangerButton("Hủy order");
        JButton btnRefresh = UITheme.outlineButton("Làm mới");

        lblStats = UITheme.secondaryLabel("");

        toolbar.add(btnNew);
        toolbar.add(btnAdd);
        toolbar.add(btnPay);
        toolbar.add(btnCancel);
        toolbar.add(Box.createHorizontalStrut(8));
        toolbar.add(btnRefresh);

        String[] cols = {"Mã ĐH", "Bàn", "Ca", "Thời gian", "Nhân viên", "Số món", "Tổng tiền", "Trạng thái", "PT Thanh toán"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        dataTable = new JTable(tableModel);
        UITheme.styleTable(dataTable);
        dataTable.getColumnModel().getColumn(0).setPreferredWidth(80);
        dataTable.getColumnModel().getColumn(1).setPreferredWidth(60);
        dataTable.getColumnModel().getColumn(3).setPreferredWidth(130);
        dataTable.getColumnModel().getColumn(6).setPreferredWidth(110);
        dataTable.getColumnModel().getColumn(7).setPreferredWidth(120);

        JScrollPane sp = new JScrollPane(dataTable);
        sp.setBorder(new javax.swing.border.LineBorder(UITheme.BORDER_COLOR, 1));
        sp.getViewport().setBackground(Color.WHITE);

        JPanel statsBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statsBar.setBackground(UITheme.CARD_BG);
        statsBar.setBorder(new EmptyBorder(8, 12, 8, 12));
        statsBar.add(lblStats);

        JPanel tableCard = new JPanel(new BorderLayout());
        tableCard.setBackground(UITheme.CARD_BG);
        tableCard.add(sp, BorderLayout.CENTER);
        tableCard.add(statsBar, BorderLayout.SOUTH);

        content.add(toolbar, BorderLayout.NORTH);
        content.add(tableCard, BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);

        btnNew.addActionListener(e -> showCreateOrderDialog());
        btnAdd.addActionListener(e -> showAddItemDialog());
        btnPay.addActionListener(e -> showCheckoutDialog());
        btnCancel.addActionListener(e -> cancelOrder());
        btnRefresh.addActionListener(e -> refresh());
        dataTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) showOrderDetail();
            }
        });
    }

    private JPanel buildHeader() {
        JPanel h = new JPanel(new BorderLayout());
        h.setBackground(UITheme.HEADER_BG);
        h.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER_COLOR),
                new EmptyBorder(16, 24, 16, 24)));
        JLabel title = UITheme.titleLabel("Bán hàng & Order");
        JLabel sub = UITheme.secondaryLabel("Quản lý đơn hàng và thanh toán");
        JPanel left = new JPanel(new GridLayout(2, 1, 0, 2));
        left.setOpaque(false);
        left.add(title);
        left.add(sub);
        h.add(left, BorderLayout.WEST);
        return h;
    }

    public void refresh() {
        tableModel.setRowCount(0);
        List<Order> orders = orderDAO.getAllOrders();
        for (Order o : orders) {
            String statusColor = o.getStatus() == Order.Status.DANG_PHUC_VU ? "" :
                    o.getStatus() == Order.Status.DA_THANH_TOAN ? "" : "";
            tableModel.addRow(new Object[]{
                    o.getOrderId(), "Bàn " + o.getTableNumber(), o.getShift().getName(),
                    o.getCreatedAtFormatted(), o.getStaffName(),
                    o.getItems().size() + " món",
                    String.format("%,.0fd", o.getTotal()),
                    statusColor + o.getStatusDisplay(),
                    o.getPaymentMethod().isEmpty() ? "-" : o.getPaymentMethod()
            });
        }
        long active = orders.stream().filter(o -> o.getStatus() == Order.Status.DANG_PHUC_VU).count();
        long paid = orders.stream().filter(o -> o.getStatus() == Order.Status.DA_THANH_TOAN).count();
        double rev = orders.stream().filter(o -> o.getStatus() == Order.Status.DA_THANH_TOAN).mapToDouble(Order::getTotal).sum();
        lblStats.setText("Tổng: " + orders.size() + "đơn  |  Đang PV: " + active +
                "  |  Đã TT: " + paid + "  |  Doanh thu: " + String.format("%,.0fd", rev));
    }

    private void showCreateOrderDialog() {
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Tạo Order Mới", true);
        dlg.setSize(520, 480);
        dlg.setLocationRelativeTo(this);
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(20, 24, 20, 24));
        p.setBackground(Color.WHITE);

        // Chọn bàn trống (và chưa có order active)
        List<Table> allTables = tableDAO.getAllTables();
        List<Table> freeTables = allTables.stream()
                .filter(t -> t.getStatus() != Table.Status.CO_KHACH)
                .filter(t -> orderDAO.getActiveOrderByTable(t.getTableNumber()) == null) // ⭐ Fix bug 1
                .collect(Collectors.toList());
        if (freeTables.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Không có bàn trống hoặc bàn đang có order chưa thanh toán!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            dlg.dispose();
            return;
        }
        String[] tableOpts = freeTables.stream().map(t -> "Bàn " + t.getTableNumber() + " (" + t.getCapacity() + " chỗ) - " + t.getStatusDisplay())
                .toArray(String[]::new);
        JComboBox<String> cbTable = UITheme.styledCombo(tableOpts);
        cbTable.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        // Thực đơn ca hiện tại
        Shift curShift = Shift.getCurrentShift();
        List<model.MenuItem> items = menuItemDAO.getAllMenuItems().stream()
                .filter(m -> m.isAvailable() && m.isAvailableInShift(curShift))
                .collect(Collectors.toList());

        DefaultTableModel menuModel = new DefaultTableModel(new String[]{"Mã", "Tên món", "Danh mục", "Giá", "Ca"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        for (model.MenuItem m : items) {
            menuModel.addRow(new Object[]{m.getId(), m.getName(), m.getCategory(),
                    String.format("%,.0fd", m.getPrice()), m.getShiftDisplay()});
        }
        JTable menuTable = new JTable(menuModel);
        UITheme.styleTable(menuTable);

        // Input row
        JPanel inputRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        inputRow.setBackground(Color.WHITE);
        JTextField tfId = UITheme.styledField(8);
        tfId.setPreferredSize(new Dimension(80, 32));
        JTextField tfQty = UITheme.styledField(4);
        tfQty.setText("1");
        tfQty.setPreferredSize(new Dimension(50, 32));
        JTextField tfNote = UITheme.styledField(14);
        tfNote.setPreferredSize(new Dimension(150, 32));
        JButton btnAdd = UITheme.successButton("Thêm");

        inputRow.add(new JLabel("Mã:"));
        inputRow.add(tfId);
        inputRow.add(new JLabel("SL:"));
        inputRow.add(tfQty);
        inputRow.add(new JLabel("Ghi chú:"));
        inputRow.add(tfNote);
        inputRow.add(btnAdd);

        // Order items list
        DefaultTableModel orderModel = new DefaultTableModel(new String[]{"Mã", "Tên món", "SL", "Đơn giá", "Thành tiền", "Ghi chú"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable orderTable = new JTable(orderModel);
        UITheme.styleTable(orderTable);
        orderTable.setRowHeight(28);

        JLabel lblTotal = UITheme.headerLabel("Tổng: 0đ");

        Order[] tempOrder = {new Order(0, staff.getId(), curShift)}; // ⭐ dùng staff.getId() thay vì getName()

        btnAdd.addActionListener(e -> {
            String id = tfId.getText().trim().toUpperCase();
            model.MenuItem m = menuItemDAO.getMenuItemById(id);
            if (m == null) {
                JOptionPane.showMessageDialog(dlg, "Không tìm thấy mã: " + id);
                return;
            }
            int qty;
            try {
                qty = Integer.parseInt(tfQty.getText().trim());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dlg, "Số lượng không hợp lệ!");
                return;
            }
            tempOrder[0].addItem(new OrderItem(m, qty, tfNote.getText().trim()));
            orderModel.setRowCount(0);
            for (OrderItem oi : tempOrder[0].getItems()) {
                orderModel.addRow(new Object[]{oi.getMenuItem().getId(), oi.getMenuItem().getName(),
                        oi.getQuantity(), String.format("%,.0fd", oi.getMenuItem().getPrice()),
                        String.format("%,.0fd", oi.getSubtotal()), oi.getNote()});
            }
            lblTotal.setText("Tổng: " + String.format("%,.0fd", tempOrder[0].getTotal()));
            tfId.setText("");
            tfQty.setText("1");
            tfNote.setText("");
        });

        menuTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int r = menuTable.getSelectedRow();
                if (r >= 0) tfId.setText((String) menuModel.getValueAt(r, 0));
            }
        });

        p.add(label("Chọn bàn:"));
        p.add(cbTable);
        p.add(Box.createVerticalStrut(10));
        p.add(label("Thực đơn " + curShift.getName() + ":"));
        JScrollPane menuScroll = new JScrollPane(menuTable);
        menuScroll.setPreferredSize(new Dimension(0, 140));
        menuScroll.setBorder(new javax.swing.border.LineBorder(UITheme.BORDER_COLOR, 1));
        p.add(menuScroll);
        p.add(Box.createVerticalStrut(6));
        p.add(inputRow);
        p.add(Box.createVerticalStrut(6));
        p.add(label("Các món đã chọn:"));
        JScrollPane orderScroll = new JScrollPane(orderTable);
        orderScroll.setPreferredSize(new Dimension(0, 100));
        orderScroll.setBorder(new javax.swing.border.LineBorder(UITheme.BORDER_COLOR, 1));
        p.add(orderScroll);
        p.add(Box.createVerticalStrut(8));
        p.add(lblTotal);
        p.add(Box.createVerticalStrut(12));

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnRow.setBackground(Color.WHITE);
        JButton btnOk = UITheme.primaryButton("Tạo Order");
        JButton btnX = UITheme.outlineButton("Hủy");
        btnRow.add(btnX);
        btnRow.add(btnOk);
        p.add(btnRow);

        btnOk.addActionListener(e -> {
            if (tempOrder[0].getItems().isEmpty()) {
                JOptionPane.showMessageDialog(dlg, "Chưa có món nào!");
                return;
            }
            int tableIdx = cbTable.getSelectedIndex();
            Table t = freeTables.get(tableIdx);
            // ⭐ Kiểm tra lại lần nữa tránh race condition
            if (orderDAO.getActiveOrderByTable(t.getTableNumber()) != null) {
                JOptionPane.showMessageDialog(dlg, "Bàn này vừa có order khác được tạo! Vui lòng chọn lại.");
                dlg.dispose();
                return;
            }
            Order finalOrder = new Order(t.getTableNumber(), staff.getId(), curShift); // ⭐ dùng staff.getId()
            for (OrderItem oi : tempOrder[0].getItems()) finalOrder.addItem(oi);
            boolean created = orderDAO.createOrder(finalOrder);
            if (!created) {
                JOptionPane.showMessageDialog(dlg, "Lỗi khi tạo order! Kiểm tra log.");
                return;
            }
            t.setStatus(Table.Status.CO_KHACH);
            tableDAO.updateTable(t);
            JOptionPane.showMessageDialog(dlg, "Tạo order " + finalOrder.getOrderId() + " thành công!\nBàn " + t.getTableNumber());
            dlg.dispose();
            refresh();
        });
        btnX.addActionListener(e -> dlg.dispose());

        dlg.add(new JScrollPane(p));
        dlg.setVisible(true);
    }

    private void showAddItemDialog() {
        List<Order> allOrders = orderDAO.getAllOrders();
        List<Order> active = allOrders.stream()
                .filter(o -> o.getStatus() == Order.Status.DANG_PHUC_VU)
                .collect(Collectors.toList());
        if (active.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Không có order đang phục vụ!");
            return;
        }
        String[] opts = active.stream().map(o -> "[" + o.getOrderId() + "] Bàn " + o.getTableNumber() + " - " + o.getShift().getName()).toArray(String[]::new);
        String sel = (String) JOptionPane.showInputDialog(this, "Chọn order cần thêm món:", "Thêm món", JOptionPane.PLAIN_MESSAGE, null, opts, opts[0]);
        if (sel == null) return;
        Order order = active.get(java.util.Arrays.asList(opts).indexOf(sel));

        String id = JOptionPane.showInputDialog(this, "Nhập mã món:");
        if (id == null || id.trim().isEmpty()) return;
        model.MenuItem m = menuItemDAO.getMenuItemById(id.trim().toUpperCase());
        if (m == null) {
            JOptionPane.showMessageDialog(this, "Không tìm thấy món!");
            return;
        }
        String qtyStr = JOptionPane.showInputDialog(this, "Số lượng:", "1");
        if (qtyStr == null) return;
        int qty;
        try {
            qty = Integer.parseInt(qtyStr.trim());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Số lượng không hợp lệ!");
            return;
        }
        String note = JOptionPane.showInputDialog(this, "Ghi chú (ít đá,...):", "");
        order.addItem(new OrderItem(m, qty, note == null ? "" : note));
        boolean updated = orderDAO.updateOrder(order);
        if (!updated) {
            JOptionPane.showMessageDialog(this, "Lỗi khi cập nhật order!");
        } else {
            JOptionPane.showMessageDialog(this, "Đã thêm: " + m.getName() + " x" + qty);
        }
        refresh();
    }

    private void showCheckoutDialog() {
        int row = dataTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Chọn một order để thanh toán!");
            return;
        }
        String orderId = (String) tableModel.getValueAt(row, 0);
        Order order = orderDAO.getOrderById(orderId);
        if (order == null || order.getStatus() != Order.Status.DANG_PHUC_VU) {
            JOptionPane.showMessageDialog(this, "Order này không thể thanh toán!");
            return;
        }

        // Build detail
        StringBuilder sb = new StringBuilder("ORDER: ").append(order.getOrderId())
                .append("Bàn ").append(order.getTableNumber()).append("\n")
                .append("─────────────────────────────────────\n");
        for (OrderItem oi : order.getItems())
            sb.append(String.format("  %-24s x%-2d  %,9.0fd%n", oi.getMenuItem().getName(), oi.getQuantity(), oi.getSubtotal()));
        sb.append("─────────────────────────────────────\n");
        sb.append(String.format("TỔNG CỘNG: %,.0fd%n", order.getTotal()));

        String[] methods = {"Tiền mặt", "Chuyển khoản", "Thẻ ngân hàng"};
        JComboBox<String> cbMethod = UITheme.styledCombo(methods);
        JTextField tfDiscount = UITheme.styledField(5);
        tfDiscount.setText("0");

        JPanel extra = new JPanel(new GridLayout(2, 2, 8, 8));
        extra.add(new JLabel("Giảm giá (%):"));
        extra.add(tfDiscount);
        extra.add(new JLabel("Phương thức TT:"));
        extra.add(cbMethod);

        JPanel dlgPanel = new JPanel(new BorderLayout(0, 10));
        JTextArea ta = new JTextArea(sb.toString());
        ta.setEditable(false);
        ta.setFont(new Font("Monospaced", Font.PLAIN, 12));
        dlgPanel.add(new JScrollPane(ta), BorderLayout.CENTER);
        dlgPanel.add(extra, BorderLayout.SOUTH);

        int result = JOptionPane.showConfirmDialog(this, dlgPanel, "Thanh toán Order",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;

        double discount = 0;
        try {
            discount = Double.parseDouble(tfDiscount.getText().trim());
        } catch (Exception ignored) {
        }
        order.setDiscountPct(discount);
        order.setStatus(Order.Status.DA_THANH_TOAN);
        order.setPaymentMethod((String) cbMethod.getSelectedItem());
        boolean updated = orderDAO.updateOrder(order);
        if (!updated) {
            JOptionPane.showMessageDialog(this, "Lỗi cập nhật order!");
            return;
        }

        Table t = tableDAO.getTableByNumber(order.getTableNumber());
        if (t != null) {
            t.setStatus(Table.Status.TRONG);
            t.setNote("");
            tableDAO.updateTable(t);
        }

        // Deduct inventory with try-catch (bug 4)
        try {
            for (OrderItem oi : order.getItems()) {
                List<RecipeItem> recipes = recipeDAO.getRecipesByMenuItem(oi.getMenuItem().getId());
                for (RecipeItem ri : recipes) {
                    Ingredient ing = ingredientDAO.getIngredientById(ri.getIngredientId());
                    if (ing != null) {
                        ing.deductStock(ri.getQuantityNeeded() * oi.getQuantity());
                        ingredientDAO.updateIngredient(ing);
                    }
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi khi trừ nguyên liệu: " + ex.getMessage());
            // still continue to add finance transaction
        }

        // Finance record: use staff.getId() (bug 3)
        FinanceTransaction tx = new FinanceTransaction(FinanceTransaction.Type.THU,
                FinanceTransaction.Category.BAN_HANG, order.getTotal(),
                "TT " + order.getOrderId() + "Bàn " + order.getTableNumber(), staff.getId());
        tx.setRelatedOrderId(order.getOrderId());
        boolean txAdded = financeDAO.addTransaction(tx);
        if (!txAdded) {
            JOptionPane.showMessageDialog(this, "Cảnh báo: Không ghi nhận giao dịch tài chính!");
        }

        JOptionPane.showMessageDialog(this, "Thanh toán thành công!\nTổng tiền: " + String.format("%,.0fd", order.getTotal()));
        refresh();
    }

    private void cancelOrder() {
        int row = dataTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Chọn một order!");
            return;
        }
        String id = (String) tableModel.getValueAt(row, 0);
        Order o = orderDAO.getOrderById(id);
        if (o == null || o.getStatus() != Order.Status.DANG_PHUC_VU) {
            JOptionPane.showMessageDialog(this, "Chỉ hủy được order đang phục vụ!");
            return;
        }
        int r = JOptionPane.showConfirmDialog(this, "Xác nhận hủy order " + id + "?", "Hủy order", JOptionPane.YES_NO_OPTION);
        if (r == JOptionPane.YES_OPTION) {
            o.setStatus(Order.Status.HUY);
            orderDAO.updateOrder(o);
            Table t = tableDAO.getTableByNumber(o.getTableNumber());
            if (t != null) {
                t.setStatus(Table.Status.TRONG);
                t.setNote("");
                tableDAO.updateTable(t);
            }
            JOptionPane.showMessageDialog(this, "Đã hủy order " + id);
            refresh();
        }
    }

    private void showOrderDetail() {
        int row = dataTable.getSelectedRow();
        if (row < 0) return;
        String id = (String) tableModel.getValueAt(row, 0);
        Order o = orderDAO.getOrderById(id);
        if (o == null) return;
        StringBuilder sb = new StringBuilder();
        sb.append("ORDER: ").append(o.getOrderId()).append("  |  Bàn ").append(o.getTableNumber())
                .append("  |  Ca: ").append(o.getShift().getName()).append("\n")
                .append("Thời gian: ").append(o.getCreatedAtFormatted()).append("  |  NV: ").append(o.getStaffName()).append("\n")
                .append("Trạng thái: ").append(o.getStatusDisplay()).append("\n")
                .append("─────────────────────────────────────────────\n");
        for (OrderItem oi : o.getItems())
            sb.append(String.format("  %-26s x%-2d  %,10.0fd%n", oi.getMenuItem().getName(), oi.getQuantity(), oi.getSubtotal()));
        sb.append("─────────────────────────────────────────────\n");
        if (o.getDiscountPct() > 0) sb.append(String.format("Tạm tính: %,.0fd  |  Giảm: %.0f%%\n", o.getSubtotal(), o.getDiscountPct()));
        sb.append(String.format("TỔNG: %,.0fd\n", o.getTotal()));
        JTextArea ta = new JTextArea(sb.toString());
        ta.setEditable(false);
        ta.setFont(new Font("Monospaced", Font.PLAIN, 13));
        JOptionPane.showMessageDialog(this, new JScrollPane(ta), "Chi tiết Order " + id, JOptionPane.INFORMATION_MESSAGE);
    }

    private JLabel label(String s) {
        JLabel l = new JLabel(s);
        l.setFont(UITheme.FONT_BOLD);
        l.setBorder(new EmptyBorder(4, 0, 4, 0));
        return l;
    }
}