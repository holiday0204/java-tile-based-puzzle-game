package uk.ac.swan.cs230.chip.vfx;

import java.util.Set;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.effect.BlendMode;
import javafx.scene.image.Image;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.transform.Affine;
import javafx.scene.transform.Transform;
import uk.ac.swan.cs230.chip.Level;
import uk.ac.swan.cs230.chip.Position;
import uk.ac.swan.cs230.chip.Region;

/**
 * A modification of {@code FloodFillLightingModel} to include smooth lighting.
 */
public class SmoothFloodFillLightingModel extends FloodFillLightingModel {
    /**
     * The ID of this lighting model for serialisation.
     */
    public static final String SERIALIZATION_ID = "SMOOTH_FLOOD";
    /**
     * The serailization format for this lighting model.
     */
    private static final String SERIALIZATION_FORMAT = "smooth_flood:{%f, %f, %d, %s, %s}";
    /**
     * Constructs a SmoothFloodFillLightingModel with the default parameters.
     */
    public SmoothFloodFillLightingModel() {
        super();
    }

    /**
     * Constructs a SmoothFloodFillLightingModel with the specified parameters.
     * 
     * @param initial       The initial value.
     * @param falloff       The falloff value.
     * @param maxArea       The max area value.
     * @param fromHexString Hex colour for minimum colour.
     * @param toHexString   Hex colour for maximum colour.
     */
    public SmoothFloodFillLightingModel(double initial, double falloff, int maxArea, String fromHexString,
            String toHexString) {
        super(initial, falloff, maxArea, fromHexString, toHexString);
    }

    @Override
    public void draw(Level level, GraphicsContext context, Region cullingRegion) {
        final Image buffer = createLightingBuffer(level, cullingRegion);

        final Affine previousTransform = context.getTransform();

        final Affine transform = new Affine(Transform.scale(Level.TILE_WIDTH, Level.TILE_HEIGHT));
        context.transform(transform);

        context.setImageSmoothing(true);
        context.setGlobalBlendMode(BlendMode.MULTIPLY);

        context.drawImage(buffer, cullingRegion.getMinX(), cullingRegion.getMinY());

        context.setGlobalBlendMode(BlendMode.SRC_OVER);
        context.setImageSmoothing(false);
        context.setTransform(previousTransform);
    }

    @Override
    public String serialize() {
        return String.format(SERIALIZATION_FORMAT,
                this.getInitialLight(),
                this.getFalloff(),
                this.getMaxArea(),
                colorToHex(this.getMinColour()),
                colorToHex(this.getMaxColour()));
    }

    /**
     * Creates a buffer with each pixel representing the lighting colour at that position.
     *
     * @param level The level to generate the lighting buffer for.
     * @param cullingRegion The region for which the buffer should be generated.
     *
     * @return An image where each pixel is the light colour for a tile.
     */
    private Image createLightingBuffer(Level level, Region cullingRegion) {
        final Set<Position> sources = getSources(level);
        final Set<Position> reachable = getReachablePositions(level);

        final int width = cullingRegion.getMaxX() - cullingRegion.getMinX();
        final int height = cullingRegion.getMaxY() - cullingRegion.getMinY();

        final WritableImage buffer = new WritableImage(width, height);

        final PixelWriter writer = buffer.getPixelWriter();

        for (int y = cullingRegion.getMinY(); y < cullingRegion.getMaxY(); y++) {
            for (int x = cullingRegion.getMinX(); x < cullingRegion.getMaxX(); x++) {
                final Position position = new Position(x, y);
                final Color color = getLightingColour(position, sources, reachable);

                final int imageX = x - cullingRegion.getMinX();
                final int imageY = y - cullingRegion.getMinY();

                writer.setColor(imageX, imageY, color);
            }
        }

        return buffer;
    } 
}
