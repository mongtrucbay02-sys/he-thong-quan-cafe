package dao;

import java.sql.*;
import java.util.*;
import model.MenuItem;
import model.Shift;
import util.DBConnection;

public class MenuItemDAO {

    public List<MenuItem> getAllMenuItems() {
        List<MenuItem> list = new ArrayList<>();
        String sql = "SELECT * FROM menu_item ORDER BY id";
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

    public MenuItem getMenuItemById(String id) {
        String sql = "SELECT * FROM menu_item WHERE id = ?";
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

    public List<MenuItem> getMenuByShift(Shift shift) {
        List<MenuItem> list = new ArrayList<>();
        String sql = "SELECT * FROM menu_item WHERE available_shifts LIKE ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + shift.name() + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean addMenuItem(MenuItem item) {
        String sql = "INSERT INTO menu_item "
                + "(id, name, category, price, description, available_shifts, available) "
                + "VALUES (?,?,?,?,?,?,?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, item.getId());
            ps.setString(2, item.getName());
            ps.setString(3, item.getCategory());
            ps.setDouble(4, item.getPrice());
            ps.setString(5, item.getDescription());
            ps.setString(6, shiftsToString(item.getAvailableShifts()));
            ps.setBoolean(7, item.isAvailable());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateMenuItem(MenuItem item) {
        String sql = "UPDATE menu_item SET name=?, category=?, price=?, description=?, "
                + "available_shifts=?, available=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, item.getName());
            ps.setString(2, item.getCategory());
            ps.setDouble(3, item.getPrice());
            ps.setString(4, item.getDescription());
            ps.setString(5, shiftsToString(item.getAvailableShifts()));
            ps.setBoolean(6, item.isAvailable());
            ps.setString(7, item.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteMenuItem(String id) {
        String sql = "DELETE FROM menu_item WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private MenuItem mapRow(ResultSet rs) throws SQLException {
        String id = rs.getString("id");
        String name = rs.getString("name");
        String category = rs.getString("category");
        double price = rs.getDouble("price");
        String description = rs.getString("description");
        String shiftsStr = rs.getString("available_shifts");
        Set<Shift> shifts = parseShifts(shiftsStr);
        MenuItem item = new MenuItem(id, name, category, price, description, shifts.toArray(new Shift[0]));
        item.setAvailable(rs.getBoolean("available"));
        return item;
    }

    private String shiftsToString(Set<Shift> shifts) {
        if (shifts == null || shifts.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (Shift s : shifts) {
            if (sb.length() > 0) sb.append(",");
            sb.append(s.name());
        }
        return sb.toString();
    }

    private Set<Shift> parseShifts(String str) {
        Set<Shift> set = EnumSet.noneOf(Shift.class);
        if (str == null || str.trim().isEmpty()) return set;
        for (String part : str.split(",")) {
            try {
                set.add(Shift.valueOf(part.trim()));
            } catch (IllegalArgumentException ignored) {}
        }
        return set;
    }
}