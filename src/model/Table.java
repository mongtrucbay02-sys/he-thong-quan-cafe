package model;

public class Table {
    public enum Status { TRONG, CO_KHACH, DAT_TRUOC }

    private int    tableNumber;
    private int    capacity;
    private Status status = Status.TRONG;
    private String note   = "";

    public Table(int tableNumber, int capacity) {
        this.tableNumber = tableNumber; this.capacity = capacity;
    }

    public int    getTableNumber() { return tableNumber; }
    public int    getCapacity()    { return capacity; }
    public Status getStatus()      { return status; }
    public String getNote()        { return note; }

    public void setCapacity(int v) { this.capacity = v; }
    public void setStatus(Status v){ this.status = v; }
    public void setNote(String v)  { this.note = v; }

    public String getStatusDisplay() {
        switch (status) {
            case TRONG:     return "Trống";
            case CO_KHACH:  return "Có khách";
            case DAT_TRUOC: return "Đặt trước";
            default: return "";
        }
    }
}
