package uk.ac.swan.cs230.chip.item;

import javafx.scene.image.Image;
import uk.ac.swan.cs230.chip.sprite.StaticSprite;

/**
 * Represents a computer chip in the world.
 */
public class DoorKey extends Item {
    /** The sprite for a red key. */
    public static final StaticSprite RED_SPRITE = new StaticSprite(new Image(Item.SPRITE_PATH + "key_red.png"));
    /** The sprite for a greem key. */
    public static final StaticSprite GREEN_SPRITE = new StaticSprite(new Image(Item.SPRITE_PATH + "key_green.png"));
    /** The sprite for a blue key. */
    public static final StaticSprite BLUE_SPRITE = new StaticSprite(new Image(Item.SPRITE_PATH + "key_blue.png"));
    /** The sprite for a yellow key. */
    public static final StaticSprite YELLOW_SPRITE = new StaticSprite(new Image(Item.SPRITE_PATH + "key_yellow.png"));
    /**
     * The serialization ID of this item.
     */
    public static final String SERIALIZATION_ID = "&";
    /**
     * The format for the data of this item.
     */
    private static final String SERIALIZATION_DATA_FORMAT = "{%s}";

    /** The colour of the key. */
    private final KeyColour colour;

    /**
     * Constructor for a Key.
     * 
     * @param colour The keys colour.
     */
    public DoorKey(KeyColour colour) {
        this(colour, 1);
    }

    /**
     * Constructor for Key with a count.
     * 
     * @param colour The keys colour.
     * @param count  Number of keys.
     */
    public DoorKey(KeyColour colour, int count) {
        super(
                switch (colour) {
                    case BLUE -> BLUE_SPRITE;
                    case GREEN -> GREEN_SPRITE;
                    case RED -> RED_SPRITE;
                    case YELLOW -> YELLOW_SPRITE;
                }, count);
        this.colour = colour;
    }

    /**
     * Getter for key colour.
     * @return The key colour.
     */
    public KeyColour getColour() {
        return this.colour;
    }

    @Override
    public String serialize() {
        return String.format(SERIALIZATION_ID + SERIALIZATION_DATA_FORMAT, this.colour.toString());
    }
}
