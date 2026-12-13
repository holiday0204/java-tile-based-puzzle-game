package uk.ac.swan.cs230.chip.menu;

/**
 * Represents a Highscore achieved by a Player.
 * 
 * @author Eris
 */
public class Score implements Comparable<Score> {
    /** The Players Name. */
    private final String player;
    /** The Score they achieved. */
    private final int score;

    /**
     * Constructor for Score.
     * 
     * @param player The Player Name.
     * @param score The Score.
     */
    public Score(String player, int score) {
        this.player = player;
        this.score = score;
    }

    /**
     * Getter for the Player Name.
     * 
     * @return The Player Name.
     */
    public String getPlayer() {
        return player;
    }

    /**
     * Getter for the Score.
     * 
     * @return The Score.
     */
    public int getScore() {
        return score;
    }

    @Override
    public int compareTo(Score other) {
        return Integer.compare(this.getScore(), other.getScore());
    }
}
