package dao;

import model.RecipeItem;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RecipeDAO {

    public List<RecipeItem> getRecipesByMenuItem(String menuItemId) {
        List<RecipeItem> list = new ArrayList<>();
        String sql = "SELECT * FROM recipe WHERE menu_item_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, menuItemId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new RecipeItem(
                            rs.getString("menu_item_id"),
                            rs.getString("ingredient_id"),
                            rs.getDouble("quantity")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean addRecipe(RecipeItem recipe) {
        String sql = "INSERT INTO recipe (menu_item_id, ingredient_id, quantity) VALUES (?,?,?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, recipe.getMenuItemId());
            ps.setString(2, recipe.getIngredientId());
            ps.setDouble(3, recipe.getQuantityNeeded());   // <-- sửa ở đây
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteRecipe(String menuItemId, String ingredientId) {
        String sql = "DELETE FROM recipe WHERE menu_item_id = ? AND ingredient_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, menuItemId);
            ps.setString(2, ingredientId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteAllByMenuItem(String menuItemId) {
        String sql = "DELETE FROM recipe WHERE menu_item_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, menuItemId);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Đếm số công thức đang dùng 1 nguyên liệu (để cảnh báo trước khi xóa)
    public int countByIngredient(String ingredientId) {
        String sql = "SELECT COUNT(*) FROM recipe WHERE ingredient_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ingredientId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    // Xóa toàn bộ công thức đang tham chiếu 1 nguyên liệu (dùng trước khi xóa nguyên liệu đó)
    public boolean deleteAllByIngredient(String ingredientId) {
        String sql = "DELETE FROM recipe WHERE ingredient_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ingredientId);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}