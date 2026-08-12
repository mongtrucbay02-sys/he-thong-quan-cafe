package service;

import model.*;
import dao.*;
import util.ConsoleHelper;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

public class StaffService {
    private final StaffDAO staffDAO = new StaffDAO();
    private final WorkScheduleDAO scheduleDAO = new WorkScheduleDAO();
    private static int idCnt = 6;

    // ── ĐĂNG NHẬP (nếu cần dùng console) ──────────────────────────────
    public Staff login() {
        ConsoleHelper.printHeader("ĐĂNG NHẬP HỆ THỐNG QUẢN LÝ QUÁN CAFE");
        Shift cur = Shift.getCurrentShift();
        System.out.printf("  %sCa hiện tại: %s  (%s)%s%n",
                ConsoleHelper.CYAN, cur.getName(), cur.getTimeRange(), ConsoleHelper.RESET);
        LocalDate today = LocalDate.now();
        List<WorkSchedule> duty = scheduleDAO.getSchedulesByDate(today).stream()
                .filter(s -> s.getShift() == cur)
                .collect(Collectors.toList());
        if (!duty.isEmpty()) {
            System.out.print("  Nhân viên ca này: ");
            System.out.println(duty.stream().map(WorkSchedule::getStaffName).collect(Collectors.joining(", ")));
        }
        System.out.println();

        for (int i = 1; i <= 3; i++) {
            String u = ConsoleHelper.readLine("  Tài khoản: ");
            String p = ConsoleHelper.readLine("  Mật khẩu : ");
            Staff s = staffDAO.getStaffByUsername(u);
            if (s != null && s.isActive() && s.checkPassword(p)) {
                ConsoleHelper.printSuccess("Xin chào " + s.getName() + " | " + s.getRoleDisplay() + " ☕");
                return s;
            }
            ConsoleHelper.printError("Sai tài khoản/mật khẩu! (" + i + "/3)");
        }
        return null;
    }

    // ── DANH SÁCH ─────────────────────────────────────────────────────
    public void showAllStaff() {
        ConsoleHelper.printHeader("DANH SÁCH NHÂN VIÊN");
        System.out.printf("  %-6s %-22s %-12s %-13s %-13s %15s  %s%n",
                "Mã","Họ tên","Tài khoản","Chức vụ","SĐT","Lương CB","TT");
        ConsoleHelper.printSeparator();
        for (Staff s : staffDAO.getAllStaff()) {
            String c = s.isActive() ? ConsoleHelper.GREEN : ConsoleHelper.RED;
            System.out.printf("  %s%-6s %-22s %-12s %-13s %-13s %,12.0fd  %s%s%n",
                    c, s.getId(), s.getName(), s.getUsername(), s.getRoleDisplay(),
                    s.getPhone(), s.getBaseSalary(), s.isActive() ? "Đang làm" : "Nghỉ việc", ConsoleHelper.RESET);
        }
    }

    public void addStaff() {
        ConsoleHelper.printHeader("THÊM NHÂN VIÊN");
        String id = String.format("NV%03d", idCnt++);
        String name = ConsoleHelper.readLine("  Họ tên: ");
        String uname = ConsoleHelper.readLine("  Tài khoản: ");
        if (staffDAO.getStaffByUsername(uname) != null) {
            ConsoleHelper.printError("Tài khoản đã tồn tại!");
            return;
        }
        String pwd = ConsoleHelper.readLine("  Mật khẩu: ");
        System.out.println("  Chức vụ: 1.Quản lý (Admin)  2.Nhân viên");
        Staff.Role role;
        switch (ConsoleHelper.readInt("  Chọn: ")) {
            case 1: role = Staff.Role.QUAN_LY; break;
            default: role = Staff.Role.NHAN_VIEN;
        }
        String phone = ConsoleHelper.readLine("  SĐT: ");
        double salary = ConsoleHelper.readDouble("  Lương CB (đ/tháng): ");
        Staff newStaff = new Staff(id, name, uname, pwd, role, phone, salary);
        staffDAO.addStaff(newStaff);
        ConsoleHelper.printSuccess("Đã thêm: " + name + " (" + id + ")");
    }

    public void editStaff() {
        ConsoleHelper.printHeader("SỬA THÔNG TIN NHÂN VIÊN");
        String u = ConsoleHelper.readLine("  Tài khoản: ");
        Staff s = staffDAO.getStaffByUsername(u);
        if (s == null) {
            ConsoleHelper.printError("Không tìm thấy!");
            return;
        }
        System.out.println("  " + s);
        System.out.println("  (Enter để giữ nguyên)");
        String v;
        v = ConsoleHelper.readLine("  Tên [" + s.getName() + "]: ");
        if (!v.isEmpty()) s.setName(v);
        v = ConsoleHelper.readLine("  SĐT [" + s.getPhone() + "]: ");
        if (!v.isEmpty()) s.setPhone(v);
        v = ConsoleHelper.readLine("  Lương [" + String.format("%,.0f", s.getBaseSalary()) + "]: ");
        if (!v.isEmpty()) s.setBaseSalary(Double.parseDouble(v.replace(",", "")));
        v = ConsoleHelper.readLine("  Mật khẩu mới (Enter bỏ qua): ");
        if (!v.isEmpty()) s.setPassword(v);
        staffDAO.updateStaff(s);
        ConsoleHelper.printSuccess("Đã cập nhật: " + s.getName());
    }

