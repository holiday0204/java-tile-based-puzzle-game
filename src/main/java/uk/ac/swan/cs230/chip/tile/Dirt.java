package uk.ac.swan.cs230.chip.tile;

import javafx.scene.image.Image;
import uk.ac.swan.cs230.chip.actor.Actor;
import uk.ac.swan.cs230.chip.actor.Character;
import uk.ac.swan.cs230.chip.Direction;
import uk.ac.swan.cs230.chip.sprite.Sprite;
import uk.ac.swan.cs230.chip.sprite.StaticSprite;

/**
 * Represents a Dirt Tile.
 */
public class Dirt extends ReplaceableTile {
    /**
     * The ID used when serializing this tile.
     */
    public static final String SERIALIZATION_ID = "D";
    /** The Sprite for Dirt. */
    private static final Sprite SPRITE = new StaticSprite(new Image(Tile.SPRITE_PATH + "dirt.png"));

    /**
     * Constructor for Dirt.
     */
    public Dirt() {
        super(SPRITE, new Path());
    }

    @Override
    public boolean isEnterable(Actor actor, Direction entranceDirection) {
        return actor instanceof Character;
    }

    @Override
    public void enter(Actor enterer, Direction entranceDirection) {
        super.replaceSelf();
    }

    @Override
    public String serialize() {
        return SERIALIZATION_ID;
    }
}
