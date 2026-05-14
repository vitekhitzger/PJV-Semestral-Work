package cz.cvut.fel.pjv.View;

import cz.cvut.fel.pjv.Controller.CraftingManager;
import cz.cvut.fel.pjv.Controller.GameManager;
import cz.cvut.fel.pjv.Model.Player;
import cz.cvut.fel.pjv.Model.Recipe;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

public class CraftingUI extends StackPane {

    private CraftingManager craftingManager;
    private GameManager gameManager;

    // Aktuální stav (Kdo zrovna craftí a co má vybráno)
    private Player currentPlayer;
    private Recipe selectedRecipe;

    // UI Komponenty pro pravou stranu (Detaily)
    private Label recipeNameLabel;
    private Label costLabel;
    private Label inventoryLabel;
    private Label feedbackLabel;
    private Button craftActionBtn;

    public CraftingUI(CraftingManager craftingManager, GameManager gameManager) {
        this.craftingManager = craftingManager;
        this.gameManager = gameManager;

        // See-through background setup
        this.setStyle("-fx-background-color: rgba(0, 0, 0, 0.85);");
        this.setPrefSize(1920, 1080);

        // Main HBox split with gap
        HBox splitLayout = new HBox(100);
        splitLayout.setAlignment(Pos.CENTER);

        splitLayout.setStyle("-fx-background-color: #222; -fx-padding: 50px; " +
                "-fx-border-color: #555; -fx-border-width: 4px; " +
                "-fx-border-radius: 10px; -fx-background-radius: 10px;");

        splitLayout.setMaxSize(900, 600);

        // ---------------------------
        // Left side of crafting panel
        // ---------------------------
        VBox leftSide = new VBox(20);
        leftSide.setAlignment(Pos.CENTER_LEFT);

        // Dynamic crafting option buttons generation
        Label titleLeft = new Label("RECIPES");
        titleLeft.setTextFill(Color.CYAN);
        titleLeft.setFont(new Font("Arial", 30));
        leftSide.getChildren().add(titleLeft);

        for (Recipe recipe : craftingManager.getAvailableRecipes()) {
            Button recipeBtn = new Button(recipe.getItemName());
            recipeBtn.setStyle("-fx-font-size: 20px; -fx-background-color: #444; -fx-text-fill: white;");
            recipeBtn.setPrefWidth(300);

            recipeBtn.setOnAction(event -> selectRecipe(recipe));

            leftSide.getChildren().add(recipeBtn);
        }

        // Exit title
        Label titleExit = new Label("Press [C] to exit");
        titleExit.setTextFill(Color.WHITE);
        titleExit.setFont(new Font("Arial", 20));
        leftSide.getChildren().add(titleExit);

        // ----------------------------
        // Right side of crafting panel
        // ----------------------------
        VBox rightSide = new VBox(20);
        rightSide.setAlignment(Pos.CENTER_LEFT);
        rightSide.setPrefWidth(500);

        // Right side labels
        recipeNameLabel = new Label("Select a recipe to view details...");
        recipeNameLabel.setTextFill(Color.YELLOW);
        recipeNameLabel.setFont(new Font("Arial", 30));

        costLabel = new Label("");
        costLabel.setTextFill(Color.WHITE);
        costLabel.setFont(new Font("Arial", 20));

        inventoryLabel = new Label("");
        inventoryLabel.setTextFill(Color.LIGHTGRAY);
        inventoryLabel.setFont(new Font("Arial", 20));

        feedbackLabel = new Label("");
        feedbackLabel.setFont(new Font("Arial", 20));

        craftActionBtn = new Button("CRAFT ITEM");
        craftActionBtn.setStyle("-fx-font-size: 24px; -fx-background-color: darkgreen; -fx-text-fill: white; -fx-font-weight: bold;");
        craftActionBtn.setPrefWidth(300);
        craftActionBtn.setDisable(true);

        // Crafting logic (Button visuals)
        craftActionBtn.setOnAction(event -> {
            if (selectedRecipe != null && currentPlayer != null) {
                boolean success = craftingManager.craftItem(currentPlayer, selectedRecipe);

                if (success) {
                    feedbackLabel.setTextFill(Color.LIGHTGREEN);
                    feedbackLabel.setText("Crafting successful!");
                } else {
                    feedbackLabel.setTextFill(Color.RED);
                    feedbackLabel.setText("Error: Not enough resources.");
                }

                updateUI(currentPlayer);
                selectRecipe(selectedRecipe);
            }
        });

        rightSide.getChildren().addAll(recipeNameLabel, costLabel, inventoryLabel, craftActionBtn, feedbackLabel);
        splitLayout.getChildren().addAll(leftSide, rightSide);
        this.getChildren().add(splitLayout);
    }

    /**
     * Volá se z Mainu při stisku C. Načte aktuálního hráče a resetuje zprávy.
     */
    public void updateUI(Player player) {
        this.currentPlayer = player;
        this.feedbackLabel.setText(""); // Smažeme staré hlášky

        if (selectedRecipe != null) {
            selectRecipe(selectedRecipe);
        }
    }

    /**
     * Vykreslí detaily vybraného receptu na pravé straně.
     */
    private void selectRecipe(Recipe recipe) {
        this.selectedRecipe = recipe;
        this.feedbackLabel.setText("");

        recipeNameLabel.setText(recipe.getItemName().toUpperCase());

        // Printing item cost
        String costText = "REQUIRED:\n";
        if (recipe.getIronCost() > 0) costText += "- Iron: " + recipe.getIronCost() + "\n";
        if (recipe.getCopperCost() > 0) costText += "- Copper: " + recipe.getCopperCost() + "\n";
        if (recipe.getCircuitCost() > 0) costText += "- Electronic Circuit: " + recipe.getCircuitCost() + "\n";
        if (recipe.getBatteryCost() > 0) costText += "- Battery: " + recipe.getBatteryCost() + "\n";
        costLabel.setText(costText);

        // Printing player inventory
        if (currentPlayer != null) {
            String invText = "IN YOUR BACKPACK:\n";
            invText += "- Iron: " + currentPlayer.getIronCount() + "\n";
            invText += "- Copper: " + currentPlayer.getCopperCount() + "\n";
            invText += "- Electronic Circuit: " + currentPlayer.getCircuitCount() + "\n";
            invText += "- Battery: " + currentPlayer.getBatteryCount() + "\n";
            invText += "- Fuel Cell: " + currentPlayer.getFuelCellCount() + "\n";
            invText += "- Engine Part: " + currentPlayer.getEnginePartCount() + "\n";
            invText += "- Navigation Chip: " + currentPlayer.getNavChipCount() + "\n";
            inventoryLabel.setText(invText);

            // Odjištění/Zajištění craftícího tlačítka
            if (craftingManager.canCraft(currentPlayer, recipe)) {
                craftActionBtn.setDisable(false);
                craftActionBtn.setStyle("-fx-font-size: 24px; -fx-background-color: #28a745; -fx-text-fill: white; -fx-font-weight: bold;");
            } else {
                craftActionBtn.setDisable(true);
                craftActionBtn.setStyle("-fx-font-size: 24px; -fx-background-color: #555; -fx-text-fill: gray; -fx-font-weight: bold;");
            }
        }
    }
}