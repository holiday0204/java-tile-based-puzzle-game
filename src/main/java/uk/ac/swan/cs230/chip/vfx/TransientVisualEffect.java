package uk.ac.swan.cs230.chip.vfx;

import uk.ac.swan.cs230.chip.GameTimer;

/**
 * A visual effect that plays for a short amount of time then disappears.
 */
public abstract class TransientVisualEffect implements VisualEffect {
    /**
     * The message for the exception if an invalid message is supplied.
     */
    private static final String DURATION_INVALID_MESSAGE = "the provided duration, %d, must be greater than 0.";

    /**
     * The tick the effect started playing.
     */
    private final int startTick;

    /**
     * The duration of the effect in ticks.
     */
    private final int duration;

    /**
     * Constructs a new TransientVisualEffect with the specified start tick and duration.
     *
     * @param startTick The tick on which the effect started playing.
     * @param duration The duration of the event in ticks.
     */
    public TransientVisualEffect(int startTick, int duration) {
        if (duration <= 0) {
            throw new IllegalArgumentException(String.format(DURATION_INVALID_MESSAGE, duration));
        }
        this.startTick = startTick;
        this.duration = duration;
    }

    /**
     * Gets the tick on which this effect should end.
     *
     * @return The tick on which the effect will end.
     */
    public int getEndTick() {
        return this.startTick + this.duration;
    }
    
    /**
     * Gets the tick on which this effect started.
     *
     * @return The tick on which the effect started.
     */
    public int getStartTick() {
        return startTick;
    }

    /**
     * Gets the duration of this effect.
     *
     * @return A duration in ticks.
     */
    public int getDuration() {
        return duration;
    }

    @Override
    public boolean isDone(GameTimer timer) {
        return timer.getCurrentTick() >= getEndTick();
    }
}

