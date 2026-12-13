package uk.ac.swan.cs230.chip.vfx;

import javafx.scene.canvas.GraphicsContext;
import uk.ac.swan.cs230.chip.Level;
import uk.ac.swan.cs230.chip.Region;

/**
 * Interface for implementing lighting algorithms based on a given level.
 * 
 * @author Eris.
 */
public interface LightingModel {
    /**
     * Calculates the lighting from the given level and draws it to the graphics
     * context.
     * 
     * @param level         The level.
     * @param context       The graphics context.
     * @param cullingRegion The region to draw in.
     */
    void draw(Level level, GraphicsContext context, Region cullingRegion);

    /**
     * Serialize the lighting model into its data.
     * 
     * @return String in the correct format.
     */
    String serialize();

    /**
     * Set an effect scale betweeon 0-1 to scale the effect.
     * 
     * @param scale The effect scale.
     */
    void setEffectScale(double scale);
}
