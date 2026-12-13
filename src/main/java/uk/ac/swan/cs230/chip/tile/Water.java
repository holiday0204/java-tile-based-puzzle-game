package uk.ac.swan.cs230.chip.tile;

import javafx.scene.image.Image;
import uk.ac.swan.cs230.chip.actor.Block;
import uk.ac.swan.cs230.chip.actor.Actor;
import uk.ac.swan.cs230.chip.actor.Monster;
import uk.ac.swan.cs230.chip.Direction;
import uk.ac.swan.cs230.chip.sprite.AnimatedSprite;
import uk.ac.swan.cs230.chip.sprite.Sprite;
import uk.ac.swan.cs230.chip.sprite.StaticSprite;

/**
 * Represents the water tiles.
  */
public class Water extends ReplaceableTile {
    /**
     * The ID used when serializing this tile.
     */
    public static final String SERIALIZATION_ID = "H";
    /**
     * The number of ticks between frames of the splash animation.
     */
    private static final int TICKS_PER_FRAME = 1;

    /**
     * The sprite for the water animation.
     */
    private static final AnimatedSprite SPRITE = new AnimatedSprite(TICKS_PER_FRAME, new Sprite[]{
        new StaticSprite(new Image(Tile.SPRITE_PATH + "water1.png")),
        new StaticSprite(new Image(Tile.SPRITE_PATH + "water2.png")),
        new StaticSprite(new Image(Tile.SPRITE_PATH + "water3.png")),
        new StaticSprite(new Image(Tile.SPRITE_PATH + "water4.png")),
        new StaticSprite(new Image(Tile.SPRITE_PATH + "water5.png")),
        new StaticSprite(new Image(Tile.SPRITE_PATH + "water6.png")),
        new StaticSprite(new Image(Tile.SPRITE_PATH + "water7.png")),
        new StaticSprite(new Image(Tile.SPRITE_PATH + "water8.png")),
    });

    @Override
    public boolean isEnterable(Actor actor, Direction direction) {
        return !(actor instanceof Monster);
    }

    /**
     * A constructor that allows a new water path to be added.
     */
    public Water() {
        super(SPRITE, new Path());
    }

    @Override
    public void enter(Actor enterer, Direction entranceDirection) {

        enterer.kill();
        enterer.getActorLayer().remove(enterer.getPosition());


        if (enterer instanceof Block block) {
            replaceSelf();
        }
    }

    @Override
    public String serialize() {
        return SERIALIZATION_ID;
    }
}
