package uk.ac.swan.cs230.chip.vfx;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import uk.ac.swan.cs230.chip.Direction;
import uk.ac.swan.cs230.chip.Level;
import uk.ac.swan.cs230.chip.Position;
import uk.ac.swan.cs230.chip.Region;
import uk.ac.swan.cs230.chip.tile.Tile;
import uk.ac.swan.cs230.chip.tile.Wall;

/**
 * Default lighting model for the game.
 */
public class FloodFillLightingModel implements LightingModel {
    /**
     * The ID of this lighting model for serialisation.
     */
    public static final String SERIALIZATION_ID = "FLOOD";
    /**
     * The serailization format for this lighting model.
     */
    private static final String SERIALIZATION_FORMAT = "flood:{%f, %f, %d, %s, %s}";
    /**
     * The prefix for colours.
     */
    private static final String COLOUR_PREFIX = "#";

    /** Default initial value. */
    private static final double DEFAULT_INITIAL = 0.25;
    /** Default falloff value. */
    private static final double DEFAULT_FALLOFF = 30.;
    /** Default max area value. */
    private static final int DEFAULT_MAX_AREA = 8 * 8;
    /** Max brightness colour. */
    private static final Color DEFAULT_MIN_COLOUR = Color.rgb(75, 75, 0, 0);
    /** Min brightness colour. */
    private static final Color DEFAULT_MAX_COLOUR = Color.rgb(0, 0, 0, 1);
    /** Max value of 2 Hex digits. */
    private static final int MAX_HEX_VALUE = 255;

    /** Overdraw amount when drawing lighting shading. */
    private static final double LIGHTING_OVERDRAW = 0.5;

    /** The initial lighting value. */
    private final double initial;
    /** The falloff value. */
    private final double falloff;
    /** The max area value. */
    private final int maxArea;
    /** The min colour. */
    private final Color minColour;
    /** The max colour. */
    private final Color maxColour;

    /** The effect scale. */
    private double effectScale = 0.0;

    /**
     * Constructor for default FloodFillLightingModel.
     */
    public FloodFillLightingModel() {
        this.initial = DEFAULT_INITIAL;
        this.falloff = DEFAULT_FALLOFF;
        this.maxArea = DEFAULT_MAX_AREA;
        this.minColour = DEFAULT_MIN_COLOUR;
        this.maxColour = DEFAULT_MAX_COLOUR;
    }

    /**
     * Constructor with parametrised values.
     * 
     * @param initial       The initial value.
     * @param falloff       The falloff value.
     * @param maxArea       The max area value.
     * @param fromHexString Hex colour for minimum colour.
     * @param toHexString   Hex colour for maximum colour.
     */
    public FloodFillLightingModel(double initial, double falloff, int maxArea, String fromHexString,
            String toHexString) {
        this.initial = initial;
        this.falloff = falloff;
        this.maxArea = maxArea;
        this.minColour = Color.web(fromHexString, 0.);
        this.maxColour = Color.web(toHexString, 1.);
    }

    /**
     * Gets the amount of light that is initially present.
     *
     * @return A value between 0 and 1.
     */
    public double getInitialLight() {
        return this.initial;
    }

    /**
     * Gets the falloff divisor for the light.
     *
     * @return A value that controls the falloff of the light.
     */
    public double getFalloff() {
        return this.falloff;
    }

    /**
     * Gets the colour of the lighting when there is a minimal amount of lighting.
     *
     * @return The minimum light colour.
     */
    public Color getMinColour() {
        return this.minColour;
    }

    /**
     * Gets the max area.
     *
     * @return The minimum light colour.
     */
    public int getMaxArea() {
        return this.maxArea;
    }

    /**
     * Gets the colour of the lighting for full brightness light.
     *
     * @return The maximum light colour.
     */
    public Color getMaxColour() {
        return this.maxColour;
    }
    @Override
    public void setEffectScale(double scale) {
        this.effectScale = scale;
    }

    @Override
    public void draw(Level level, GraphicsContext context, Region cullingRegion) {
        final Set<Position> sources = getSources(level);
        final Set<Position> reachable = getReachablePositions(level);

        context.beginPath();

        // Iterate over all tiles in the region
        for (int y = cullingRegion.getMinY(); y < cullingRegion.getMaxY(); y++) {
            for (int x = cullingRegion.getMinX(); x < cullingRegion.getMaxX(); x++) {
                final Position position = new Position(x, y);

                final Color color = getLightingColour(position, sources, reachable);

                context.setStroke(color);
                context.setFill(color);

                // Draw to screen
                final int screenX = position.getX() * Level.TILE_WIDTH;
                final int screenY = position.getY() * Level.TILE_HEIGHT;
                context.fillRect(screenX, screenY,
                        Level.TILE_WIDTH + LIGHTING_OVERDRAW,
                        Level.TILE_HEIGHT + LIGHTING_OVERDRAW);
            }
        }

        context.stroke();
    }

