package uk.ac.swan.cs230.chip.tile;

import java.util.HashSet;
import java.util.Set;

import javafx.scene.image.Image;
import uk.ac.swan.cs230.chip.Direction;
import uk.ac.swan.cs230.chip.Level;
import uk.ac.swan.cs230.chip.actor.Actor;
import uk.ac.swan.cs230.chip.sprite.Sprite;
import uk.ac.swan.cs230.chip.sprite.StaticSprite;
import uk.ac.swan.cs230.chip.vfx.Sparks;

/**
 * Represents a button in the game, which can be entered by certain actors.
 */
public class Button extends ActivatableTile {
    /**
     * The ID used when serializing this tile.
     */
    public static final String SERIALIZATION_ID = "B";
    /**
     * The format for the button's data's serialization.
     */
    private static final String SERIALIZATION_DATA_FORMAT = "{%d}";
    /**
     * The sprite representing the button when it is active.
     */
    private static final Sprite ACTIVE_SPRITE = new StaticSprite(new Image(Tile.SPRITE_PATH + "button_pressed.png"));

    /**
     * The sprite representing the button when it is inactive.
     */
    private static final Sprite INACTIVE_SPRITE = new StaticSprite(new Image(Tile.SPRITE_PATH + "button.png"));
    /**
     * The set of traps connected to this button.
     */
    private Set<Trap> connectedTraps;

    /** Save the button ID for easy serialization. */
    private final int buttonID;


    /**
     * Constructs a Button with the specified sprites and activation status.
     *
     * @param active   The activation status of the button.
     * @param buttonID The buttons id in the level file.
     */
    public Button(boolean active, int buttonID) {
        super(ACTIVE_SPRITE, INACTIVE_SPRITE, active);
        this.connectedTraps = new HashSet<>();
        this.buttonID = buttonID;
    }

    /**
     * Adds a trap to the set of traps connected to this button.
     *
     * @param trap The trap to be added.
     */
    public void addTrap(Trap trap) {
        connectedTraps.add(trap);
    }

    /**
     * Removes a trap from the set of traps connected to this button.
     *
     * @param trap The trap to be removed.
     */
    public void removeTrap(Trap trap) {
        connectedTraps.remove(trap);
    }

    @Override
    public boolean isEnterable(Actor actor, Direction entranceDirection) {
        return true;
    }

    @Override
    public void setActive(boolean active) {
        super.setActive(active);

        if (active) {
            final Level level = getTileLayer().getLevel();

            level.displayEffect(new Sparks(getPosition(), level.getTimer().getCurrentTick()));
        }
    }


    @Override
    public void enter(Actor actor, Direction fromDirection) {
        setActive(true);

        for (Trap trap : connectedTraps) {
            trap.setActive(false);
        }
    }

    @Override
    public void exit(Actor actor, Direction fromDirection) {
        setActive(false);

        for (Trap trap : connectedTraps) {
            trap.setActive(true);
        }
    }

    /**
     * Getter for button id.
     * 
     * @return The id.
     */
    public int getButtonID() {
        return this.buttonID;
    }

    @Override
    public String serialize() {
        return String.format(SERIALIZATION_ID + SERIALIZATION_DATA_FORMAT, this.buttonID);
    }
}
