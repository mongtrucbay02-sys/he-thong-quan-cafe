package model;

import java.time.LocalTime;

public enum Shift {
    CA_SANG  ("Ca Sáng",  "06:00-14:00", 6,  14),
    CA_CHIEU ("Ca Chiều", "14:00-20:00", 14, 20),
    CA_TOI   ("Ca Tối",   "20:00-24:00", 20, 24);

    private final String name, timeRange;
    private final int startHour, endHour;

    Shift(String name, String timeRange, int startHour, int endHour) {
        this.name = name; this.timeRange = timeRange;
        this.startHour = startHour; this.endHour = endHour;
    }

    public String getName()      { return name; }
    public String getTimeRange() { return timeRange; }

    public static Shift getCurrentShift() {
        int h = LocalTime.now().getHour();
        if (h >= 6  && h < 14) return CA_SANG;
        if (h >= 14 && h < 20) return CA_CHIEU;
        return CA_TOI;
    }

    @Override
    public String toString() { return name + " (" + timeRange + ")"; }
}