    @Override
    public String serialize() {
        return String.format(SERIALIZATION_FORMAT,
                this.initial,
                this.falloff,
                this.maxArea,
                colorToHex(this.minColour),
                colorToHex(this.maxColour));
    }

    /**
     * Gets all sources that light will be emitted from.
     *
     * @param level The level containing the light sources.
     *
     * @return A set of positions that are sources of light.
     */
    protected Set<Position> getSources(Level level) {
        return level.getActorLayer().getAllActorPositions().stream()
                .collect(Collectors.toSet());
    }

    /**
     * Gets the positions that are reachable from a light source within the level.
     *
     * @param level The level in which the reachanle positions should be found.
     *
     * @return A set of positions that are reachable from at least one source.
     */
    protected Set<Position> getReachablePositions(Level level) {
        final ArrayList<Position> sources = new ArrayList<>();
        sources.addAll(level.getActorLayer().getAllActorPositions());

        final HashSet<Position> visited = new HashSet<>();
        final LinkedList<Position> unvisited = new LinkedList<>();

        // Iterate over all sources
        for (Position sourcePosition : sources) {
            unvisited.clear();
            unvisited.add(sourcePosition);

            int floodFillCycle = 0;
            // Iterate until unvisited is empty or exceeded max area
            while (!unvisited.isEmpty() && floodFillCycle <= this.maxArea) {

                // Get tile at current unvisited position
                final Position position = unvisited.removeFirst();
                final Optional<Tile> tile = level.getTileLayer().getTileAt(position);

                // If the tile exists, add neighbours to unvisited list
                if (tile.isPresent()) {

                    // North neighbour
                    final Position north = position.offset(Direction.NORTH);
                    final Optional<Tile> tileNorth = level.getTileLayer().getTileAt(north);
                    if (tileNorth.isPresent() && !(tileNorth.get() instanceof Wall)
                            && !visited.contains(north)) {
                        unvisited.add(north);
                    } else {
                        visited.add(north);
                    }
                    // East neighbour
                    final Position east = position.offset(Direction.EAST);
                    final Optional<Tile> tileEast = level.getTileLayer().getTileAt(east);
                    if (tileEast.isPresent() && !(tileEast.get() instanceof Wall)
                            && !visited.contains(east)) {
                        unvisited.add(east);
                    } else {
                        visited.add(east);
                    }
                    // South neighbour
                    final Position south = position.offset(Direction.SOUTH);
                    final Optional<Tile> tileSouth = level.getTileLayer().getTileAt(south);
                    if (tileSouth.isPresent() && !(tileSouth.get() instanceof Wall)
                            && !visited.contains(south)) {
                        unvisited.add(south);
                    } else {
                        visited.add(south);
                    }
                    // West neighbour
                    final Position west = position.offset(Direction.WEST);
                    final Optional<Tile> tileWest = level.getTileLayer().getTileAt(west);
                    if (tileWest.isPresent() && !(tileWest.get() instanceof Wall)
                            && !visited.contains(west)) {
                        unvisited.add(west);
                    } else {
                        visited.add(west);
                    }

                    // Position is now considered visited
                    visited.add(position);
                }
                floodFillCycle++;
            }
        }

        return visited;
    }

    /**
     * Gets the lighting colour at the specified position.
     *
     * @param position  The position to get the lighting colour for.
     * @param sources   The light sources.
     * @param reachable The positions that are reachable from a light source.
     *
     * @return The colour of the light at that position.
     */
    protected Color getLightingColour(Position position, Set<Position> sources, Set<Position> reachable) {
        // Find the minimum distance to a source
        double minDistance = Double.MAX_VALUE;
        for (final Position sourcePos : sources) {
            minDistance = Math.min(minDistance, position.distance(sourcePos));
        }

        // Calculate the lighting value and colour
        double lightingValue;
        if (reachable.contains(position)) {
            lightingValue = 0.0;
        } else {
            lightingValue = this.initial;
        }
        lightingValue = lightingValue + ((minDistance * minDistance) / (this.falloff * this.effectScale));
        lightingValue = Math.min(Math.max(lightingValue, 0.0), 1.0);

        return this.minColour.interpolate(this.maxColour, lightingValue);
    }

    /**
     * Converted a JavaFx Colour into a 6 long hex string.
     * 
     * @param value The colour.
     * @return The hex string.
     */
    protected String colorToHex(Color value) {
        return COLOUR_PREFIX + (formatValue(value.getRed()) + formatValue(value.getGreen())
                + formatValue(value.getBlue()));
    }

    /**
     * Formats a 0-1 colour value to 2 hex digits.
     * 
     * @param val The colour.
     * @return The hex string.
     */
    protected String formatValue(double val) {
        final String in = Integer.toHexString((int) Math.round(val * MAX_HEX_VALUE));
        return in.length() == 1 ? Integer.toString(0) + in : in;
    }
}
