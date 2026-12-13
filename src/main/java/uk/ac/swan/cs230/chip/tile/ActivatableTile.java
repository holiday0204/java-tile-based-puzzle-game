package uk.ac.swan.cs230.chip.tile;
import uk.ac.swan.cs230.chip.sprite.Sprite;

/**
 * Represents an ActivatableTile of Button and Trap.
 */
public abstract class ActivatableTile extends Tile {

    /** Checks whether the tile is active. */
    private boolean active;
    /** Sprite for when the tile is active. */
    private Sprite activeSprite;
    /** Sprite for when the tile is inactive. */
    private Sprite inactiveSprite;

    /**
     * Constructs an ActivatableTile with the specified sprites and activation status.
     *
     * @param activeSprite   The sprite to be displayed when the tile is active.
     * @param inactiveSprite The sprite to be displayed when the tile is inactive.
     * @param active         The initial activation status of the tile.
     */
    public ActivatableTile(Sprite activeSprite, Sprite inactiveSprite, boolean active) {
        super(active ? activeSprite : inactiveSprite);

        this.active = active;
        this.activeSprite = activeSprite;
        this.inactiveSprite = inactiveSprite;
    }

    /**
     * Checks if the tile is active.
     *
     * @return true if the tile is active, false otherwise.
     */
    public boolean isActive() {
        return active;
    }

    /**
     * Sets the activation status of the tile and updates the sprite representatively.
     *
     * @param active The new activation status to be set.
     */
    public void setActive(boolean active) {
        this.active = active;

        if (active) {
            setCurrentSprite(activeSprite);
        } else {
            setCurrentSprite(inactiveSprite);
        }
    }

    /**
     * Sets the sprite to display when the tile is active.
     *
     * @param activeSprite The sprite to be displayed when the tile is active.
     */
    public void setActiveSprite(Sprite activeSprite) {
        this.activeSprite = activeSprite;
    }

    /**
     * Gets the sprite to display when the tile is active.
     *
     * @return The active sprite.
     */
    public Sprite getActiveSprite() {
        return activeSprite;
    }

    /**
     * Sets the sprite to display when the tile is inactive.
     *
     * @param inactiveSprite The sprite to be displayed when the tile is inactive.
     */
    public void setInactiveSprite(Sprite inactiveSprite) {
        this.inactiveSprite = inactiveSprite;
    }

    /**
     * Gets the sprite to display when the tile is inactive.
     *
     * @return The inactive sprite.
     */
    public Sprite getInactiveSprite() {
        return inactiveSprite;
    }
}