    public void deleteStaff() {
        String u = ConsoleHelper.readLine("  Tài khoản cần xóa/nghỉ: ");
        Staff s = staffDAO.getStaffByUsername(u);
        if (s == null) {
            ConsoleHelper.printError("Không tìm thấy!");
            return;
        }
        if (s.getRole() == Staff.Role.QUAN_LY) {
            ConsoleHelper.printError("Không xóa được tài khoản quản lý!");
            return;
        }
        System.out.println("  1.Đánh dấu nghỉ việc   2.Xóa hoàn toàn");
        int c = ConsoleHelper.readInt("  Chọn: ");
        if (c == 1) {
            s.setActive(false);
            staffDAO.updateStaff(s);
            ConsoleHelper.printSuccess("Đã đánh dấu nghỉ: " + s.getName());
        } else if (c == 2 && ConsoleHelper.confirm("  Xóa hẳn " + s.getName() + "?")) {
            staffDAO.deleteStaff(s.getId());
            ConsoleHelper.printSuccess("Đã xóa: " + s.getName());
        }
    }

    // ── LỊCH LÀM VIỆC ────────────────────────────────────────────────
    public void showTodaySchedule() {
        ConsoleHelper.printHeader("LỊCH CA HÔM NAY - "
                + LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        LocalDate today = LocalDate.now();
        for (Shift sh : Shift.values()) {
            ConsoleHelper.printSubHeader(sh.getName() + " (" + sh.getTimeRange() + ")");
            List<WorkSchedule> list = scheduleDAO.getSchedulesByDate(today).stream()
                    .filter(s -> s.getShift() == sh)
                    .collect(Collectors.toList());
            if (list.isEmpty()) System.out.println("    (Chưa phân ca)");
            else list.forEach(s -> System.out.printf("    %-6s  %-22s  %s%n", s.getStaffId(), s.getStaffName(), s.getStatus()));
        }
    }

    public void showAllSchedules() {
        ConsoleHelper.printHeader("TOÀN BỘ LỊCH LÀM VIỆC");
        System.out.printf("  %-8s %-22s %-14s %-12s %s%n", "Mã LS", "Nhân viên", "Ca", "Ngày", "Trạng thái");
        ConsoleHelper.printSeparator();
        List<WorkSchedule> all = scheduleDAO.getAllSchedules();
        all.forEach(s -> System.out.println("  " + s));
    }

    public void assignShift() {
        ConsoleHelper.printHeader("PHÂN CA LÀM VIỆC");
        showAllStaff();
        String staffId = ConsoleHelper.readLine("  Mã nhân viên: ").toUpperCase();
        Staff staff = staffDAO.getStaffById(staffId);
        if (staff == null) {
            ConsoleHelper.printError("Không tìm thấy!");
            return;
        }
        String dateStr = ConsoleHelper.readLine("  Ngày (dd/MM/yyyy, Enter=hôm nay): ");
        LocalDate date;
        if (dateStr.isEmpty()) date = LocalDate.now();
        else {
            try {
                date = LocalDate.parse(dateStr, DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            } catch (Exception e) {
                ConsoleHelper.printError("Ngày không hợp lệ!");
                return;
            }
        }
        System.out.println("  Ca: 1.Sáng(06-14)   2.Chiều(14-20)   3.Tối(20-24)");
        Shift sh;
        switch (ConsoleHelper.readInt("  Chọn ca: ")) {
            case 2: sh = Shift.CA_CHIEU; break;
            case 3: sh = Shift.CA_TOI; break;
            default: sh = Shift.CA_SANG;
        }
        WorkSchedule ws = new WorkSchedule(staff.getId(), staff.getName(), date, sh);
        scheduleDAO.addSchedule(ws);
        ConsoleHelper.printSuccess("Phân ca: " + staff.getName() + " | " + sh.getName()
                + " | " + date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
    }

    public void checkIn() {
        ConsoleHelper.printHeader("CHẤM CÔNG VÀO CA");
        String id = ConsoleHelper.readLine("  Mã nhân viên: ").toUpperCase();
        Shift cur = Shift.getCurrentShift();
        LocalDate today = LocalDate.now();
        List<WorkSchedule> schedules = scheduleDAO.getSchedulesByDate(today);
        WorkSchedule ws = schedules.stream()
                .filter(s -> s.getStaffId().equalsIgnoreCase(id) && s.getShift() == cur)
                .findFirst().orElse(null);
        if (ws == null) {
            ConsoleHelper.printError("Không có lịch ca hôm nay!");
            return;
        }
        if (ws.isCheckedIn()) {
            ConsoleHelper.printWarning("Đã check-in rồi!");
            return;
        }
        ws.checkIn();
        scheduleDAO.updateSchedule(ws);
        ConsoleHelper.printSuccess("Check-in: " + ws.getStaffName() + " | " + cur.getName());
    }

    public void checkOut() {
        ConsoleHelper.printHeader("CHẤM CÔNG KẾT CA");
        String id = ConsoleHelper.readLine("  Mã nhân viên: ").toUpperCase();
        Shift cur = Shift.getCurrentShift();
        LocalDate today = LocalDate.now();
        List<WorkSchedule> schedules = scheduleDAO.getSchedulesByDate(today);
        WorkSchedule ws = schedules.stream()
                .filter(s -> s.getStaffId().equalsIgnoreCase(id) && s.getShift() == cur)
                .findFirst().orElse(null);
        if (ws == null) {
            ConsoleHelper.printError("Không có lịch ca!");
            return;
        }
        if (!ws.isCheckedIn()) {
            ConsoleHelper.printWarning("Chưa check-in!");
            return;
        }
        if (ws.isCheckedOut()) {
            ConsoleHelper.printWarning("Đã check-out rồi!");
            return;
        }
        ws.checkOut();
        scheduleDAO.updateSchedule(ws);
        ConsoleHelper.printSuccess("Check-out: " + ws.getStaffName() + " | " + cur.getName() + " ✓");
    }
}