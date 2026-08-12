package service;

import model.*;
import dao.MenuItemDAO;
import util.ConsoleHelper;

import java.util.*;
import java.util.stream.Collectors;

public class MenuService {
    private final MenuItemDAO menuDAO = new MenuItemDAO();

    public void showFullMenu() {
        ConsoleHelper.printHeader("THỰC ĐƠN ĐẦY ĐỦ");
        List<MenuItem> allItems = menuDAO.getAllMenuItems();
        Map<String, List<MenuItem>> grp = allItems.stream()
                .collect(Collectors.groupingBy(MenuItem::getCategory));
        System.out.printf("  %-6s %-28s %-14s %11s  %-5s  %s%n",
                "Mã","Tên món","Danh mục","Giá","SL","Ca phục vụ");
        ConsoleHelper.printSeparator();
        for (Map.Entry<String,List<MenuItem>> e : grp.entrySet()) {
            System.out.println(ConsoleHelper.BOLD+ConsoleHelper.BLUE+"  ► "+e.getKey()+ConsoleHelper.RESET);
            for (MenuItem m : e.getValue()) {
                String av = m.isAvailable()
                        ? ConsoleHelper.GREEN+"✓"+ConsoleHelper.RESET
                        : ConsoleHelper.RED+"✗"+ConsoleHelper.RESET;
                System.out.printf("  %s %-5s %-28s %-14s %,9.0fd  %-5s  %s%n",
                        av,m.getId(),m.getName(),m.getCategory(),m.getPrice(),"",
                        ConsoleHelper.CYAN+m.getShiftDisplay()+ConsoleHelper.RESET);
            }
        }
    }

    public void showMenuByShift(Shift shift) {
        ConsoleHelper.printHeader("THỰC ĐƠN " + shift.getName().toUpperCase()
                + "  [" + shift.getTimeRange() + "]");
        List<MenuItem> allItems = menuDAO.getAllMenuItems();
        List<MenuItem> items = allItems.stream()
                .filter(m -> m.isAvailable() && m.isAvailableInShift(shift))
                .collect(Collectors.toList());
        if (items.isEmpty()) {
            ConsoleHelper.printWarning("Không có món nào cho ca này!"); return;
        }
        Map<String,List<MenuItem>> grp = items.stream()
                .collect(Collectors.groupingBy(MenuItem::getCategory));
        System.out.printf("  %-6s %-30s %-14s %10s%n","Mã","Tên món","Danh mục","Giá");
        ConsoleHelper.printSeparator();
        for (Map.Entry<String,List<MenuItem>> e : grp.entrySet()) {
            System.out.println(ConsoleHelper.BOLD+ConsoleHelper.BLUE+"  ► "+e.getKey()+ConsoleHelper.RESET);
            e.getValue().forEach(m -> System.out.printf("  %-6s %-30s %-14s %,9.0fd%n",
                    m.getId(),m.getName(),m.getCategory(),m.getPrice()));
        }
    }

    public void addMenuItem() {
        ConsoleHelper.printHeader("THÊM MÓN MỚI");
        String id = ConsoleHelper.readLine("  Mã món (vd: CF08): ").toUpperCase();
        if (menuDAO.getMenuItemById(id) != null) {
            ConsoleHelper.printError("Mã đã tồn tại!"); return;
        }
        String name     = ConsoleHelper.readLine("  Tên món: ");
        String category = ConsoleHelper.readLine("  Danh mục: ");
        double price    = ConsoleHelper.readDouble("  Giá (đ): ");
        String desc     = ConsoleHelper.readLine("  Mô tả ngắn: ");

        System.out.println("  Ca phục vụ (nhập số, phân cách dấu phẩy):");
        System.out.println("  1.Ca Sáng   2.Ca Chiều   3.Ca Tối   4.Tất cả ca");
        String inp = ConsoleHelper.readLine("  Chọn ca: ");
        Set<Shift> shifts = EnumSet.noneOf(Shift.class);
        for (String s : inp.split(",")) {
            s = s.trim();
            if (s.equals("1")) shifts.add(Shift.CA_SANG);
            else if (s.equals("2")) shifts.add(Shift.CA_CHIEU);
            else if (s.equals("3")) shifts.add(Shift.CA_TOI);
            else if (s.equals("4")) { shifts = EnumSet.allOf(Shift.class); break; }
        }
        if (shifts.isEmpty()) shifts = EnumSet.allOf(Shift.class);

        MenuItem newItem = new MenuItem(id, name, category, price, desc, shifts.toArray(new Shift[0]));
        menuDAO.addMenuItem(newItem);
        ConsoleHelper.printSuccess("Đã thêm: " + name + " | Ca: " +
                shifts.stream().map(Shift::getName).collect(Collectors.joining(", ")));
    }

    public void editMenuItem() {
        ConsoleHelper.printHeader("SỬA THÔNG TIN MÓN");
        String id = ConsoleHelper.readLine("  Mã món cần sửa: ").toUpperCase();
        MenuItem m = menuDAO.getMenuItemById(id);
        if (m == null) {
            ConsoleHelper.printError("Không tìm thấy!"); return;
        }
        System.out.println("  Hiện tại: " + m);
        System.out.println("  (Nhấn Enter để giữ nguyên)");
        String v;
        v = ConsoleHelper.readLine("  Tên [" + m.getName() + "]: ");
        if (!v.isEmpty()) m.setName(v);
        v = ConsoleHelper.readLine("  Danh mục [" + m.getCategory() + "]: ");
        if (!v.isEmpty()) m.setCategory(v);
        v = ConsoleHelper.readLine("  Giá [" + String.format("%,.0f", m.getPrice()) + "]: ");
        if (!v.isEmpty()) m.setPrice(Double.parseDouble(v.replace(",", "")));
        v = ConsoleHelper.readLine("  Mô tả [" + m.getDescription() + "]: ");
        if (!v.isEmpty()) m.setDescription(v);
        v = ConsoleHelper.readLine("  Còn phục vụ y/n [" + (m.isAvailable() ? "y" : "n") + "]: ");
        if (!v.isEmpty()) m.setAvailable(v.equalsIgnoreCase("y"));
        menuDAO.updateMenuItem(m);
        ConsoleHelper.printSuccess("Đã cập nhật: " + m.getName());
    }

    public void deleteMenuItem() {
        ConsoleHelper.printHeader("XÓA MÓN");
        String id = ConsoleHelper.readLine("  Mã món: ").toUpperCase();
        MenuItem m = menuDAO.getMenuItemById(id);
        if (m == null) {
            ConsoleHelper.printError("Không tìm thấy!"); return;
        }
        if (ConsoleHelper.confirm("  Xóa [" + m.getName() + "]?")) {
            menuDAO.deleteMenuItem(id);
            ConsoleHelper.printSuccess("Đã xóa: " + m.getName());
        }
    }

    public void searchMenuItem() {
        String kw = ConsoleHelper.readLine("  Tìm kiếm (tên/mã/danh mục): ").toLowerCase();
        List<MenuItem> all = menuDAO.getAllMenuItems();
        List<MenuItem> res = all.stream()
                .filter(m -> m.getName().toLowerCase().contains(kw) ||
                        m.getId().toLowerCase().contains(kw) ||
                        m.getCategory().toLowerCase().contains(kw))
                .collect(Collectors.toList());
        if (res.isEmpty()) {
            ConsoleHelper.printWarning("Không tìm thấy."); return;
        }
        ConsoleHelper.printSeparator();
        res.forEach(m -> System.out.println("  " + m));
    }
}