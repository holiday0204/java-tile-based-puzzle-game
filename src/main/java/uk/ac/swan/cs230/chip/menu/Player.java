package uk.ac.swan.cs230.chip.menu;

/**
 * Represents a playable Player selectable from the Menu.
 * 
 * @author Eris
 */
public final class Player {
    /** The name of the player. */
    private final String name;

    /** Max Level the player has achieved. */
    private int maxLevel;

    /**
     * Constructor for Player Object.
     * 
     * @param name The player's name.
     * @param maxLevel The maximum level the player has reached.
     */
    public Player(String name, int maxLevel) {
        this.name = name;
        this.maxLevel = maxLevel;
    }

    /**
     * Getter for Player Name.
     * 
     * @return The Player Name
     */
    public String getName() {
        return this.name;
    }

    /**
     * Getter for Max Level.
     * 
     * @return The Maximum Levl achieved by the Player
     */
    public int getMaxLevel() {
        return this.maxLevel;
    }

    /**
     * Setter for Max Level.
     * 
     * @param maxLevel The new Max Level
     */
    public void setMaxLevel(int maxLevel) {
        this.maxLevel = maxLevel;
    }
}
