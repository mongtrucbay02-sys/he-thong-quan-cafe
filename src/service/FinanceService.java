package service;

import model.FinanceTransaction;
import model.FinanceTransaction.*;
import dao.FinanceTransactionDAO;
import util.ConsoleHelper;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class FinanceService {
    private final FinanceTransactionDAO financeDAO = new FinanceTransactionDAO();

    public void addExpense(String staffName) {
        ConsoleHelper.printHeader("GHI CHI PHÍ");
        Category[] cats = {Category.NGUYEN_LIEU, Category.TIEN_LUONG, Category.TIEN_THUE,
                Category.DIEN_NUOC, Category.THIET_BI, Category.MARKETING, Category.CHI_KHAC};
        for (int i = 0; i < cats.length; i++) System.out.printf("  %d. %s%n", i + 1, cats[i].getName());
        int c = ConsoleHelper.readInt("  Loại chi phí: ");
        if (c < 1 || c > cats.length) {
            ConsoleHelper.printError("Không hợp lệ!");
            return;
        }
        double amt = ConsoleHelper.readDouble("  Số tiền (đ): ");
        String note = ConsoleHelper.readLine("  Ghi chú: ");
        FinanceTransaction tx = new FinanceTransaction(Type.CHI, cats[c - 1], amt, note, staffName);
        financeDAO.addTransaction(tx);
        ConsoleHelper.printSuccess("Đã ghi chi: " + cats[c - 1].getName() + " | " + String.format("%,.0fd", amt));
    }

    public void addIncome(String staffName) {
        ConsoleHelper.printHeader("GHI THU NHẬP");
        System.out.println("  1.Bán hàng   2.Thu khác");
        int c = ConsoleHelper.readInt("  Chọn: ");
        Category cat = (c == 1) ? Category.BAN_HANG : Category.THU_KHAC;
        double amt = ConsoleHelper.readDouble("  Số tiền (đ): ");
        String note = ConsoleHelper.readLine("  Ghi chú: ");
        FinanceTransaction tx = new FinanceTransaction(Type.THU, cat, amt, note, staffName);
        financeDAO.addTransaction(tx);
        ConsoleHelper.printSuccess("Đã ghi thu: " + String.format("%,.0fd", amt));
    }

    public void showTodayReport() {
        ConsoleHelper.printHeader("BÁO CÁO THU CHI HÔM NAY");
        LocalDate today = LocalDate.now();
        List<FinanceTransaction> all = financeDAO.getAllTransactions();
        List<FinanceTransaction> list = all.stream()
                .filter(t -> t.getCreatedAt().toLocalDate().equals(today))
                .collect(Collectors.toList());
        if (list.isEmpty()) {
            ConsoleHelper.printInfo("Chưa có giao dịch hôm nay.");
            return;
        }

        double thu = list.stream().filter(t -> t.getType() == Type.THU).mapToDouble(FinanceTransaction::getAmount).sum();
        double chi = list.stream().filter(t -> t.getType() == Type.CHI).mapToDouble(FinanceTransaction::getAmount).sum();

        System.out.println(ConsoleHelper.GREEN + ConsoleHelper.BOLD + "  THU:" + ConsoleHelper.RESET);
        list.stream().filter(t -> t.getType() == Type.THU)
                .forEach(t -> System.out.printf("  +%,12.0fd  %-22s  %s%n", t.getAmount(), t.getCategory().getName(), t.getNote()));
        System.out.println(ConsoleHelper.RED + ConsoleHelper.BOLD + "  CHI:" + ConsoleHelper.RESET);
        list.stream().filter(t -> t.getType() == Type.CHI)
                .forEach(t -> System.out.printf("  -%,12.0fd  %-22s  %s%n", t.getAmount(), t.getCategory().getName(), t.getNote()));
        ConsoleHelper.printSeparator();
        System.out.printf(ConsoleHelper.GREEN + "  Tổng thu  : %,20.0fd%n" + ConsoleHelper.RESET, thu);
        System.out.printf(ConsoleHelper.RED + "  Tổng chi  : %,20.0fd%n" + ConsoleHelper.RESET, chi);
        double loi = thu - chi;
        System.out.printf(ConsoleHelper.BOLD + (loi >= 0 ? ConsoleHelper.GREEN : ConsoleHelper.RED)
                + "  Lợi nhuận : %,20.0fd%n" + ConsoleHelper.RESET, loi);
    }

    public void showAllTransactions() {
        ConsoleHelper.printHeader("LỊCH SỬ GIAO DỊCH");
        List<FinanceTransaction> all = financeDAO.getAllTransactions();
        System.out.printf("  %-9s %-17s %-24s %-26s %14s%n", "Mã GD", "Thời gian", "Danh mục", "Ghi chú", "Số tiền");
        ConsoleHelper.printSeparator();
        for (FinanceTransaction t : all) {
            String c = t.getType() == Type.THU ? ConsoleHelper.GREEN : ConsoleHelper.RED;
            String sign = t.getType() == Type.THU ? "+" : "-";
            System.out.printf("  %s%-9s %-17s %-24s %-26s %s%,.0fd%s%n",
                    c, t.getTxId(), t.getCreatedAtFormatted(), t.getCategory().getName(),
                    t.getNote().length() > 24 ? t.getNote().substring(0, 22) + ".." : t.getNote(),
                    sign, t.getAmount(), ConsoleHelper.RESET);
        }
    }

    public void showFinanceSummary() {
        ConsoleHelper.printHeader("TỔNG QUAN TÀI CHÍNH");
        List<FinanceTransaction> all = financeDAO.getAllTransactions();
        double totalThu = all.stream().filter(t -> t.getType() == Type.THU).mapToDouble(FinanceTransaction::getAmount).sum();
        double totalChi = all.stream().filter(t -> t.getType() == Type.CHI).mapToDouble(FinanceTransaction::getAmount).sum();

        // Thu theo danh mục
        System.out.println(ConsoleHelper.BOLD + ConsoleHelper.GREEN + "\n  ► CÁC KHOẢN THU:" + ConsoleHelper.RESET);
        Map<Category, Double> thuMap = new LinkedHashMap<>();
        all.stream().filter(t -> t.getType() == Type.THU).forEach(t -> thuMap.merge(t.getCategory(), t.getAmount(), Double::sum));
        thuMap.forEach((k, v) -> System.out.printf("  " + ConsoleHelper.GREEN + "    %-28s %,15.0fd%n" + ConsoleHelper.RESET, k.getName(), v));

        // Chi theo danh mục
        System.out.println(ConsoleHelper.BOLD + ConsoleHelper.RED + "\n  ► CÁC KHOẢN CHI:" + ConsoleHelper.RESET);
        Map<Category, Double> chiMap = new LinkedHashMap<>();
        all.stream().filter(t -> t.getType() == Type.CHI).forEach(t -> chiMap.merge(t.getCategory(), t.getAmount(), Double::sum));
        chiMap.forEach((k, v) -> System.out.printf("  " + ConsoleHelper.RED + "    %-28s %,15.0fd%n" + ConsoleHelper.RESET, k.getName(), v));

        ConsoleHelper.printSeparator();
        System.out.printf(ConsoleHelper.GREEN + "  Tổng thu      : %,22.0fd%n" + ConsoleHelper.RESET, totalThu);
        System.out.printf(ConsoleHelper.RED + "  Tổng chi      : %,22.0fd%n" + ConsoleHelper.RESET, totalChi);
        double loi = totalThu - totalChi;
        String lc = loi >= 0 ? ConsoleHelper.GREEN : ConsoleHelper.RED;
        System.out.printf(ConsoleHelper.BOLD + lc + "  LỢI NHUẬN RÒNG: %,22.0fd%n" + ConsoleHelper.RESET, loi);

        // Tỉ lệ chi phí
        if (totalThu > 0) {
            System.out.printf(ConsoleHelper.CYAN + "  Biên lợi nhuận: %22.1f%%%n" + ConsoleHelper.RESET, loi / totalThu * 100);
        }
    }
}