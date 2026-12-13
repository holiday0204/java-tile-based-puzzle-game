package uk.ac.swan.cs230.chip;

/**
 * Class for storing the current Game Time and manipulating it.
 * 
 * @author Eris Brabham
 */
public final class GameTimer {
    /** The maximum number of ticks the timer can run for. */
    private final int maxTicks;
    /** The current tick of the timer. */
    private int currentTick;
    /** Indicates if the timer is pauased. */
    private boolean paused;

    /**
     * Constructor for GameTimer with default currentTick value of 0.
     * 
     * @param maxTicks The Tick the timer will be considered finished on.
     */
    public GameTimer(int maxTicks) {
        this(0, maxTicks);
    }

    /**
     * Constructor for GameTimer taking both values.
     * 
     * @param curTicks A positive number of ticks
     * @param maxTicks A positive number of ticks
     */
    public GameTimer(int curTicks, int maxTicks) {
        this.currentTick = curTicks;
        this.maxTicks = maxTicks;
        this.paused = false;
    }

    /**
     * Increments the current tick by 1.
     * Method has side affects.
     * 
     */
    public void tick() {
        this.currentTick++;
    }

    /**
     * Returns true if the timer is finished.
     * 
     * @return True if the timer is finished, false if not
     */
    public boolean isFinished() {
        return (this.currentTick >= this.maxTicks);
    }

    /**
     * Getter for currentTick Variable.
     * 
     * @return The Current Tick
     */
    public int getCurrentTick() {
        return this.currentTick;
    }

    /**
     * Getter for maxTick Variable.
     * 
     * @return The Max Tick
     */
    public int getMaxTicks() {
        return this.maxTicks;
    }

    /**
     * Pauses the timer.
     */
    public void pause() {
        this.paused = true;
    }

    /**
     * Unpauses the timer.
     */
    public void unpause() {
        this.paused = false;
    }

    /**
     * Getter for paused.
     * 
     * @return True if Paused, False if not paused.
     */
    public boolean isPaused() {
        return this.paused;
    }
}
