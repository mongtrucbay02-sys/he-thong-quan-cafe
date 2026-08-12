package service;

import model.Table;
import dao.TableDAO;
import util.ConsoleHelper;

public class TableService {
    private final TableDAO tableDAO = new TableDAO();

    public void showTables() {
        ConsoleHelper.printHeader("SƠ ĐỒ BÀN");
        System.out.printf("  %-8s %-8s %-14s %s%n", "Số bàn", "Sức chứa", "Trạng thái", "Ghi chú");
        ConsoleHelper.printSeparator();
        for (Table t : tableDAO.getAllTables()) {
            String c = t.getStatus() == Table.Status.TRONG    ? ConsoleHelper.GREEN  :
                    t.getStatus() == Table.Status.CO_KHACH ? ConsoleHelper.RED    : ConsoleHelper.YELLOW;
            System.out.printf("  Bàn %-4d  %-4d chỗ  %s%-12s%s  %s%n",
                    t.getTableNumber(), t.getCapacity(), c, t.getStatusDisplay(), ConsoleHelper.RESET, t.getNote());
        }
        System.out.println("\n  " + ConsoleHelper.GREEN + "● Trống  " + ConsoleHelper.RED + "● Có khách  " + ConsoleHelper.YELLOW + "● Đặt trước" + ConsoleHelper.RESET);
    }

    public void addTable() {
        ConsoleHelper.printHeader("THÊM BÀN MỚI");
        int n = ConsoleHelper.readInt("  Số bàn: ");
        if (tableDAO.getTableByNumber(n) != null) {
            ConsoleHelper.printError("Bàn đã tồn tại!");
            return;
        }
        int cap = ConsoleHelper.readInt("  Sức chứa: ");
        Table newTable = new Table(n, cap);
        tableDAO.addTable(newTable);
        ConsoleHelper.printSuccess("Đã thêm bàn " + n + " (" + cap + " chỗ)");
    }

    public void deleteTable() {
        int n = ConsoleHelper.readInt("  Số bàn cần xóa: ");
        Table t = tableDAO.getTableByNumber(n);
        if (t == null) {
            ConsoleHelper.printError("Không tìm thấy!");
            return;
        }
        if (t.getStatus() == Table.Status.CO_KHACH) {
            ConsoleHelper.printError("Bàn đang có khách!");
            return;
        }
        if (ConsoleHelper.confirm("  Xóa bàn " + n + "?")) {
            tableDAO.deleteTable(n);
            ConsoleHelper.printSuccess("Đã xóa bàn " + n);
        }
    }

    public void setTableStatus() {
        showTables();
        int n = ConsoleHelper.readInt("  Số bàn cần đổi: ");
        Table t = tableDAO.getTableByNumber(n);
        if (t == null) {
            ConsoleHelper.printError("Không tìm thấy!");
            return;
        }
        System.out.println("  1.Trống   2.Có khách   3.Đặt trước");
        switch (ConsoleHelper.readInt("  Chọn: ")) {
            case 1:
                t.setStatus(Table.Status.TRONG);
                t.setNote("");
                break;
            case 2:
                t.setStatus(Table.Status.CO_KHACH);
                break;
            case 3:
                t.setStatus(Table.Status.DAT_TRUOC);
                t.setNote(ConsoleHelper.readLine("  Ghi chú (tên/giờ): "));
                break;
            default:
                ConsoleHelper.printError("Không hợp lệ!");
                return;
        }
        tableDAO.updateTable(t);
        ConsoleHelper.printSuccess("Đã cập nhật bàn " + n);
    }
}