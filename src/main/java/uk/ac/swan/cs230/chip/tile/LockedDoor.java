package uk.ac.swan.cs230.chip.tile;

import javafx.scene.image.Image;
import uk.ac.swan.cs230.chip.Level;
import uk.ac.swan.cs230.chip.actor.Character;
import uk.ac.swan.cs230.chip.item.DoorKey;
import uk.ac.swan.cs230.chip.item.KeyColour;
import uk.ac.swan.cs230.chip.sprite.Sprite;
import uk.ac.swan.cs230.chip.sprite.StaticSprite;
import uk.ac.swan.cs230.chip.vfx.DoorOpenVisualEffect;

/**
 * Represents a locked doors that can be unlocked by a corresponding colour key.
 */
public class LockedDoor extends UnlockableTile {
    /**
     * The ID used when serializing this tile.
     */
    public static final String SERIALIZATION_ID = "L";
    /**
     * The format for the door's data's serialization.
     */
    private static final String SERIALIZATION_DATA_FORMAT = "{%s}";
    /**
     * The sprite of the yellow door.
     */
    private static final Sprite SPRITE_YELLOW = new StaticSprite(new Image(Tile.SPRITE_PATH + "door_yellow.png"));
    /**
     * The sprite of the yellow door.
     */
    private static final Sprite SPRITE_GREEN = new StaticSprite(new Image(Tile.SPRITE_PATH + "door_green.png"));
    /**
     * The sprite of the red door.
     */
    private static final Sprite SPRITE_RED = new StaticSprite(new Image(Tile.SPRITE_PATH + "door_red.png"));
    /**
     * The sprite of the blue door.
     */
    private static final Sprite SPRITE_BLUE = new StaticSprite(new Image(Tile.SPRITE_PATH + "door_blue.png"));
    /**
     * the colour of the key that unlock the door.
     */
    private final KeyColour keyColour;

    /**
     * Creates a new LockedDoors object with the given sprite, pathsprite, and
     * keyColour.
     * 
     * @param keyColour the colour of the key that can unlock the door
     */
    public LockedDoor(KeyColour keyColour) {
        super(getMoveSprite(keyColour), new Path());
        this.keyColour = keyColour;
    }

    @Override
    public boolean canUnlock(Character character) {
        final DoorKey key = new DoorKey(keyColour);

        return character.hasInInventory(key);
    }

    @Override
    public void payUnlockCost(Character character) {
    }

    @Override
    public String serialize() {
        return String.format(SERIALIZATION_ID + SERIALIZATION_DATA_FORMAT, this.keyColour);
    }

    @Override
    protected void unlock(Character character) {
        super.unlock(character);
    
        final Level level = getTileLayer().getLevel();

        level.displayEffect(new DoorOpenVisualEffect(
                    getPosition(),
                    level.getTimer().getCurrentTick(),
                    keyColour)
                );
    }

    /**
     * A method that checks the color of the door and get the sprite.
     * 
     * @param keyColour the colour of the key that can unlock the door
     * @return returns the colour of the current door
     */
    private static Sprite getMoveSprite(KeyColour keyColour) {
        return switch (keyColour) {
            case RED -> SPRITE_RED;
            case GREEN -> SPRITE_GREEN;
            case BLUE -> SPRITE_BLUE;
            case YELLOW -> SPRITE_YELLOW;
        };
    }
}
