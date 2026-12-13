package uk.ac.swan.cs230.chip.sprite;

import java.util.Objects;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

import uk.ac.swan.cs230.chip.Level;
import uk.ac.swan.cs230.chip.Position;

/**
 * A sprite that displays a single image.
 *
 * @author Tomas O'Shea
 */
public class StaticSprite implements Sprite {
    /**
     * The message to display when the provided image is null.
     */
    private static final String IMAGE_NULL_MESSAGE = "image must not be null.";

    /**
     * The image to draw.
     */
    private final Image image;

    /**
     * Constructs a new {@code StaticSprite} displaying a single image.
     *
     * @param image The image to display.
     *
     * @throws NullPointerException if image is null.
     */
    public StaticSprite(Image image) {
        this.image = Objects.requireNonNull(image, IMAGE_NULL_MESSAGE);
    }

    @Override
    public void draw(GraphicsContext context, Position position, int time) {
        final int screenX = position.getX() * Level.TILE_WIDTH;
        final int screenY = position.getY() * Level.TILE_HEIGHT;

        context.drawImage(this.image, screenX, screenY);
    }
}

