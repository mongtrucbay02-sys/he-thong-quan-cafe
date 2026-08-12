package service;

import model.*;
import dao.*;
import util.ConsoleHelper;

import java.util.List;
import java.util.stream.Collectors;

public class InventoryService {
    private final IngredientDAO ingredientDAO = new IngredientDAO();
    private final MenuItemDAO menuItemDAO = new MenuItemDAO();
    private final RecipeDAO recipeDAO = new RecipeDAO();
    private final FinanceTransactionDAO financeDAO = new FinanceTransactionDAO();

    public void showInventory() {
        ConsoleHelper.printHeader("KHO NGUYÊN VẬT LIỆU");
        System.out.printf("  %-7s %-24s %-7s %10s %10s %15s%n",
                "Mã","Tên NVL","ĐVT","Tồn kho","Tối thiểu","Giá nhập/ĐVT");
        ConsoleHelper.printSeparator();
        List<Ingredient> ingredients = ingredientDAO.getAllIngredients();
        for (Ingredient i : ingredients) {
            String c = i.isOutOfStock() ? ConsoleHelper.RED : i.isLowStock() ? ConsoleHelper.YELLOW : ConsoleHelper.GREEN;
            String flag = i.isOutOfStock() ? " ✘ HẾT KHO" : i.isLowStock() ? " ⚠ SẮP HẾT" : "";
            System.out.printf("  %-7s %-24s %-7s %s%9.2f%s %9.2f %,12.0fd%s%n",
                    i.getId(), i.getName(), i.getUnit(), c, i.getStockQty(), ConsoleHelper.RESET,
                    i.getMinStockQty(), i.getPricePerUnit(), c + flag + ConsoleHelper.RESET);
        }
    }

    public void showLowStockAlert() {
        List<Ingredient> all = ingredientDAO.getAllIngredients();
        List<Ingredient> low = all.stream().filter(Ingredient::isLowStock).collect(Collectors.toList());
        List<Ingredient> out = all.stream().filter(Ingredient::isOutOfStock).collect(Collectors.toList());
        if (out.isEmpty() && low.isEmpty()) {
            ConsoleHelper.printSuccess("Tất cả nguyên liệu đủ hàng!");
            return;
        }
        if (!out.isEmpty()) {
            System.out.println(ConsoleHelper.RED + ConsoleHelper.BOLD + "\n  ✘  HẾT KHO:" + ConsoleHelper.RESET);
            out.forEach(i -> System.out.printf("     %-24s  Còn: %.2f %s%n", i.getName(), i.getStockQty(), i.getUnit()));
        }
        if (!low.isEmpty()) {
            System.out.println(ConsoleHelper.YELLOW + ConsoleHelper.BOLD + "\n  ⚠  SẮP HẾT:" + ConsoleHelper.RESET);
            low.forEach(i -> System.out.printf("     %-24s  Còn: %.2f / Min: %.2f %s%n",
                    i.getName(), i.getStockQty(), i.getMinStockQty(), i.getUnit()));
        }
    }

    public void importStock(String staffName) {
        ConsoleHelper.printHeader("NHẬP KHO NGUYÊN LIỆU");
        showInventory();
        String id = ConsoleHelper.readLine("  Mã NVL: ").toUpperCase();
        Ingredient ing = ingredientDAO.getIngredientById(id);
        if (ing == null) {
            ConsoleHelper.printError("Không tìm thấy!");
            return;
        }
        System.out.printf("  %s | Tồn hiện tại: %.2f %s%n", ing.getName(), ing.getStockQty(), ing.getUnit());
        double qty = ConsoleHelper.readDouble("  Số lượng nhập: ");
        double price = ConsoleHelper.readDouble("  Giá nhập thực tế (đ/" + ing.getUnit() + "): ");
        double cost = qty * price;
        ing.addStock(qty);
        ing.setPricePerUnit(price);
        ingredientDAO.updateIngredient(ing);
        // Ghi chi phí
        FinanceTransaction tx = new FinanceTransaction(
                FinanceTransaction.Type.CHI, FinanceTransaction.Category.NGUYEN_LIEU,
                cost, "Nhập " + String.format("%.2f", qty) + " " + ing.getUnit() + " " + ing.getName(), staffName);
        financeDAO.addTransaction(tx);
        ConsoleHelper.printSuccess(String.format("Đã nhập %.2f %s %s | Chi: %,.0fd", qty, ing.getUnit(), ing.getName(), cost));
    }

    public void addIngredient() {
        ConsoleHelper.printHeader("THÊM NGUYÊN LIỆU MỚI");
        String id = ConsoleHelper.readLine("  Mã (vd: NL021): ").toUpperCase();
        if (ingredientDAO.getIngredientById(id) != null) {
            ConsoleHelper.printError("Mã đã tồn tại!");
            return;
        }
        String name = ConsoleHelper.readLine("  Tên: ");
        String unit = ConsoleHelper.readLine("  ĐVT (kg/lít/quả...): ");
        double stock = ConsoleHelper.readDouble("  Tồn ban đầu: ");
        double min = ConsoleHelper.readDouble("  Mức cảnh báo tối thiểu: ");
        double price = ConsoleHelper.readDouble("  Giá nhập (đ/" + unit + "): ");
        Ingredient newIng = new Ingredient(id, name, unit, stock, min, price);
        ingredientDAO.addIngredient(newIng);
        ConsoleHelper.printSuccess("Đã thêm NVL: " + name);
    }

