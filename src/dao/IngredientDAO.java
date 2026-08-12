package dao;

import model.Ingredient;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class IngredientDAO {

    public List<Ingredient> getAllIngredients() {
        List<Ingredient> list = new ArrayList<>();
        String sql = "SELECT * FROM ingredient ORDER BY id";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Ingredient getIngredientById(String id) {
        String sql = "SELECT * FROM ingredient WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean addIngredient(Ingredient ingredient) {
        String sql = "INSERT INTO ingredient (id, name, unit, stock_quantity, min_stock, unit_price) VALUES (?,?,?,?,?,?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ingredient.getId());
            ps.setString(2, ingredient.getName());
            ps.setString(3, ingredient.getUnit());
            ps.setDouble(4, ingredient.getStockQty());
            ps.setDouble(5, ingredient.getMinStockQty());
            ps.setDouble(6, ingredient.getPricePerUnit());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateIngredient(Ingredient ingredient) {
        String sql = "UPDATE ingredient SET name=?, unit=?, stock_quantity=?, min_stock=?, unit_price=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ingredient.getName());
            ps.setString(2, ingredient.getUnit());
            ps.setDouble(3, ingredient.getStockQty());
            ps.setDouble(4, ingredient.getMinStockQty());
            ps.setDouble(5, ingredient.getPricePerUnit());
            ps.setString(6, ingredient.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteIngredient(String id) {
        String sql = "DELETE FROM ingredient WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private Ingredient mapRow(ResultSet rs) throws SQLException {
        return new Ingredient(
                rs.getString("id"),
                rs.getString("name"),
                rs.getString("unit"),
                rs.getDouble("stock_quantity"),
                rs.getDouble("min_stock"),
                rs.getDouble("unit_price")
        );
    }
}