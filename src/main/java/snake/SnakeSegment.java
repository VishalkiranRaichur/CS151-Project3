package snake;

import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class SnakeSegment extends SnakeEntity implements DrawableEntity {
    public SnakeSegment(double size, Color color) {
        super(size, color);
    }

    @Override
    public Rectangle getShape() {
        return shape();
    }
}

