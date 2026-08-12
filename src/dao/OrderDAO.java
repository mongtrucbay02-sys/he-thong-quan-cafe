package dao;

import model.Order;
import model.OrderItem;
import model.Shift;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderDAO {

    public List<Order> getAllOrders() {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT * FROM orders ORDER BY order_time DESC";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            OrderItemDAO itemDAO = new OrderItemDAO();
            while (rs.next()) {
                Order order = mapRow(rs);
                order.getItems().addAll(itemDAO.getItemsByOrderId(order.getOrderId()));
                list.add(order);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Order getOrderById(String orderId) {
        String sql = "SELECT * FROM orders WHERE order_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Order order = mapRow(rs);
                    OrderItemDAO itemDAO = new OrderItemDAO();
                    order.getItems().addAll(itemDAO.getItemsByOrderId(orderId));
                    return order;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean isTableHavingActiveOrder(int tableNumber) {
        String sql = "SELECT COUNT(*) FROM orders "
                + "WHERE table_number = ? AND status = 'DANG_PHUC_VU'";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, tableNumber);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public Order getActiveOrderByTable(int tableNumber) {
        String sql = "SELECT * FROM orders "
                + "WHERE table_number = ? AND status = 'DANG_PHUC_VU'";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, tableNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Order order = mapRow(rs);
                    OrderItemDAO itemDAO = new OrderItemDAO();
                    order.getItems().addAll(itemDAO.getItemsByOrderId(order.getOrderId()));
                    return order;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Tạo order trong transaction và sinh HDxxxx dựa trên dữ liệu hiện có.
     * SERIALIZABLE + UPDLOCK/HOLDLOCK giúp giảm nguy cơ hai request lấy cùng một mã.
     */
    public boolean createOrder(Order order) {
        String sqlOrder = "INSERT INTO orders "
                + "(order_id, table_number, staff_name, shift, order_time, status, "
                + "payment_method, discount_pct, total_amount) "
                + "VALUES (?,?,?,?,?,?,?,?,?)";
        String sqlItem = "INSERT INTO order_items "
                + "(order_id, menu_item_id, quantity, unit_price, note) "
                + "VALUES (?,?,?,?,?)";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
            conn.setAutoCommit(false);

            if (order.getOrderId() == null || order.getOrderId().trim().isEmpty()) {
                order.setOrderId(generateNextOrderId(conn));
            }

            double total = order.getTotal();

            try (PreparedStatement psOrder = conn.prepareStatement(sqlOrder);
                 PreparedStatement psItem = conn.prepareStatement(sqlItem)) {
                psOrder.setString(1, order.getOrderId());
                psOrder.setInt(2, order.getTableNumber());
                psOrder.setString(3, order.getStaffName());
                psOrder.setString(4, order.getShift().name());
                psOrder.setTimestamp(5, Timestamp.valueOf(order.getCreatedAt()));
                psOrder.setString(6, order.getStatus().name());
                psOrder.setString(7, order.getPaymentMethod());
                psOrder.setDouble(8, order.getDiscountPct());
                psOrder.setDouble(9, total);
                psOrder.executeUpdate();

                for (OrderItem item : order.getItems()) {
                    psItem.setString(1, order.getOrderId());
                    psItem.setString(2, item.getMenuItem().getId());
                    psItem.setInt(3, item.getQuantity());
                    psItem.setDouble(4, item.getUnitPrice());
                    psItem.setString(5, item.getNote());
                    psItem.addBatch();
                }
                psItem.executeBatch();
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

    public boolean updateOrder(Order order) {
        String sqlOrder = "UPDATE orders SET table_number=?, staff_name=?, shift=?, "
                + "status=?, payment_method=?, discount_pct=?, total_amount=? WHERE order_id=?";
        String sqlDeleteItems = "DELETE FROM order_items WHERE order_id=?";
        String sqlInsertItem = "INSERT INTO order_items "
                + "(order_id, menu_item_id, quantity, unit_price, note) VALUES (?,?,?,?,?)";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement psOrder = conn.prepareStatement(sqlOrder);
                 PreparedStatement psDelete = conn.prepareStatement(sqlDeleteItems);
                 PreparedStatement psInsert = conn.prepareStatement(sqlInsertItem)) {

                psOrder.setInt(1, order.getTableNumber());
                psOrder.setString(2, order.getStaffName());
                psOrder.setString(3, order.getShift().name());
                psOrder.setString(4, order.getStatus().name());
                psOrder.setString(5, order.getPaymentMethod());
                psOrder.setDouble(6, order.getDiscountPct());
                psOrder.setDouble(7, order.getTotal());
                psOrder.setString(8, order.getOrderId());
                psOrder.executeUpdate();

                psDelete.setString(1, order.getOrderId());
                psDelete.executeUpdate();

                for (OrderItem item : order.getItems()) {
                    psInsert.setString(1, order.getOrderId());
                    psInsert.setString(2, item.getMenuItem().getId());
                    psInsert.setInt(3, item.getQuantity());
                    psInsert.setDouble(4, item.getUnitPrice());
                    psInsert.setString(5, item.getNote());
                    psInsert.addBatch();
                }
                psInsert.executeBatch();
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

    public boolean updateOrderStatus(
            String orderId,
            Order.Status status,
            String paymentMethod,
            double discountPct,
            double totalAmount
    ) {
        String sql = "UPDATE orders SET status=?, payment_method=?, "
                + "discount_pct=?, total_amount=? WHERE order_id=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setString(2, paymentMethod);
            ps.setDouble(3, discountPct);
            ps.setDouble(4, totalAmount);
            ps.setString(5, orderId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteOrder(String orderId) {
        OrderItemDAO itemDAO = new OrderItemDAO();
        if (!itemDAO.deleteByOrderId(orderId)) {
            return false;
        }

        String sql = "DELETE FROM orders WHERE order_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, orderId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private String generateNextOrderId(Connection conn) throws SQLException {
        String sql = "SELECT ISNULL(MAX(TRY_CAST(SUBSTRING(order_id, 3, 18) AS INT)), 0) + 1 "
                + "FROM orders WITH (UPDLOCK, HOLDLOCK) WHERE order_id LIKE 'HD%'";

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (!rs.next()) {
                throw new SQLException("Không thể sinh mã hóa đơn mới.");
            }
            return String.format("HD%04d", rs.getInt(1));
        }
    }

    private Order mapRow(ResultSet rs) throws SQLException {
        int tableNumber = rs.getInt("table_number");
        String staffName = rs.getString("staff_name");
        Shift shift = Shift.valueOf(rs.getString("shift"));

        Order order = new Order(tableNumber, staffName, shift);
        order.setOrderId(rs.getString("order_id"));
        order.setCreatedAt(rs.getTimestamp("order_time").toLocalDateTime());
        order.setStatus(Order.Status.valueOf(rs.getString("status")));
        order.setPaymentMethod(rs.getString("payment_method"));
        order.setDiscountPct(rs.getDouble("discount_pct"));
        return order;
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
