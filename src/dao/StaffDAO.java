package dao;

import model.Staff;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StaffDAO {

    public List<Staff> getAllStaff() {
        List<Staff> list = new ArrayList<>();
        String sql = "SELECT * FROM staff ORDER BY id";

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

    public Staff getStaffById(String id) {
        String sql = "SELECT * FROM staff WHERE id = ?";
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

    public Staff getStaffByUsername(String username) {
        String sql = "SELECT * FROM staff WHERE username = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Thêm nhân viên và sinh mã NVxxx trong cùng transaction.
     * Không dùng static counter nên restart ứng dụng không làm trùng mã.
     */
    public boolean addStaff(Staff staff) {
        String sql = "INSERT INTO staff "
                + "(id, name, username, password, role, phone, salary, active) "
                + "VALUES (?,?,?,?,?,?,?,?)";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
            conn.setAutoCommit(false);

            if (staff.getId() == null || staff.getId().trim().isEmpty()) {
                staff.setId(generateNextStaffId(conn));
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, staff.getId());
                ps.setString(2, staff.getName());
                ps.setString(3, staff.getUsername());
                ps.setString(4, staff.getPassword());
                ps.setString(5, staff.getRole().name());
                ps.setString(6, staff.getPhone());
                ps.setDouble(7, staff.getBaseSalary());
                ps.setBoolean(8, staff.isActive());
                ps.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            rollbackQuietly(conn);
            e.printStackTrace();
            return false;
        } finally {
            closeQuietly(conn);
        }
    }

    public boolean updateStaff(Staff staff) {
        String sql = "UPDATE staff SET name=?, username=?, password=?, role=?, "
                + "phone=?, salary=?, active=? WHERE id=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, staff.getName());
            ps.setString(2, staff.getUsername());
            ps.setString(3, staff.getPassword());
            ps.setString(4, staff.getRole().name());
            ps.setString(5, staff.getPhone());
            ps.setDouble(6, staff.getBaseSalary());
            ps.setBoolean(7, staff.isActive());
            ps.setString(8, staff.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /** Xóa mềm để giữ lịch sử order/ca làm việc. */
    public boolean deleteStaff(String id) {
        String sql = "UPDATE staff SET active = 0 WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /** Xóa cứng; có thể thất bại nếu nhân viên đang được dữ liệu khác tham chiếu. */
    public boolean forceDeleteStaff(String id) {
        String sql = "DELETE FROM staff WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private String generateNextStaffId(Connection conn) throws SQLException {
        String sql = "SELECT ISNULL(MAX(TRY_CAST(SUBSTRING(id, 3, 18) AS INT)), 0) + 1 "
                + "FROM staff WITH (UPDLOCK, HOLDLOCK) WHERE id LIKE 'NV%'";

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (!rs.next()) {
                throw new SQLException("Không thể sinh mã nhân viên mới.");
            }
            return String.format("NV%03d", rs.getInt(1));
        }
    }

    private Staff mapRow(ResultSet rs) throws SQLException {
        Staff staff = new Staff(
                rs.getString("id"),
                rs.getString("name"),
                rs.getString("username"),
                rs.getString("password"),
                Staff.Role.valueOf(rs.getString("role")),
                rs.getString("phone"),
                rs.getDouble("salary")
        );
        staff.setActive(rs.getBoolean("active"));
        return staff;
    }

    private void rollbackQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
            }
        }
    }

    private void closeQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException ignored) {
            }
        }
    }
}
