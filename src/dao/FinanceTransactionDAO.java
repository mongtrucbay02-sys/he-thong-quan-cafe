package dao;

import model.FinanceTransaction;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FinanceTransactionDAO {

    public List<FinanceTransaction> getAllTransactions() {
        List<FinanceTransaction> list = new ArrayList<>();
        String sql = "SELECT * FROM finance_transaction ORDER BY created_date DESC";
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

    public List<FinanceTransaction> getTransactionsByType(FinanceTransaction.Type type) {
        List<FinanceTransaction> list = new ArrayList<>();
        String sql = "SELECT * FROM finance_transaction WHERE type = ? ORDER BY created_date DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, type.name());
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

    public boolean addTransaction(FinanceTransaction tx) {
        String sql = "INSERT INTO finance_transaction (type, category, amount, description, created_by, created_date) VALUES (?,?,?,?,?,?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tx.getType().name());
            ps.setString(2, tx.getCategory().name());
            ps.setDouble(3, tx.getAmount());
            ps.setString(4, tx.getNote());
            ps.setString(5, tx.getCreatedBy());
            ps.setTimestamp(6, Timestamp.valueOf(tx.getCreatedAt()));
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteTransaction(int id) {
        String sql = "DELETE FROM finance_transaction WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private FinanceTransaction mapRow(ResultSet rs) throws SQLException {
        FinanceTransaction tx = new FinanceTransaction(
                FinanceTransaction.Type.valueOf(rs.getString("type")),
                FinanceTransaction.Category.valueOf(rs.getString("category")),
                rs.getDouble("amount"),
                rs.getString("description"),
                rs.getString("created_by")
        );
        // Cần có setId và setCreatedAt trong model FinanceTransaction
        // Nếu chưa có, hãy thêm vào model.
        tx.setId(rs.getInt("id"));
        tx.setCreatedAt(rs.getTimestamp("created_date").toLocalDateTime());
        return tx;
    }
}