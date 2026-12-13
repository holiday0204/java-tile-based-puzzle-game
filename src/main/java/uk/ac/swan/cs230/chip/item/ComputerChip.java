package uk.ac.swan.cs230.chip.item;

import javafx.scene.image.Image;
import uk.ac.swan.cs230.chip.sprite.StaticSprite;

/**
 * Represents a computer chip in the world.
 */
public class ComputerChip extends Item {
    /** The sprite for computer chip. */
    public static final StaticSprite SPRITE = new StaticSprite(new Image(Item.SPRITE_PATH + "chip.png"));
    /**
     * The serialization ID of this item.
     */
    public static final String SERIALIZATION_ID = "£";
    /**
     * The format for the data of this item.
     */
    private static final String SERIALIZATION_DATA_FORMAT = "{%d}";

    /**
     * Constructor for Computer Chip.
     */
    public ComputerChip() {
        this(1);
    }

    /**
     * Constructor for Computer Chip with a count.
     * 
     * @param count Number of chips.
     */
    public ComputerChip(int count) {
        super(SPRITE, count);
    }

    @Override
    public String serialize() {
        return String.format(SERIALIZATION_ID + SERIALIZATION_DATA_FORMAT, this.getCount());
    }
}
