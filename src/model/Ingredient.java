package model;

public class Ingredient {
    private String id, name, unit;
    private double stockQty, minStockQty, pricePerUnit;

    public Ingredient(String id, String name, String unit,
                      double stockQty, double minStockQty, double pricePerUnit) {
        this.id = id; this.name = name; this.unit = unit;
        this.stockQty = stockQty; this.minStockQty = minStockQty;
        this.pricePerUnit = pricePerUnit;
    }

    public String getId()           { return id; }
    public String getName()         { return name; }
    public String getUnit()         { return unit; }
    public double getStockQty()     { return stockQty; }
    public double getMinStockQty()  { return minStockQty; }
    public double getPricePerUnit() { return pricePerUnit; }

    public void setName(String v)           { this.name = v; }
    public void setUnit(String v)           { this.unit = v; }
    public void setStockQty(double v)       { this.stockQty = v; }
    public void setMinStockQty(double v)    { this.minStockQty = v; }
    public void setPricePerUnit(double v)   { this.pricePerUnit = v; }

    public void addStock(double qty)    { this.stockQty += qty; }
    public void deductStock(double qty) { this.stockQty = Math.max(0, this.stockQty - qty); }

    public boolean isLowStock()   { return stockQty > 0 && stockQty <= minStockQty; }
    public boolean isOutOfStock() { return stockQty <= 0; }

    @Override
    public String toString() {
        String flag = isOutOfStock() ? " [HẾT KHO]" : isLowStock() ? " [SẮP HẾT]" : "";
        return String.format("[%-6s] %-22s | %-7s | Tồn:%8.2f | Min:%6.2f | %,.0fd/%s%s",
                id, name, unit, stockQty, minStockQty, pricePerUnit, unit, flag);
    }
}
