package uk.ac.swan.cs230.chip.tile;

import javafx.scene.image.Image;
import uk.ac.swan.cs230.chip.Direction;
import uk.ac.swan.cs230.chip.actor.Actor;
import uk.ac.swan.cs230.chip.sprite.Sprite;
import uk.ac.swan.cs230.chip.sprite.StaticSprite;

/**
 * A tile that can be traversed by any actor.
 *
 * @author Tomas O'Shea
 */
public class Path extends Tile {
    /**
     * The ID used when serializing this tile.
     */
    public static final String SERIALIZATION_ID = "P";
    /**
     * The sprite for the path tile.
     */
    private static final Sprite SPRITE = new StaticSprite(new Image(Tile.SPRITE_PATH + "path.png"));
    
    /**
     * Constructs a new path with the specified sprite.
     */
    public Path() {
        super(SPRITE);
    }

    @Override
    public boolean isEnterable(Actor actor, Direction entranceDirection) {
        return true;
    }

    @Override
    public String serialize() {
        return SERIALIZATION_ID;
    }
}

