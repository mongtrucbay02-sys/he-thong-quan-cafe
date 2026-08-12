package model;

public class OrderItem {
    private final MenuItem menuItem;
    private int quantity;
    private final String note;
    private final double unitPrice;

    /**
     * Dùng khi tạo món mới trong order: chốt giá tại thời điểm thêm món.
     */
    public OrderItem(MenuItem menuItem, int quantity, String note) {
        this(menuItem, quantity, note, menuItem.getPrice());
    }

    /**
     * Dùng khi load order_items từ database để giữ đúng giá lịch sử.
     */
    public OrderItem(MenuItem menuItem, int quantity, String note, double unitPrice) {
        this.menuItem = menuItem;
        this.quantity = quantity;
        this.note = note == null ? "" : note;
        this.unitPrice = unitPrice;
    }

    public MenuItem getMenuItem() { return menuItem; }
    public int getQuantity() { return quantity; }
    public String getNote() { return note; }
    public double getUnitPrice() { return unitPrice; }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getSubtotal() {
        return unitPrice * quantity;
    }

    @Override
    public String toString() {
        String noteDisplay = note.isEmpty() ? "" : " (" + note + ")";
        return String.format(
                "  %-28s x%-3d  %,12.0fd%s",
                menuItem.getName(), quantity, getSubtotal(), noteDisplay
        );
    }
}
