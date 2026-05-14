package cz.cvut.fel.pjv.View;

import cz.cvut.fel.pjv.Controller.CraftingManager;
import cz.cvut.fel.pjv.Controller.GameManager;
import cz.cvut.fel.pjv.Model.Player;
import cz.cvut.fel.pjv.Model.Recipe;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

/**
 * Overlay user interface element allowing the player to view and craft items.
 */
public class CraftingUI extends StackPane {

    private final CraftingManager craftingManager;
    private final GameManager gameManager;

    // Current state (who is crafting and what is selected)
    private Player currentPlayer;
    private Recipe selectedRecipe;

    private final Label recipeNameLabel;
    private final Label costLabel;
    private final Label inventoryLabel;
    private final Label feedbackLabel;
    private final Button craftActionBtn;

    /**
     * Constructs the CraftingUI layout.
     *
     * @param craftingManager The manager providing recipes and logic.
     * @param gameManager The main game manager coordinating the state.
     */
    public CraftingUI(CraftingManager craftingManager, GameManager gameManager) {
        this.craftingManager = craftingManager;
        this.gameManager = gameManager;

        this.setStyle("-fx-background-color: rgba(0, 0, 0, 0.85);");
        this.setPrefSize(1920, 1080);

        HBox splitLayout = new HBox(100);
        splitLayout.setAlignment(Pos.CENTER);
        splitLayout.setStyle("-fx-background-color: #222; -fx-padding: 50px; " +
                "-fx-border-color: #555; -fx-border-width: 4px; " +
                "-fx-border-radius: 10px; -fx-background-radius: 10px;");
        splitLayout.setMaxSize(900, 600);

        // --- Left side: Recipe List ---
        VBox leftSide = new VBox(20);
        leftSide.setAlignment(Pos.CENTER_LEFT);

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

        Label titleExit = new Label("Press [C] to exit");
        titleExit.setTextFill(Color.WHITE);
        titleExit.setFont(new Font("Arial", 20));
        leftSide.getChildren().add(titleExit);

        // --- Right side: Crafting Details ---
        VBox rightSide = new VBox(20);
        rightSide.setAlignment(Pos.CENTER_LEFT);
        rightSide.setPrefWidth(500);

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
     * Called when the UI is opened. Loads the current player context and resets messages.
     *
     * @param player The current active player object.
     */
    public void updateUI(Player player) {
        this.currentPlayer = player;
        this.feedbackLabel.setText(""); // Clear previous feedback messages

        if (selectedRecipe != null) {
            selectRecipe(selectedRecipe);
        }
    }

    /**
     * Renders the details of the selected recipe onto the right side panel.
     *
     * @param recipe The recipe to display.
     */
    private void selectRecipe(Recipe recipe) {
        this.selectedRecipe = recipe;
        this.feedbackLabel.setText("");

        recipeNameLabel.setText(recipe.getItemName().toUpperCase());

        StringBuilder costText = new StringBuilder("REQUIRED:\n");
        if (recipe.getIronCost() > 0) costText.append("- Iron: ").append(recipe.getIronCost()).append("\n");
        if (recipe.getCopperCost() > 0) costText.append("- Copper: ").append(recipe.getCopperCost()).append("\n");
        if (recipe.getCircuitCost() > 0) costText.append("- Electronic Circuit: ").append(recipe.getCircuitCost()).append("\n");
        if (recipe.getBatteryCost() > 0) costText.append("- Battery: ").append(recipe.getBatteryCost()).append("\n");
        costLabel.setText(costText.toString());

        if (currentPlayer != null) {
            StringBuilder invText = new StringBuilder("IN YOUR BACKPACK:\n");
            invText.append("- Iron: ").append(currentPlayer.getIronCount()).append("\n");
            invText.append("- Copper: ").append(currentPlayer.getCopperCount()).append("\n");
            invText.append("- Electronic Circuit: ").append(currentPlayer.getCircuitCount()).append("\n");
            invText.append("- Battery: ").append(currentPlayer.getBatteryCount()).append("\n");
            invText.append("- Fuel Cell: ").append(currentPlayer.getFuelCellCount()).append("\n");
            invText.append("- Engine Part: ").append(currentPlayer.getEnginePartCount()).append("\n");
            invText.append("- Navigation Chip: ").append(currentPlayer.getNavChipCount()).append("\n");
            inventoryLabel.setText(invText.toString());

            // Enable or disable the crafting button based on resource availability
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