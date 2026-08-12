package model;

import java.util.*;
import java.util.stream.Collectors;

public class MenuItem {
    private String id, name, category, description;
    private double price;
    private boolean available;
    private Set<Shift> availableShifts;

    public MenuItem(String id, String name, String category,
                    double price, String description, Shift... shifts) {
        this.id = id; this.name = name; this.category = category;
        this.price = price; this.description = description;
        this.available = true;
        this.availableShifts = (shifts.length == 0)
                ? EnumSet.allOf(Shift.class)
                : EnumSet.copyOf(Arrays.asList(shifts));
    }

    public String  getId()          { return id; }
    public String  getName()        { return name; }
    public String  getCategory()    { return category; }
    public double  getPrice()       { return price; }
    public boolean isAvailable()    { return available; }
    public String  getDescription() { return description; }
    public Set<Shift> getAvailableShifts() { return availableShifts; }

    public void setName(String v)           { this.name = v; }
    public void setCategory(String v)       { this.category = v; }
    public void setPrice(double v)          { this.price = v; }
    public void setAvailable(boolean v)     { this.available = v; }
    public void setDescription(String v)    { this.description = v; }
    public void setAvailableShifts(Set<Shift> v) { this.availableShifts = v; }

    public boolean isAvailableInShift(Shift s) { return availableShifts.contains(s); }

    public String getShiftDisplay() {
        return availableShifts.stream().map(Shift::getName).collect(Collectors.joining(", "));
    }

    @Override
    public String toString() {
        return String.format("[%-5s] %-26s | %-13s | %,9.0fd | %s",
                id, name, category, price, getShiftDisplay());
    }
}
