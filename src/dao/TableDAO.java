package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Table;
import util.DBConnection;

public class TableDAO {

    public List<Table> getAllTables() {
        List<Table> list = new ArrayList<>();
        String sql = "SELECT * FROM cafe_table ORDER BY table_number";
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

    public Table getTableByNumber(int number) {
        String sql = "SELECT * FROM cafe_table WHERE table_number = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, number);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean addTable(Table table) {
        String sql = "INSERT INTO cafe_table (table_number, capacity, status, note) VALUES (?,?,?,?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, table.getTableNumber());
            ps.setInt(2, table.getCapacity());
            ps.setString(3, statusToSql(table.getStatus()));
            ps.setString(4, table.getNote());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateTable(Table table) {
        String sql = "UPDATE cafe_table SET capacity=?, status=?, note=? WHERE table_number=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, table.getCapacity());
            ps.setString(2, statusToSql(table.getStatus()));
            ps.setString(3, table.getNote());
            ps.setInt(4, table.getTableNumber());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteTable(int tableNumber) {
        String sql = "DELETE FROM cafe_table WHERE table_number = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, tableNumber);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ⭐ Chuyển Java enum → SQL enum
    private String statusToSql(Table.Status status) {
        switch (status) {
            case TRONG:     return "TRONG";
            case CO_KHACH:  return "CO_NGUOI";   // key mapping
            case DAT_TRUOC: return "DA_DAT";     // key mapping
            default:        return "TRONG";
        }
    }

    // ⭐ Chuyển SQL enum → Java enum
    private Table.Status statusFromSql(String dbStatus) {
        switch (dbStatus) {
            case "TRONG":    return Table.Status.TRONG;
            case "CO_NGUOI": return Table.Status.CO_KHACH;
            case "DA_DAT":   return Table.Status.DAT_TRUOC;
            default:         return Table.Status.TRONG;
        }
    }

    private Table mapRow(ResultSet rs) throws SQLException {
        Table t = new Table(rs.getInt("table_number"), rs.getInt("capacity"));
        String dbStatus = rs.getString("status");
        t.setStatus(statusFromSql(dbStatus));
        String note = rs.getString("note");
        t.setNote(note == null ? "" : note);
        return t;
    }
}