package model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class WorkSchedule {
    private int id;
    private String staffId;
    private String staffName;
    private LocalDate date;
    private Shift shift;
    private boolean checkedIn;
    private boolean checkedOut;

    public WorkSchedule(String staffId, String staffName, LocalDate date, Shift shift) {
        this.staffId = staffId;
        this.staffName = staffName;
        this.date = date;
        this.shift = shift;
        this.checkedIn = false;
        this.checkedOut = false;
    }

    // Getters
    public int getId() { return id; }
    public String getStaffId() { return staffId; }
    public String getStaffName() { return staffName; }
    public LocalDate getDate() { return date; }
    public Shift getShift() { return shift; }
    public boolean isCheckedIn() { return checkedIn; }
    public boolean isCheckedOut() { return checkedOut; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setStaffId(String staffId) { this.staffId = staffId; }
    public void setStaffName(String staffName) { this.staffName = staffName; }
    public void setDate(LocalDate date) { this.date = date; }
    public void setShift(Shift shift) { this.shift = shift; }
    public void setCheckedIn(boolean checkedIn) { this.checkedIn = checkedIn; }
    public void setCheckedOut(boolean checkedOut) { this.checkedOut = checkedOut; }

    public void checkIn() { this.checkedIn = true; }
    public void checkOut() { this.checkedOut = true; }

    public String getDateFormatted() {
        return date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

    public String getStatus() {
        if (checkedIn && checkedOut) return "✅ Đã check-out";
        if (checkedIn) return "🟢 Đã check-in";
        return "⏳ Chưa check-in";
    }

    @Override
    public String toString() {
        return String.format("%s - %s - %s - %s", staffName, shift.getName(), getDateFormatted(), getStatus());
    }
}