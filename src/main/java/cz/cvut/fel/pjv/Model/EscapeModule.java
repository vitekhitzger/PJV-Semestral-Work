package cz.cvut.fel.pjv.Model;

public class EscapeModule extends GameObject {

    private String requiredItemName = "None";
    private int requiredItemAmount = 0;

    public EscapeModule(double x, double y) {
        super(x, y, 100, 100);
    }

    public void setRequirement(String itemName, int amount) {
        this.requiredItemName = itemName;
        this.requiredItemAmount = amount;
    }

    public String getRequiredItemName() { return requiredItemName; }
    public int getRequiredItemAmount() { return requiredItemAmount; }
}