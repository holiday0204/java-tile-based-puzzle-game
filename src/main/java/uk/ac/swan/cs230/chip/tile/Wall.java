package uk.ac.swan.cs230.chip.tile;

import javafx.scene.image.Image;
import uk.ac.swan.cs230.chip.Direction;
import uk.ac.swan.cs230.chip.actor.Actor;
import uk.ac.swan.cs230.chip.sprite.Sprite;
import uk.ac.swan.cs230.chip.sprite.StaticSprite;

/**
 * A tile that is solid and cannot be passed through by any actor.
 *
 * @author Tomas O'Shea
 */
public class Wall extends Tile {
    /**
     * The ID used when serializing this tile.
     */
    public static final String SERIALIZATION_ID = "W";
    /**
     * The sprite for the wall tile.
     */
    private static final Sprite SPRITE = new StaticSprite(new Image(Tile.SPRITE_PATH + "wall.png"));

    /**
     * Constructs a new Wall tile.
     */
    public Wall() {
        super(SPRITE);
    }

    @Override
    public boolean isEnterable(Actor actor, Direction entranceDirection) {
        return false;
    }

    @Override
    public String serialize() {
        return SERIALIZATION_ID;
    }
}

