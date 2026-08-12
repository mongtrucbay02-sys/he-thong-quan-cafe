package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Order {
    public enum Status { DANG_PHUC_VU, DA_THANH_TOAN, HUY }

    private String        orderId;
    private int           tableNumber;
    private List<OrderItem> items = new ArrayList<>();
    private LocalDateTime createdAt;
    private Status        status;
    private String        staffName;
    private Shift         shift;
    private String        paymentMethod = "";
    private double        discountPct   = 0;

    public Order(int tableNumber, String staffName, Shift shift) {
        // Mã hóa đơn được sinh trong OrderDAO ngay trước khi INSERT.
        this.orderId     = null;
        this.tableNumber = tableNumber;
        this.staffName   = staffName;
        this.shift       = shift;
        this.createdAt   = LocalDateTime.now();
        this.status      = Status.DANG_PHUC_VU;
    }

    public String   getOrderId()      { return orderId; }
    public int      getTableNumber()  { return tableNumber; }
    public List<OrderItem> getItems() { return items; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public Status   getStatus()       { return status; }
    public String   getStaffName()    { return staffName; }
    public Shift    getShift()        { return shift; }
    public String   getPaymentMethod(){ return paymentMethod; }
    public double   getDiscountPct()  { return discountPct; }

    // Setter bổ sung cho DAO
    public void setOrderId(String orderId)      { this.orderId = orderId; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public void setStatus(Status s)             { this.status = s; }
    public void setPaymentMethod(String m)      { this.paymentMethod = m; }
    public void setDiscountPct(double d)        { this.discountPct = d; }

    public void addItem(OrderItem item) {
        for (OrderItem e : items) {
            if (e.getMenuItem().getId().equals(item.getMenuItem().getId())) {
                e.setQuantity(e.getQuantity() + item.getQuantity());
                return;
            }
        }
        items.add(item);
    }

    public boolean removeItem(String menuItemId) {
        return items.removeIf(i -> i.getMenuItem().getId().equalsIgnoreCase(menuItemId));
    }

    public double getSubtotal() {
        return items.stream().mapToDouble(OrderItem::getSubtotal).sum();
    }

    public double getTotal() {
        return getSubtotal() * (1 - discountPct / 100.0);
    }

    public String getCreatedAtFormatted() {
        return createdAt.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }

    public String getStatusDisplay() {
        switch (status) {
            case DANG_PHUC_VU:  return "Đang phục vụ";
            case DA_THANH_TOAN: return "Đã thanh toán";
            case HUY:           return "Đã hủy";
            default: return "";
        }
    }

    @Override
    public String toString() {
        return String.format("[%s] Bàn %-3d | %-14s | %s | NV: %-15s | Ca: %-9s | %,.0fd",
                orderId, tableNumber, getStatusDisplay(),
                getCreatedAtFormatted(), staffName, shift.getName(), getTotal());
    }
}