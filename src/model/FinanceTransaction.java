package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class FinanceTransaction {
    public enum Type { THU, CHI }

    public enum Category {
        BAN_HANG    ("Bán hàng",             Type.THU),
        THU_KHAC    ("Thu khác",              Type.THU),
        NGUYEN_LIEU ("Nhập nguyên liệu",      Type.CHI),
        TIEN_LUONG  ("Tiền lương",            Type.CHI),
        TIEN_THUE   ("Tiền thuê mặt bằng",   Type.CHI),
        DIEN_NUOC   ("Điện nước",             Type.CHI),
        THIET_BI    ("Thiết bị / sửa chữa",  Type.CHI),
        MARKETING   ("Marketing",             Type.CHI),
        CHI_KHAC    ("Chi khác",              Type.CHI);

        private final String name;
        private final Type   type;
        Category(String name, Type type) { this.name = name; this.type = type; }
        public String getName() { return name; }
        public Type   getType() { return type; }
    }

    private static int counter = 1;
    private int             id;               // ID tự động từ DB
    private String          txId, note, createdBy, relatedOrderId;
    private Type            type;
    private Category        category;
    private double          amount;
    private LocalDateTime   createdAt;

    public FinanceTransaction(Type type, Category category,
                              double amount, String note, String createdBy) {
        this.txId      = String.format("TC%05d", counter++);
        this.type      = type;
        this.category  = category;
        this.amount    = amount;
        this.note      = note;
        this.createdBy = createdBy;
        this.createdAt = LocalDateTime.now();
    }

    // Getter/Setter
    public int    getId()            { return id; }
    public void   setId(int id)      { this.id = id; }
    public String getTxId()          { return txId; }
    public Type   getType()          { return type; }
    public Category getCategory()    { return category; }
    public double getAmount()        { return amount; }
    public String getNote()          { return note; }
    public String getCreatedBy()     { return createdBy; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void   setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public String getRelatedOrderId() { return relatedOrderId; }
    public void   setRelatedOrderId(String v) { this.relatedOrderId = v; }

    public String getCreatedAtFormatted() {
        return createdAt.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }

    @Override
    public String toString() {
        String sign = type == Type.THU ? "+" : "-";
        return String.format("[%s] %s | %-22s | %-25s | %s%,.0fd",
                txId, getCreatedAtFormatted(), category.getName(),
                note.length() > 25 ? note.substring(0,23)+".." : note,
                sign, amount);
    }
}