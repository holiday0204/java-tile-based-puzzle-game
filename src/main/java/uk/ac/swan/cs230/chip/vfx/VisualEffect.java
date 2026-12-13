package uk.ac.swan.cs230.chip.vfx;

import javafx.scene.canvas.GraphicsContext;

import uk.ac.swan.cs230.chip.GameTimer;
import uk.ac.swan.cs230.chip.Region;

/**
 * A graphics effect that can be played within a level.
 */
public interface VisualEffect {
    /**
     * Checks if the visual effect has finished playing.
     *
     * @param timer The timer for the game.
     *
     * @return {@code true} if the visual effect has finished, {@code false} otherwise.
     */
    boolean isDone(GameTimer timer);

    /**
     * Draws this visual effect.
     *
     * @param context The context that graphics should be drawn to.
     * @param region The region of the level to be rendered.
     * @param timer The timer for the game.
     */
    void draw(GraphicsContext context, Region region, GameTimer timer);
}

