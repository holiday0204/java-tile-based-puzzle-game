package uk.ac.swan.cs230.chip.sprite;

import javafx.scene.canvas.GraphicsContext;

import uk.ac.swan.cs230.chip.Position;

/**
 * A sprite that can be drawn to the screen as part of a level.
 *
 * @author Tomas O'Shea
 */
public interface Sprite {
    /**
     * Draws this sprite at the specified location using the provided graphics context.
     *
     * @param context The graphics context to draw to.
     * @param position The position to draw the sprite at.
     * @param time The time value for the animation. For looping animations, this is the level time.
     */
    void draw(GraphicsContext context, Position position, int time);
}