    public void editIngredient() {
        ConsoleHelper.printHeader("SỬA NGUYÊN LIỆU");
        String id = ConsoleHelper.readLine("  Mã NVL: ").toUpperCase();
        Ingredient i = ingredientDAO.getIngredientById(id);
        if (i == null) {
            ConsoleHelper.printError("Không tìm thấy!");
            return;
        }
        System.out.println("  " + i);
        String v;
        v = ConsoleHelper.readLine("  Tên [" + i.getName() + "]: ");
        if (!v.isEmpty()) i.setName(v);
        v = ConsoleHelper.readLine("  Min Stock [" + i.getMinStockQty() + "]: ");
        if (!v.isEmpty()) i.setMinStockQty(Double.parseDouble(v));
        v = ConsoleHelper.readLine("  Giá nhập [" + String.format("%,.0f", i.getPricePerUnit()) + "]: ");
        if (!v.isEmpty()) i.setPricePerUnit(Double.parseDouble(v.replace(",", "")));
        ingredientDAO.updateIngredient(i);
        ConsoleHelper.printSuccess("Đã cập nhật: " + i.getName());
    }

    public void showRecipe() {
        ConsoleHelper.printHeader("CÔNG THỨC MÓN");
        String id = ConsoleHelper.readLine("  Mã món: ").toUpperCase();
        MenuItem item = menuItemDAO.getMenuItemById(id);
        if (item == null) {
            ConsoleHelper.printError("Không tìm thấy món!");
            return;
        }
        List<RecipeItem> recipe = recipeDAO.getRecipesByMenuItem(id);
        System.out.printf("%n  Công thức: %s%s%s  |  Giá bán: %,.0fd%n",
                ConsoleHelper.BOLD, item.getName(), ConsoleHelper.RESET, item.getPrice());
        ConsoleHelper.printSeparator();
        if (recipe.isEmpty()) {
            ConsoleHelper.printInfo("Chưa có công thức.");
            return;
        }
        System.out.printf("  %-8s %-24s %-7s %12s%n", "Mã NVL", "Tên NVL", "ĐVT", "Lượng/phần");
        double cost = 0;
        for (RecipeItem r : recipe) {
            Ingredient ing = ingredientDAO.getIngredientById(r.getIngredientId());
            if (ing != null) {
                System.out.printf("  %-8s %-24s %-7s %12.4f%n", ing.getId(), ing.getName(), ing.getUnit(), r.getQuantityNeeded());
                cost += r.getQuantityNeeded() * ing.getPricePerUnit();
            }
        }
        ConsoleHelper.printSeparator();
        System.out.printf("  Giá vốn ước tính: %,.0fd  |  Lãi gộp: %,.0fd  (%.1f%%)%n",
                cost, item.getPrice() - cost, (item.getPrice() - cost) / item.getPrice() * 100);
    }

    public void editRecipe() {
        ConsoleHelper.printHeader("CẬP NHẬT CÔNG THỨC");
        String menuId = ConsoleHelper.readLine("  Mã món: ").toUpperCase();
        if (menuItemDAO.getMenuItemById(menuId) == null) {
            ConsoleHelper.printError("Không tìm thấy món!");
            return;
        }
        System.out.println("  Thêm NVL vào công thức (nhập 'xong' để kết thúc):");
        while (true) {
            String ingId = ConsoleHelper.readLine("  Mã NVL: ").toUpperCase();
            if (ingId.equalsIgnoreCase("XONG") || ingId.isEmpty()) break;
            Ingredient ing = ingredientDAO.getIngredientById(ingId);
            if (ing == null) {
                ConsoleHelper.printError("Không tìm thấy NVL!");
                continue;
            }
            double qty = ConsoleHelper.readDouble("  Lượng cần/phần (" + ing.getUnit() + "): ");
            // Kiểm tra nếu đã có thì xóa cũ rồi thêm mới
            List<RecipeItem> existing = recipeDAO.getRecipesByMenuItem(menuId);
            boolean found = false;
            for (RecipeItem r : existing) {
                if (r.getIngredientId().equalsIgnoreCase(ingId)) {
                    recipeDAO.deleteRecipe(menuId, ingId);
                    recipeDAO.addRecipe(new RecipeItem(menuId, ingId, qty));
                    found = true;
                    break;
                }
            }
            if (!found) {
                recipeDAO.addRecipe(new RecipeItem(menuId, ingId, qty));
            }
            ConsoleHelper.printSuccess("Cập nhật: " + ing.getName() + " = " + qty + " " + ing.getUnit());
        }
    }

    /** Trừ kho sau khi thanh toán */
    public void deductAfterOrder(Order order) {
        for (OrderItem oi : order.getItems()) {
            List<RecipeItem> recipes = recipeDAO.getRecipesByMenuItem(oi.getMenuItem().getId());
            for (RecipeItem r : recipes) {
                Ingredient ing = ingredientDAO.getIngredientById(r.getIngredientId());
                if (ing != null) {
                    double deduct = r.getQuantityNeeded() * oi.getQuantity();
                    ing.deductStock(deduct);
                    ingredientDAO.updateIngredient(ing);
                }
            }
        }
    }
}