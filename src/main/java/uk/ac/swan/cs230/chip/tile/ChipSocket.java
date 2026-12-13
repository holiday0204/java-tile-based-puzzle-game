package uk.ac.swan.cs230.chip.tile;

import javafx.scene.image.Image;
import uk.ac.swan.cs230.chip.item.ComputerChip;
import uk.ac.swan.cs230.chip.sprite.Sprite;
import uk.ac.swan.cs230.chip.sprite.StaticSprite;
import uk.ac.swan.cs230.chip.vfx.SocketOpenVisualEffect;
import uk.ac.swan.cs230.chip.Level;
import uk.ac.swan.cs230.chip.actor.Character;


/**
 * A class represents the chip socket on the tile.
 */
public class ChipSocket extends UnlockableTile {
    /**
     * The ID used when serializing this tile.
     */
    public static final String SERIALIZATION_ID = "S";
    /**
     * The format for the socket's data's serialization.
     */
    private static final String SERIALIZATION_DATA_FORMAT = "{%s}";
    /**
     *The sprite that displays the number 0 on a chip socket.
     */
    private static final Sprite CHIP_ZERO = new StaticSprite(new Image(Tile.SPRITE_PATH + "socket0.png"));
    /**
     *The sprite that displays the number 1 on a chip socket.
     */
    private static final Sprite CHIP_ONE = new StaticSprite(new Image(Tile.SPRITE_PATH + "socket1.png"));
    /**
     *The sprite that displays the number 2 on a chip socket.
     */
    private static final Sprite CHIP_TWO = new StaticSprite(new Image(Tile.SPRITE_PATH + "socket2.png"));
    /**
     *The sprite that displays the number 3 on a chip socket.
     */
    private static final Sprite CHIP_THREE = new StaticSprite(new Image(Tile.SPRITE_PATH + "socket3.png"));
    /**
     *The sprite that displays the number 4 on a chip socket.
     */
    private static final Sprite CHIP_FOUR = new StaticSprite(new Image(Tile.SPRITE_PATH + "socket4.png"));
    /**
     *The sprite that displays the number 5 on a chip socket.
     */
    private static final Sprite CHIP_FIVE = new StaticSprite(new Image(Tile.SPRITE_PATH + "socket5.png"));
    /**
     *The sprite that displays the number 6 on a chip socket.
     */
    private static final Sprite CHIP_SIX = new StaticSprite(new Image(Tile.SPRITE_PATH + "socket6.png"));
    /**
     *The sprite that displays the number 7 on a chip socket.
     */
    private static final Sprite CHIP_SEVEN = new StaticSprite(new Image(Tile.SPRITE_PATH + "socket7.png"));
    /**
     *The sprite that displays the number 8 on a chip socket.
     */
    private static final Sprite CHIP_EIGHT = new StaticSprite(new Image(Tile.SPRITE_PATH + "socket8.png"));
    /**
     *The sprite that displays the number 9 on a chip socket.
     */
    private static final Sprite CHIP_NINE = new StaticSprite(new Image(Tile.SPRITE_PATH + "socket9.png"));
    /**
     *The sprite that displays the number 10 on a chip socket.
     */
    private static final Sprite CHIP_TEN = new StaticSprite(new Image(Tile.SPRITE_PATH + "socket10.png"));
    /**
     *The sprite that displays the number 11 on a chip socket.
     */
    private static final Sprite CHIP_ELEVEN = new StaticSprite(new Image(Tile.SPRITE_PATH + "socket11.png"));

    /**
     * The sprites for the chip socket.
     */
    private static final Sprite[] SPRITES = new Sprite[] {
        CHIP_ZERO, CHIP_ONE, CHIP_TWO, CHIP_THREE, CHIP_FOUR,
        CHIP_FIVE, CHIP_SIX, CHIP_SEVEN, CHIP_EIGHT, CHIP_NINE,
        CHIP_TEN, CHIP_ELEVEN,
    };
    /**
     *The number of chips required to unlock the chip socket.
     */
    private int chips;
    
    /**
     *Constructs a new ChipSocket object with the given sprite and number of chips.
     *
     *@param chips the number of chips required to unlock the chip socket
     */
    public ChipSocket(int chips) {
        super(getSocketSprite(chips), new Path());
        this.chips = chips;
    }

    @Override
    public boolean canUnlock(Character character) {
        final ComputerChip chips = new ComputerChip(getRequiredChips());

        return character.hasInInventory(chips);
    }

    @Override
    public void payUnlockCost(Character character) {
        final ComputerChip chips = new ComputerChip(getRequiredChips());

        character.removeFromInventory(chips);
    }
    
    @Override
    protected void unlock(Character character) {
        super.unlock(character);
    
        final Level level = getTileLayer().getLevel();

        level.displayEffect(new SocketOpenVisualEffect(
                    getPosition(),
                    level.getTimer().getCurrentTick())
                );
    }

    /**
     * Returns the number of chips required to unlock the chip socket.
     *
     * @return the number of chips
     */
    public int getRequiredChips() {

        return chips;
    }

    /**
     * Sets the number of chips required to unlock the chip socket.
     *
     * @param chips the new number of chips
     */
    public void setRequiredChips(int chips) {
        this.chips = chips;

        final Sprite currentSprite = getSocketSprite(chips);
        setCurrentSprite(currentSprite);

    }

    /**
     * Gets the sprite for the chip socket.
     * @param chips number of chips needed to open the chip socket.
     * @return The sprite corresponding to the given number of chips.
     */
    private static Sprite getSocketSprite(int chips) {
        if (chips < 0 || chips >= SPRITES.length) {
            return CHIP_ZERO;
        } else {
            return SPRITES[chips];
        }
    }

    @Override
    public String serialize() {
        return String.format(SERIALIZATION_ID + SERIALIZATION_DATA_FORMAT, this.chips);
    }
}

