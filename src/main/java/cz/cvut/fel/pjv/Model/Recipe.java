package cz.cvut.fel.pjv.Model;

/**
 * Represents a single crafting recipe, defining the costs in raw materials
 * and intermediate components.
 */
public class Recipe {
    private String itemName;
    private int ironCost;
    private int copperCost;
    private int circuitCost;
    private int batteryCost;

    public Recipe(String itemName, int ironCost, int copperCost, int circuitCost, int batteryCost) {
        this.itemName = itemName;
        this.ironCost = ironCost;
        this.copperCost = copperCost;
        this.circuitCost = circuitCost;
        this.batteryCost = batteryCost;
    }

    public String getItemName() { return itemName; }
    public int getIronCost() { return ironCost; }
    public int getCopperCost() { return copperCost; }
    public int getCircuitCost() { return circuitCost; }
    public int getBatteryCost() { return batteryCost; }
}