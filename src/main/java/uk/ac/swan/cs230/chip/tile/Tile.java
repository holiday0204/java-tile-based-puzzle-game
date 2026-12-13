package uk.ac.swan.cs230.chip.tile;

import java.util.Objects;

import uk.ac.swan.cs230.chip.Direction;
import uk.ac.swan.cs230.chip.Position;
import uk.ac.swan.cs230.chip.actor.Actor;
import uk.ac.swan.cs230.chip.sprite.Sprite;

/**
 * Represents a tile in the game world.
 */
public abstract class Tile {
    /**
     * The path to a tile sprite.
     */
    public static final String SPRITE_PATH = "/sprite/tile/";
    /**
     * Message for when the Sprite is null.
     */
    private static final String SPRITE_NULL_MESSAGE = "Sprite cannot be null";
    /**
     * Message for when the Position is null.
     */
    private static final String POSITION_NULL_MESSAGE = "Position cannot be null";
    /**
     * Message for when the TileLayer is null.
     */
    private static final String TILE_LAYER_NULL_MESSAGE = "Tile Layer cannot be null";
    /**
     * Message for when the accessing the Position while it is null.
     */
    private static final String POSITION_ACCESS_WHEN_NULL_MESSAGE = "Accessed Position is null";
    /**
     * Message for when the accessing the TileLayer while it is null.
     */
    private static final String TILE_LAYER_ACCESS_WHEN_NULL_MESSAGE = "Accesses Tile Layer is null";
    /**
     * Responsible for rendering the visual representation of the tile on the
     * screen.
     */
    private Sprite currentSprite;
    /**
     * The Position of the tile.
     */
    private Position position;
    /**
     * The Tile Layer the Tile is contained within.
     */
    private TileLayer tileLayer;

    /**
     * Constructs a tile with the specified sprite.
     *
     * @param sprite The sprite representing the tile.
     * @throws NullPointerException if sprite is null.
     */
    public Tile(Sprite sprite) {
        this.currentSprite = Objects.requireNonNull(sprite, SPRITE_NULL_MESSAGE);
        this.position = null;
        this.tileLayer = null;
    }

    /**
     * Gets the current sprite of the tile.
     *
     * @return The current sprite.
     */
    public Sprite getCurrentSprite() {
        return currentSprite;
    }

    /**
     * Sets the current sprite of the tile.
     *
     * @param currentSprite The new sprite.
     * @throws NullPointerException if Sprite has not been initialised.
     */
    public void setCurrentSprite(Sprite currentSprite) {
        this.currentSprite = Objects.requireNonNull(currentSprite, SPRITE_NULL_MESSAGE);
    }

    /**
     * Gets the position of the tile.
     *
     * @return The position of the tile.
     * @throws IllegalStateException if Position has not been initialised.
     */
    public Position getPosition() {
        if (this.position == null) {
            throw new IllegalStateException(POSITION_ACCESS_WHEN_NULL_MESSAGE);
        }
        return position;
    }

    /**
     * Sets the position of the tile.
     *
     * @param position The new position.
     * @throws NullPointerException if position is null.
     */
    public void setPosition(Position position) {
        this.position = Objects.requireNonNull(position, POSITION_NULL_MESSAGE);
    }

    /**
     * Gets the tile layer of the tile.
     * 
     * @return The Tile Layer.
     * @throws IllegalStateException if TileLayer has not been initialised.
     */
    public TileLayer getTileLayer() {
        if (this.tileLayer == null) {
            throw new IllegalStateException(TILE_LAYER_ACCESS_WHEN_NULL_MESSAGE);
        }
        return this.tileLayer;
    }

    /**
     * Sets the tile layer of the tile.
     *
     * @param tileLayer The tile layer to set.
     * @throws NullPointerException if TileLayer is null.
     */
    public void setTileLayer(TileLayer tileLayer) {
        this.tileLayer = Objects.requireNonNull(tileLayer, TILE_LAYER_NULL_MESSAGE);
    }

    /**
     * Checks if the tile is enterable from a specific direction by a given actor.
     *
     * @param entranceDirection The direction from which the actor is entering.
     * @param actor             The actor trying to enter.
     * @return True if the actor can enter the tile, false otherwise.
     */
    public abstract boolean isEnterable(Actor actor, Direction entranceDirection);

    /**
     * Checks if the tile is exitable in a specific direction by a given actor.
     * 
     * @param exitDirection The direction in which the actor is trying to exit.
     * @param actor         The actor trying to exit.
     * @return True if the actor can exit the tile, false otherwise.
     */
    public boolean isExitable(Actor actor, Direction exitDirection) {
        return true;
    }

    /**
     * Handles the entrance of an actor into the tile from a specific direction.
     *
     * @param enterer           The actor entering the tile.
     * @param entranceDirection The direction from which the actor is entering.
     */
    public void enter(Actor enterer, Direction entranceDirection) {

    }

    /**
     * Handles the exit of an actor from the tile.
     *
     * @param exiter        The actor exiting the tile.
     * @param exitDirection The direction the actor is exiting the tile.
     */
    public void exit(Actor exiter, Direction exitDirection) {

    }

    /**
     * Converts the Tile and data to its String format.
     * 
     * @return The formatted String.
     */
    public abstract String serialize();
}
