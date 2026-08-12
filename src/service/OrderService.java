package service;

import model.*;
import dao.*;
import util.ConsoleHelper;

import java.util.List;
import java.util.stream.Collectors;

public class OrderService {
    private final OrderDAO orderDAO = new OrderDAO();
    private final TableDAO tableDAO = new TableDAO();
    private final MenuItemDAO menuDAO = new MenuItemDAO();
    private final MenuService msv = new MenuService();

    public void createOrder(String staffName) {
        ConsoleHelper.printHeader("TẠO ORDER MỚI");
        new TableService().showTables();
        int num = ConsoleHelper.readInt("  Chọn số bàn: ");
        Table t = tableDAO.getTableByNumber(num);
        if (t == null) {
            ConsoleHelper.printError("Không tìm thấy bàn!");
            return;
        }
        if (orderDAO.getActiveOrderByTable(num) != null) {
            ConsoleHelper.printError("Bàn đã có order! Dùng 'Thêm món vào order'.");
            return;
        }

        Shift cur = Shift.getCurrentShift();
        ConsoleHelper.printInfo("Ca hiện tại: " + cur.getName() + " (" + cur.getTimeRange() + ")");

        Order order = new Order(num, staffName, cur);
        addItemsLoop(order, cur);

        if (order.getItems().isEmpty()) {
            ConsoleHelper.printWarning("Order rỗng, không lưu.");
            return;
        }
        orderDAO.createOrder(order);
        t.setStatus(Table.Status.CO_KHACH);
        tableDAO.updateTable(t);
        printDetail(order);
        ConsoleHelper.printSuccess("Tạo order " + order.getOrderId() + " - Bàn " + num + " thành công!");
    }

    private void addItemsLoop(Order order, Shift shift) {
        msv.showMenuByShift(shift);
        System.out.println(ConsoleHelper.YELLOW + "  (Nhập mã món để thêm, 'xong' để kết thúc)" + ConsoleHelper.RESET);
        while (true) {
            String id = ConsoleHelper.readLine("  Mã món: ").toUpperCase();
            if (id.equalsIgnoreCase("XONG") || id.isEmpty()) break;
            MenuItem item = menuDAO.getMenuItemById(id);
            if (item == null) {
                ConsoleHelper.printError("Không tìm thấy: " + id);
                continue;
            }
            if (!item.isAvailable()) {
                ConsoleHelper.printWarning("Món tạm ngưng!");
                continue;
            }
            if (!item.isAvailableInShift(shift)) {
                ConsoleHelper.printWarning("[" + item.getName() + "] không phục vụ " + shift.getName() + ". Ca phục vụ: " + item.getShiftDisplay());
                if (!ConsoleHelper.confirm("  Vẫn thêm?")) continue;
            }
            int qty = ConsoleHelper.readInt("  Số lượng: ");
            if (qty <= 0) {
                ConsoleHelper.printError("Số lượng > 0!");
                continue;
            }
            String note = ConsoleHelper.readLine("  Ghi chú (ít đá, không đường...): ");
            order.addItem(new OrderItem(item, qty, note));
            ConsoleHelper.printSuccess("✓ " + item.getName() + " x" + qty + " = " + String.format("%,.0fd", item.getPrice() * qty));
        }
    }

    public void addItemToExistingOrder(String staffName) {
        ConsoleHelper.printHeader("THÊM MÓN VÀO ORDER");
        int num = ConsoleHelper.readInt("  Số bàn: ");
        Order o = orderDAO.getActiveOrderByTable(num);
        if (o == null) {
            ConsoleHelper.printError("Không có order đang phục vụ!");
            return;
        }
        printDetail(o);
        addItemsLoop(o, o.getShift());
        orderDAO.updateOrder(o);
        ConsoleHelper.printSuccess("Đã cập nhật order " + o.getOrderId());
    }

    public void removeItemFromOrder() {
        ConsoleHelper.printHeader("XÓA MÓN KHỎI ORDER");
        int num = ConsoleHelper.readInt("  Số bàn: ");
        Order o = orderDAO.getActiveOrderByTable(num);
        if (o == null) {
            ConsoleHelper.printError("Không có order!");
            return;
        }
        printDetail(o);
        String id = ConsoleHelper.readLine("  Mã món cần xóa: ").toUpperCase();
        if (o.removeItem(id)) {
            orderDAO.updateOrder(o);
            ConsoleHelper.printSuccess("Đã xóa món.");
        } else {
            ConsoleHelper.printError("Không tìm thấy món trong order.");
        }
    }

