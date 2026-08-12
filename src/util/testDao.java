package util;

import dao.MenuItemDAO;
import model.MenuItem;
import java.util.List;

public class testDao {
    public static void main(String[] args) {
        MenuItemDAO dao = new MenuItemDAO();

        System.out.println("=== ĐANG LẤY TẤT CẢ MENU TỪ DATABASE ===");
        List<MenuItem> menu = dao.getAllMenuItems();

        System.out.println("\nTổng số món: " + menu.size());
        if (!menu.isEmpty()) {
            System.out.println("\nMột số món mẫu:");
            menu.stream().limit(10).forEach(System.out::println);  // in 10 món đầu
        }
    }
}