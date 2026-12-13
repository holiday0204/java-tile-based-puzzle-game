package uk.ac.swan.cs230.chip.item;

import java.util.Objects;

import uk.ac.swan.cs230.chip.sprite.Sprite;

/**
 * Abstract class for Item.
 * 
 * @author Eris
 */
public abstract class Item {
    /** The path to an item sprite. */
    public static final String SPRITE_PATH = "/sprite/item/";
    /** Count is negative exception. */
    private static final String NEGATIVE_COUNT_EXCEPTION = "Count cannot be negative.";
    /** Sprite is null exception. */
    private static final String NULL_SPRITE_EXCEPTION = "Sprite is null";
    /** The number of the item there is. */
    private int count;
    /** The current sprite. */
    private Sprite currentSprite;

    /**
     * Constructor for Item.
     * 
     * @param sprite The sprite.
     * @param count  The number of items there are/
     * @throws IllegalArgumentException If count is negative
     */
    public Item(Sprite sprite, int count) {
        if (count < 0) {
            throw new IllegalStateException(NEGATIVE_COUNT_EXCEPTION);
        }
        this.currentSprite = Objects.requireNonNull(sprite, NULL_SPRITE_EXCEPTION);
        this.count = count;
    }

    /**
     * Getter for the count.
     * 
     * @return the count.
     */
    public int getCount() {
        return this.count;
    }

    /**
     * Setter for the count.
     * 
     * @param count The new count.
     * @throws IllegalArgumentException If count is negative
     */
    public void setCount(int count) {
        if (count < 0) {
            throw new IllegalStateException(NEGATIVE_COUNT_EXCEPTION);
        }
        this.count = count;
    }

    /**
     * Gets the current sprite associated with the item.
     *
     * @return The current sprite.
     */
    public Sprite getCurrentSprite() {
        return this.currentSprite;

    }

    /**
     * Sets the current sprite for the item.
     *
     * @param sprite The new sprite to set.
     */
    public void setCurrentSprite(Sprite sprite) {
        this.currentSprite = Objects.requireNonNull(sprite, NULL_SPRITE_EXCEPTION);
    }

    /**
     * Converts the Item and data to its String format.
     * 
     * @return The formatted String.
     */
    public abstract String serialize();

    /**
     * Compares two items to see if they are the same.
     * 
     * @param other The item you are comparing to.
     * @return True if they are the same.
     */
    public boolean isSameAs(Item other) {
        return (this instanceof ComputerChip && other instanceof ComputerChip)
                || (this instanceof DoorKey lhs && other instanceof DoorKey rhs
                        && lhs.getColour() == rhs.getColour());
    }
}