    public void viewActiveOrders() {
        ConsoleHelper.printHeader("ORDER ĐANG PHỤC VỤ");
        List<Order> allOrders = orderDAO.getAllOrders();
        List<Order> list = allOrders.stream()
                .filter(o -> o.getStatus() == Order.Status.DANG_PHUC_VU)
                .collect(Collectors.toList());
        if (list.isEmpty()) {
            ConsoleHelper.printInfo("Không có order nào.");
            return;
        }
        list.forEach(o -> System.out.println(ConsoleHelper.GREEN + "  " + o + ConsoleHelper.RESET));
    }

    public void viewAllOrders() {
        ConsoleHelper.printHeader("LỊCH SỬ ORDER");
        List<Order> allOrders = orderDAO.getAllOrders();
        if (allOrders.isEmpty()) {
            ConsoleHelper.printInfo("Chưa có order.");
            return;
        }
        for (Order o : allOrders) {
            String c = o.getStatus() == Order.Status.DANG_PHUC_VU ? ConsoleHelper.GREEN :
                    o.getStatus() == Order.Status.DA_THANH_TOAN ? ConsoleHelper.BLUE : ConsoleHelper.RED;
            System.out.println(c + "  " + o + ConsoleHelper.RESET);
        }
    }

    public void viewOrderDetail() {
        String inp = ConsoleHelper.readLine("  Mã order hoặc số bàn: ");
        Order o;
        try {
            o = orderDAO.getActiveOrderByTable(Integer.parseInt(inp));
        } catch (NumberFormatException e) {
            o = orderDAO.getOrderById(inp);
        }
        if (o == null) {
            ConsoleHelper.printError("Không tìm thấy!");
            return;
        }
        printDetail(o);
    }

    public void cancelOrder() {
        ConsoleHelper.printHeader("HỦY ORDER");
        String id = ConsoleHelper.readLine("  Mã order: ");
        Order o = orderDAO.getOrderById(id);
        if (o == null) {
            ConsoleHelper.printError("Không tìm thấy!");
            return;
        }
        if (o.getStatus() != Order.Status.DANG_PHUC_VU) {
            ConsoleHelper.printError("Chỉ hủy được order đang phục vụ!");
            return;
        }
        if (ConsoleHelper.confirm("  Hủy order " + id + "?")) {
            o.setStatus(Order.Status.HUY);
            orderDAO.updateOrder(o);
            Table t = tableDAO.getTableByNumber(o.getTableNumber());
            if (t != null) {
                t.setStatus(Table.Status.TRONG);
                t.setNote("");
                tableDAO.updateTable(t);
            }
            ConsoleHelper.printSuccess("Đã hủy order " + id);
        }
    }

    public void printDetail(Order order) {
        ConsoleHelper.printSeparator();
        System.out.printf(ConsoleHelper.BOLD + "  Order: %-8s | Bàn:%-4d | %s | NV:%-14s | %s%n" + ConsoleHelper.RESET,
                order.getOrderId(), order.getTableNumber(), order.getCreatedAtFormatted(),
                order.getStaffName(), order.getShift().getName());
        System.out.printf("  Trạng thái: %s%s%s%n", ConsoleHelper.YELLOW, order.getStatusDisplay(), ConsoleHelper.RESET);
        ConsoleHelper.printSeparator();
        if (order.getItems().isEmpty()) {
            System.out.println("  (Chưa có món)");
            return;
        }
        System.out.printf("  %-30s %-5s %13s%n", "Tên món", "SL", "Thành tiền");
        System.out.println("  " + "─".repeat(52));
        order.getItems().forEach(oi -> System.out.println(oi));
        System.out.println("  " + "─".repeat(52));
        if (order.getDiscountPct() > 0) {
            System.out.printf("  %-36s %,12.0fd%n", "Tạm tính:", order.getSubtotal());
            System.out.printf("  %-36s -%,.0fd%n", "Giảm giá " + order.getDiscountPct() + "%:",
                    order.getSubtotal() - order.getTotal());
        }
        System.out.printf(ConsoleHelper.BOLD + "  %-36s %,12.0fd%n" + ConsoleHelper.RESET, "TỔNG CỘNG:", order.getTotal());
        ConsoleHelper.printSeparator();
    }
}