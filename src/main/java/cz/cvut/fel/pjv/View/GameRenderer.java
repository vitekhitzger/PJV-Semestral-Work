package cz.cvut.fel.pjv.View;

import cz.cvut.fel.pjv.Model.GameObject;
import cz.cvut.fel.pjv.Model.Items.Iron;
import cz.cvut.fel.pjv.Model.Mountain;
import cz.cvut.fel.pjv.Model.Player;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GameRenderer {
    private GraphicsContext gc;
    private Map<Class<? extends GameObject>, Image> textures = new HashMap<>();

    public GameRenderer(GraphicsContext gc) {
        this.gc = gc;
        loadTextures();
    }

    private void loadTextures() {
        textures.put(Player.class, new Image("/textures/player.png"));
        textures.put(Iron.class, new Image("/textures/iron.png"));
        textures.put(Mountain.class, new Image("/textures/mountain.png"));
    }

    public void render(List<GameObject> objects) {
        gc.clearRect(0, 0, 800, 600); // Vymazání plátna
        for (GameObject obj : objects) {
            Image img = textures.get(obj.getClass());
            if (img != null) {
                gc.drawImage(img, obj.getCoordinateX(), obj.getCoordinateY(), obj.getWidth(), obj.getHeight());
            }
        }
    }
}