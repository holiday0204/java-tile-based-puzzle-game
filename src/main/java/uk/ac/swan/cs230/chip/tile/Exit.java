package uk.ac.swan.cs230.chip.tile;

import javafx.scene.image.Image;
import uk.ac.swan.cs230.chip.actor.Actor;
import uk.ac.swan.cs230.chip.actor.Character;
import uk.ac.swan.cs230.chip.actor.Skating;
import uk.ac.swan.cs230.chip.Direction;
import uk.ac.swan.cs230.chip.sprite.Sprite;
import uk.ac.swan.cs230.chip.sprite.StaticSprite;

/**
 * The exit tile.
 */
public class Exit extends Tile {
    /**
     * The ID used when serializing this tile.
     */
    public static final String SERIALIZATION_ID = "E";

    /** Sprite for Exit tile. */
    private static final Sprite SPRITE = new StaticSprite(new Image(Tile.SPRITE_PATH + "exit.png"));

    /**
     * Constructor for Exit Tile.
     */
    public Exit() {
        super(SPRITE);
    }

    @Override
    public boolean isEnterable(Actor actor, Direction entranceDirection) {
        return (actor instanceof Character)
                || (actor instanceof Skating<?> skating && skating.getSkatingActor() instanceof Character);
    }

    @Override
    public void enter(Actor actor, Direction fromDirection) {
        this.getTileLayer().getLevel().loadCompleteLevel(true);
    }

    @Override
    public String serialize() {
        return SERIALIZATION_ID;
    }
}
