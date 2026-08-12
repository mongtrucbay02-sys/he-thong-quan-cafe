package dao;

import model.Shift;
import model.WorkSchedule;
import util.DBConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class WorkScheduleDAO {

    public List<WorkSchedule> getAllSchedules() {
        List<WorkSchedule> list = new ArrayList<>();
        String sql = "SELECT * FROM work_schedule ORDER BY work_date DESC, id";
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

    public WorkSchedule getScheduleById(int id) {
        String sql = "SELECT * FROM work_schedule WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<WorkSchedule> getSchedulesByDate(LocalDate date) {
        List<WorkSchedule> list = new ArrayList<>();
        String sql = "SELECT * FROM work_schedule WHERE work_date = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(date));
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

    public boolean addSchedule(WorkSchedule ws) {
        String sql = "INSERT INTO work_schedule (staff_id, staff_name, work_date, shift, checked_in, checked_out) VALUES (?,?,?,?,?,?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, ws.getStaffId());
            ps.setString(2, ws.getStaffName());
            ps.setDate(3, Date.valueOf(ws.getDate()));
            ps.setString(4, ws.getShift().name());
            ps.setBoolean(5, ws.isCheckedIn());
            ps.setBoolean(6, ws.isCheckedOut());
            int affected = ps.executeUpdate();
            if (affected > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) ws.setId(keys.getInt(1));
                }
            }
            return affected > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ⭐ Sửa update: thêm checked_in, checked_out
    public boolean updateSchedule(WorkSchedule ws) {
        String sql = "UPDATE work_schedule SET staff_id=?, staff_name=?, work_date=?, shift=?, checked_in=?, checked_out=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ws.getStaffId());
            ps.setString(2, ws.getStaffName());
            ps.setDate(3, Date.valueOf(ws.getDate()));
            ps.setString(4, ws.getShift().name());
            ps.setBoolean(5, ws.isCheckedIn());
            ps.setBoolean(6, ws.isCheckedOut());
            ps.setInt(7, ws.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteSchedule(int id) {
        String sql = "DELETE FROM work_schedule WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Xóa toàn bộ lịch làm việc của 1 nhân viên (dùng trước khi xóa hẳn nhân viên đó)
    public boolean deleteAllByStaffId(String staffId) {
        String sql = "DELETE FROM work_schedule WHERE staff_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, staffId);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ⭐ mapRow phải đọc cả checked_in, checked_out
    private WorkSchedule mapRow(ResultSet rs) throws SQLException {
        WorkSchedule ws = new WorkSchedule(
                rs.getString("staff_id"),
                rs.getString("staff_name"),
                rs.getDate("work_date").toLocalDate(),
                Shift.valueOf(rs.getString("shift"))
        );
        ws.setId(rs.getInt("id"));
        ws.setCheckedIn(rs.getBoolean("checked_in"));
        ws.setCheckedOut(rs.getBoolean("checked_out"));
        return ws;
    }
}