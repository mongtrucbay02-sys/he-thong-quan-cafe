package service;

import model.*;
import dao.*;
import util.ConsoleHelper;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

public class ReportService {
    private final OrderDAO orderDAO = new OrderDAO();
    private final IngredientDAO ingredientDAO = new IngredientDAO();
    private final StaffDAO staffDAO = new StaffDAO();
    private final WorkScheduleDAO scheduleDAO = new WorkScheduleDAO();
    private final FinanceTransactionDAO financeDAO = new FinanceTransactionDAO();

    public void reportToday() {
        ConsoleHelper.printHeader("DOANH THU HÔM NAY - "
                + LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        LocalDate today = LocalDate.now();
        List<Order> allOrders = orderDAO.getAllOrders();
        List<Order> paid = allOrders.stream()
                .filter(o -> o.getStatus() == Order.Status.DA_THANH_TOAN
                        && o.getCreatedAt().toLocalDate().equals(today))
                .collect(Collectors.toList());
        if (paid.isEmpty()) { ConsoleHelper.printInfo("Chưa có đơn thanh toán hôm nay."); return; }

        double total = paid.stream().mapToDouble(Order::getTotal).sum();

        System.out.println(ConsoleHelper.BOLD + "\n  Doanh thu theo ca:" + ConsoleHelper.RESET);
        for (Shift sh : Shift.values()) {
            long   cnt = paid.stream().filter(o -> o.getShift() == sh).count();
            double rev = paid.stream().filter(o -> o.getShift() == sh).mapToDouble(Order::getTotal).sum();
            if (cnt > 0)
                System.out.printf("  %-14s: %3d đơn  %,15.0fd%n", sh.getName(), cnt, rev);
        }
        ConsoleHelper.printSeparator();
        System.out.printf("  Số đơn HT    : %d%n", paid.size());
        System.out.printf("  TB / đơn     : %,.0fd%n", total / paid.size());
        System.out.printf(ConsoleHelper.BOLD + ConsoleHelper.GREEN
                + "  TỔNG DT      : %,.0fd%n" + ConsoleHelper.RESET, total);
        ConsoleHelper.printSeparator();
        System.out.printf("  %-10s %-6s %-12s %-14s %13s%n", "Mã ĐH","Bàn","Ca","Giờ","Tổng tiền");
        ConsoleHelper.printSeparator();
        paid.forEach(o -> System.out.printf("  %-10s Bàn%-3d %-12s %-14s %,10.0fd%n",
                o.getOrderId(), o.getTableNumber(), o.getShift().getName(),
                o.getCreatedAtFormatted(), o.getTotal()));
    }

    public void reportByMonth() {
        ConsoleHelper.printHeader("DOANH THU THEO THÁNG");
        String inp = ConsoleHelper.readLine("  Tháng/năm (MM/yyyy, Enter=tháng này): ");
        int month, year;
        if (inp.isEmpty()) {
            month = LocalDate.now().getMonthValue(); year = LocalDate.now().getYear();
        } else {
            try { String[] p = inp.split("/"); month = Integer.parseInt(p[0]); year = Integer.parseInt(p[1]); }
            catch (Exception e) { ConsoleHelper.printError("Định dạng không hợp lệ! (vd: 03/2025)"); return; }
        }
        List<Order> allOrders = orderDAO.getAllOrders();
        List<Order> paid = allOrders.stream()
                .filter(o -> o.getStatus() == Order.Status.DA_THANH_TOAN
                        && o.getCreatedAt().getMonthValue() == month
                        && o.getCreatedAt().getYear() == year)
                .collect(Collectors.toList());
        System.out.printf("%n  Tháng %02d/%d | Số đơn: %d%n", month, year, paid.size());
        ConsoleHelper.printSeparator();
        Map<LocalDate, List<Order>> byDay = paid.stream()
                .collect(Collectors.groupingBy(o -> o.getCreatedAt().toLocalDate()));
        new TreeMap<>(byDay).forEach((date, list) -> {
            double dayTotal = list.stream().mapToDouble(Order::getTotal).sum();
            System.out.printf("  %s : %3d đơn  %,15.0fd%n",
                    date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")), list.size(), dayTotal);
        });
        ConsoleHelper.printSeparator();
        double total = paid.stream().mapToDouble(Order::getTotal).sum();
        System.out.printf(ConsoleHelper.BOLD + ConsoleHelper.GREEN
                + "  TỔNG THÁNG %02d/%d: %,.0fd%n" + ConsoleHelper.RESET, month, year, total);
    }

    public void reportTopItems() {
        ConsoleHelper.printHeader("TOP MÓN BÁN CHẠY");
        Map<String, long[]> stats = new LinkedHashMap<>();
        Map<String, String> names = new HashMap<>();
        List<Order> allOrders = orderDAO.getAllOrders();
        for (Order o : allOrders) {
            if (o.getStatus() != Order.Status.DA_THANH_TOAN) continue;
            for (OrderItem oi : o.getItems()) {
                String id = oi.getMenuItem().getId();
                stats.computeIfAbsent(id, k -> new long[]{0, 0});
                stats.get(id)[0] += oi.getQuantity();
                stats.get(id)[1] += (long) oi.getSubtotal();
                names.put(id, oi.getMenuItem().getName());
            }
        }
        if (stats.isEmpty()) { ConsoleHelper.printInfo("Chưa có dữ liệu bán hàng."); return; }

        List<Map.Entry<String, long[]>> sorted = new ArrayList<>(stats.entrySet());
        sorted.sort((a, b) -> Long.compare(b.getValue()[0], a.getValue()[0]));

        System.out.printf("  %-4s %-6s %-28s %9s %17s%n","#","Mã","Tên món","SL bán","Doanh thu");
        ConsoleHelper.printSeparator();
        int rank = 1;
        for (Map.Entry<String, long[]> e : sorted) {
            String medal = rank==1?"🥇 ": rank==2?"🥈 ": rank==3?"🥉 ": "   ";
            System.out.printf("  %s%-3d %-6s %-28s %9d %,14.0fd%n",
                    medal, rank++, e.getKey(), names.get(e.getKey()),
                    e.getValue()[0], (double)e.getValue()[1]);
            if (rank > 10) break;
        }

        // Theo danh mục
        System.out.println(ConsoleHelper.BOLD + "\n  Doanh thu theo danh mục:" + ConsoleHelper.RESET);
        Map<String, Double> byCat = new LinkedHashMap<>();
        for (Order o : allOrders) {
            if (o.getStatus() != Order.Status.DA_THANH_TOAN) continue;
            for (OrderItem oi : o.getItems())
                byCat.merge(oi.getMenuItem().getCategory(), oi.getSubtotal(), Double::sum);
        }
        byCat.entrySet().stream().sorted((a,b)->Double.compare(b.getValue(),a.getValue()))
                .forEach(e -> System.out.printf("  %-20s  %,15.0fd%n", e.getKey(), e.getValue()));
    }

    public void reportStaff() {
        ConsoleHelper.printHeader("HIỆU SUẤT NHÂN VIÊN");
        Map<String, Double>  revenue  = new LinkedHashMap<>();
        Map<String, Integer> orderCnt = new LinkedHashMap<>();
        List<Order> allOrders = orderDAO.getAllOrders();
        for (Order o : allOrders) {
            if (o.getStatus() != Order.Status.DA_THANH_TOAN) continue;
            revenue.merge(o.getStaffName(), o.getTotal(), Double::sum);
            orderCnt.merge(o.getStaffName(), 1, Integer::sum);
        }
        if (revenue.isEmpty()) { ConsoleHelper.printInfo("Chưa có dữ liệu."); return; }

        System.out.printf("  %-24s %9s %18s %15s%n","Nhân viên","Số đơn","Doanh thu","TB/đơn");
        ConsoleHelper.printSeparator();
        revenue.entrySet().stream().sorted((a,b)->Double.compare(b.getValue(),a.getValue()))
                .forEach(e -> {
                    int cnt = orderCnt.get(e.getKey());
                    System.out.printf("  %-24s %9d %,15.0fd %,12.0fd%n",
                            e.getKey(), cnt, e.getValue(), e.getValue() / cnt);
                });

        System.out.println(ConsoleHelper.BOLD + "\n  Số ca đã làm (check-in):" + ConsoleHelper.RESET);
        List<WorkSchedule> schedules = scheduleDAO.getAllSchedules();
        Map<String, Long> shiftCnt = schedules.stream().filter(WorkSchedule::isCheckedIn)
                .collect(Collectors.groupingBy(WorkSchedule::getStaffName, Collectors.counting()));
        shiftCnt.entrySet().stream().sorted((a,b)->Long.compare(b.getValue(),a.getValue()))
                .forEach(e -> System.out.printf("  %-24s %3d ca%n", e.getKey(), e.getValue()));
    }

    public void reportSummary() {
        ConsoleHelper.printHeader("BÁO CÁO TỔNG HỢP KINH DOANH");

        // Order
        List<Order> allOrders = orderDAO.getAllOrders();
        long paid     = allOrders.stream().filter(o->o.getStatus()==Order.Status.DA_THANH_TOAN).count();
        long active   = allOrders.stream().filter(o->o.getStatus()==Order.Status.DANG_PHUC_VU).count();
        long canceled = allOrders.stream().filter(o->o.getStatus()==Order.Status.HUY).count();
        double revenue= allOrders.stream().filter(o->o.getStatus()==Order.Status.DA_THANH_TOAN)
                .mapToDouble(Order::getTotal).sum();

        System.out.println(ConsoleHelper.BOLD+"\n  ► TÌNH HÌNH ORDER:"+ConsoleHelper.RESET);
        System.out.printf("  Tổng order      : %d%n", allOrders.size());
        System.out.printf("  Đã thanh toán   : %d%n", paid);
        System.out.printf("  Đang phục vụ    : %d%n", active);
        System.out.printf("  Đã hủy          : %d%n", canceled);

        System.out.println(ConsoleHelper.BOLD+"\n  ► DOANH THU THEO CA:"+ConsoleHelper.RESET);
        for (Shift sh : Shift.values()) {
            long   cnt = allOrders.stream().filter(o->o.getStatus()==Order.Status.DA_THANH_TOAN&&o.getShift()==sh).count();
            double rev = allOrders.stream().filter(o->o.getStatus()==Order.Status.DA_THANH_TOAN&&o.getShift()==sh)
                    .mapToDouble(Order::getTotal).sum();
            System.out.printf("  %-14s: %3d đơn  %,15.0fd%n", sh.getName(), cnt, rev);
        }

        System.out.println(ConsoleHelper.BOLD+"\n  ► KHO NGUYÊN LIỆU:"+ConsoleHelper.RESET);
        List<Ingredient> ingredients = ingredientDAO.getAllIngredients();
        long lowCnt = ingredients.stream().filter(Ingredient::isLowStock).count();
        long outCnt = ingredients.stream().filter(Ingredient::isOutOfStock).count();
        System.out.printf("  Tổng loại NVL   : %d%n", ingredients.size());
        System.out.printf("  Sắp hết         : %s%d loại%s%n", lowCnt>0?ConsoleHelper.YELLOW:"", lowCnt, ConsoleHelper.RESET);
        System.out.printf("  Hết kho         : %s%d loại%s%n", outCnt>0?ConsoleHelper.RED:"", outCnt, ConsoleHelper.RESET);

        System.out.println(ConsoleHelper.BOLD+"\n  ► NHÂN SỰ:"+ConsoleHelper.RESET);
        List<Staff> staffList = staffDAO.getAllStaff();
        long staffActive = staffList.stream().filter(Staff::isActive).count();
        System.out.printf("  Đang làm việc   : %d người%n", staffActive);
        List<WorkSchedule> schedules = scheduleDAO.getAllSchedules();
        long todaySchedules = schedules.stream().filter(s->s.getDate().equals(LocalDate.now())).count();
        System.out.printf("  Ca hôm nay      : %d ca được phân%n", todaySchedules);

        // Tài chính
        List<FinanceTransaction> transactions = financeDAO.getAllTransactions();
        double totalThu = transactions.stream()
                .filter(t->t.getType()==FinanceTransaction.Type.THU)
                .mapToDouble(FinanceTransaction::getAmount).sum();
        double totalChi = transactions.stream()
                .filter(t->t.getType()==FinanceTransaction.Type.CHI)
                .mapToDouble(FinanceTransaction::getAmount).sum();
        double profit = totalThu - totalChi;

        ConsoleHelper.printSeparator();
        System.out.printf(ConsoleHelper.GREEN+"  Tổng doanh thu  : %,20.0fd%n"+ConsoleHelper.RESET, totalThu);
        System.out.printf(ConsoleHelper.RED  +"  Tổng chi phí    : %,20.0fd%n"+ConsoleHelper.RESET, totalChi);
        System.out.printf(ConsoleHelper.BOLD+(profit>=0?ConsoleHelper.GREEN:ConsoleHelper.RED)
                +"  LỢI NHUẬN RÒNG  : %,20.0fd%n"+ConsoleHelper.RESET, profit);
        if (totalThu > 0)
            System.out.printf(ConsoleHelper.CYAN+"  Biên LN         : %20.1f%%%n"+ConsoleHelper.RESET,
                    profit/totalThu*100);
    }
}