package service;

import model.*;
import dao.*;
import util.ConsoleHelper;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class BillService {
    private final OrderDAO orderDAO = new OrderDAO();
    private final TableDAO tableDAO = new TableDAO();
    private final FinanceTransactionDAO financeDAO = new FinanceTransactionDAO();
    private final OrderService oSvc = new OrderService();
    private final InventoryService iSvc = new InventoryService();

    public void checkout() {
        ConsoleHelper.printHeader("THANH TOÁN");
        int num = ConsoleHelper.readInt("  Số bàn cần thanh toán: ");
        Order order = orderDAO.getActiveOrderByTable(num);
        if (order == null) {
            ConsoleHelper.printError("Không có order đang phục vụ ở bàn " + num);
            return;
        }
        if (order.getItems().isEmpty()) {
            ConsoleHelper.printError("Order chưa có món!");
            return;
        }

        oSvc.printDetail(order);

        // Giảm giá
        String dStr = ConsoleHelper.readLine("  Giảm giá % (Enter bỏ qua): ");
        if (!dStr.isEmpty()) {
            try {
                double d = Double.parseDouble(dStr);
                order.setDiscountPct(d);
                ConsoleHelper.printInfo("Áp dụng giảm " + d + "% → Còn: " + String.format("%,.0fd", order.getTotal()));
            } catch (NumberFormatException ignored) {}
        }

        // Phương thức thanh toán
        System.out.println("\n  Phương thức: 1.Tiền mặt   2.Chuyển khoản   3.Thẻ ngân hàng");
        int method = ConsoleHelper.readInt("  Chọn: ");
        String payMethod;
        switch (method) {
            case 2: payMethod = "Chuyển khoản"; break;
            case 3: payMethod = "Thẻ ngân hàng"; break;
            default: payMethod = "Tiền mặt";
        }

        double total = order.getTotal(), paid = total, change = 0;
        if (method == 1) {
            paid = ConsoleHelper.readDouble("  Khách đưa (đ): ");
            if (paid < total) {
                ConsoleHelper.printError("Không đủ tiền!");
                order.setDiscountPct(0);
                return;
            }
            change = paid - total;
        }

        if (!ConsoleHelper.confirm("  Xác nhận thanh toán " + String.format("%,.0fd", total) + "?")) {
            order.setDiscountPct(0);
            return;
        }

        // Cập nhật trạng thái order
        order.setStatus(Order.Status.DA_THANH_TOAN);
        order.setPaymentMethod(payMethod);
        orderDAO.updateOrder(order);

        // Cập nhật trạng thái bàn
        Table t = tableDAO.getTableByNumber(num);
        if (t != null) {
            t.setStatus(Table.Status.TRONG);
            t.setNote("");
            tableDAO.updateTable(t);
        }

        // Trừ kho
        iSvc.deductAfterOrder(order);

        // Ghi nhận giao dịch tài chính
        FinanceTransaction tx = new FinanceTransaction(
                FinanceTransaction.Type.THU,
                FinanceTransaction.Category.BAN_HANG,
                total,
                "TT " + order.getOrderId() + " Bàn " + num + (order.getDiscountPct() > 0 ? " (-" + order.getDiscountPct() + "%)" : ""),
                order.getStaffName());
        tx.setRelatedOrderId(order.getOrderId());
        financeDAO.addTransaction(tx);

        printInvoice(order, payMethod, paid, change, total);
        ConsoleHelper.printSuccess("Thanh toán thành công! Cảm ơn quý khách ☕");
        iSvc.showLowStockAlert();
    }

    private void printInvoice(Order o, String pay, double paid, double change, double total) {
        String B = ConsoleHelper.BOLD + ConsoleHelper.YELLOW, R = ConsoleHelper.RESET;
        System.out.println("\n" + B + "  ╔══════════════════════════════════════════════════════╗" + R);
        System.out.println(B + "  ║             ☕  HÓA ĐƠN THANH TOÁN  ☕             ║" + R);
        System.out.println(B + "  ╠══════════════════════════════════════════════════════╣" + R);
        pRow("Số HD", o.getOrderId());
        pRow("Bàn", "Bàn " + o.getTableNumber());
        pRow("Ca", o.getShift().getName());
        pRow("Thời gian", LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")));
        pRow("Nhân viên", o.getStaffName());
        pRow("Thanh toán", pay);
        System.out.println(B + "  ╠══════════════════════════════════════════════════════╣" + R);
        System.out.printf("  ║  %-28s %4s %16s  ║%n", "Món", "SL", "Tiền");
        System.out.println("  ║  " + "─".repeat(50) + "  ║");
        for (OrderItem oi : o.getItems())
            System.out.printf("  ║  %-28s x%-3d %,11.0fd  ║%n",
                    cut(oi.getMenuItem().getName(), 28), oi.getQuantity(), oi.getSubtotal());
        System.out.println(B + "  ╠══════════════════════════════════════════════════════╣" + R);
        System.out.printf("  ║  %-33s %,13.0fd  ║%n", "Tổng cộng:", o.getSubtotal());
        if (o.getDiscountPct() > 0) {
            System.out.printf("  ║  %-33s %,13.0fd  ║%n", "Giảm giá " + o.getDiscountPct() + "%:", o.getSubtotal() - total);
            System.out.printf("  ║  %-33s %,13.0fd  ║%n", "Thực trả:", total);
        }
        if (pay.equals("Tiền mặt")) {
            System.out.printf("  ║  %-33s %,13.0fd  ║%n", "Khách đưa:", paid);
            System.out.printf("  ║  %-33s %,13.0fd  ║%n", "Tiền thừa:", change);
        }
        System.out.println(B + "  ╚══════════════════════════════════════════════════════╝" + R);
        System.out.println("            Cảm ơn quý khách! Hẹn gặp lại! ☕\n");
    }

    private void pRow(String k, String v) {
        System.out.printf("  ║  %-13s: %-37s║%n", k, v);
    }

    private String cut(String s, int n) {
        return s.length() > n ? s.substring(0, n - 2) + ".." : s;
    }
}