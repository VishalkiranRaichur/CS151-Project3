package snake;

import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class SnakeEntity {
    private final Rectangle shape;

    public SnakeEntity(double size, Color color) {
        this.shape = new Rectangle(size, size, color);
    }

    protected Rectangle shape() {
        return shape;
    }
}

