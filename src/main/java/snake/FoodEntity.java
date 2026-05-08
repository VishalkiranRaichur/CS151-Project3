package snake;

import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

public class FoodEntity extends SnakeEntity implements DrawableEntity {
    public FoodEntity(double size, Color color) {
        super(size, color);
    }

    @Override
    public Rectangle getShape() {
        return shape();
    }
}

