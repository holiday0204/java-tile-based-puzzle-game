package uk.ac.swan.cs230.chip.tile;

import javafx.scene.image.Image;
import uk.ac.swan.cs230.chip.Direction;
import uk.ac.swan.cs230.chip.Level;
import uk.ac.swan.cs230.chip.actor.Actor;
import uk.ac.swan.cs230.chip.sprite.Sprite;
import uk.ac.swan.cs230.chip.sprite.StaticSprite;
import uk.ac.swan.cs230.chip.vfx.TrapSmoke;

/**
 * Represents a trap in the game that can enter by actors.
 */
public class Trap extends ActivatableTile {
    /**
     * The ID used when serializing this tile.
     */
    public static final String SERIALIZATION_ID = "T";
    /**
     * The format for the trap's data's serialization.
     */
    private static final String SERIALIZATION_DATA_FORMAT = "{%d}";
    /**
     * The sprite representing the trap when it is active.
     */
    private static final Sprite ACTIVE_SPRITE = new StaticSprite(new Image(Tile.SPRITE_PATH + "trap_active.png"));

    /**
     * The sprite representing the trap when it is inactive.
     */
    private static final Sprite INACTIVE_SPRITE = new StaticSprite(new Image(Tile.SPRITE_PATH + "trap_inactive.png"));
    /** Save the trap ID for easy serialization. */
    private final int trapID;

    /**
     * Constructs a Trap with the specified sprite.
     *
     * @param trapID The id of the trap in the level file.
     */
    public Trap(int trapID) {
        super(ACTIVE_SPRITE, INACTIVE_SPRITE, true);
        this.trapID = trapID;
    }

    @Override
    public void setActive(boolean active) {
        super.setActive(active);

        final Level level = getTileLayer().getLevel();

        level.displayEffect(new TrapSmoke(getPosition(), level.getTimer().getCurrentTick()));
    }

    /**
     * Checks if the trap is currently trapped.
     *
     * @return true if the trap is trapped, false otherwise.
     */
    public boolean isTrapped() {
        return isActive();
    }

    @Override
    public boolean isEnterable(Actor actor, Direction entranceDirection) {
        return true;
    }

    @Override
    public boolean isExitable(Actor actor, Direction entranceDirection) {
        return !isActive();
    }

    /**
     * Getter for trap id.
     * 
     * @return The id.
     */
    public int getTrapID() {
        return this.trapID;
    }

    @Override
    public String serialize() {
        return String.format(SERIALIZATION_ID + SERIALIZATION_DATA_FORMAT, this.trapID);
    }
}
