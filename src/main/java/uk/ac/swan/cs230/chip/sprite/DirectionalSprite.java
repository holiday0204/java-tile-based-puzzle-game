package uk.ac.swan.cs230.chip.sprite;

import javafx.scene.canvas.GraphicsContext;
import uk.ac.swan.cs230.chip.Direction;
import uk.ac.swan.cs230.chip.Position;

/**
 * A sprite that displays a different sprite for each direction.
 */
public class DirectionalSprite implements Sprite {
    /** The north facing sprite. */
    private final Sprite north;
    /** The east facing sprite. */
    private final Sprite east;
    /** The south facing sprite. */
    private final Sprite south;
    /** The west facing sprite. */
    private final Sprite west;

    /** The current facing direction. */
    private Direction currentDirection;

    /**
     * Constructs a new DirectionalSprite.
     * 
     * @param north     The north variant.
     * @param east      The east variant.
     * @param south     The south variant.
     * @param west      The west variant.
     */
    public DirectionalSprite(Sprite north, Sprite east, Sprite south, Sprite west) {
        this.north = north;
        this.east = east;
        this.south = south;
        this.west = west;
        this.currentDirection = Direction.NORTH;
    }

    /**
     * Sets the current direction.
     * 
     * @param direction The new direction.
     */
    public void setDirection(Direction direction) {
        this.currentDirection = direction;
    }

    @Override
    public void draw(GraphicsContext context, Position position, int tick) {
        switch (this.currentDirection) {
            case NORTH -> this.north.draw(context, position, tick);
            case EAST -> this.east.draw(context, position, tick);
            case SOUTH -> this.south.draw(context, position, tick);
            case WEST -> this.west.draw(context, position, tick);
            default -> { // Checkstyle hates me, java exhaustive pattern matching sucks
            }
        }
    }
}
