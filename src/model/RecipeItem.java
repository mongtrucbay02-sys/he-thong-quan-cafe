package model;

public class RecipeItem {
    private String menuItemId, ingredientId;
    private double quantityNeeded;

    public RecipeItem(String menuItemId, String ingredientId, double quantityNeeded) {
        this.menuItemId = menuItemId;
        this.ingredientId = ingredientId;
        this.quantityNeeded = quantityNeeded;
    }

    public String getMenuItemId()     { return menuItemId; }
    public String getIngredientId()   { return ingredientId; }
    public double getQuantityNeeded() { return quantityNeeded; }
    public void   setQuantityNeeded(double v) { this.quantityNeeded = v; }
}
