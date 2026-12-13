package uk.ac.swan.cs230.chip.tile;

import uk.ac.swan.cs230.chip.Direction;

/**
 * Enum to describe the corner orientation of a tile.
 * 
 * @author Eris
 */
public enum Corner {
    /**
     * The corner from the north facing side to the east facing side.
     */
    NORTH_EAST(Direction.NORTH, Direction.EAST),
    /**
     * The corner from the south facing side to the east facing.
     */
    SOUTH_EAST(Direction.SOUTH, Direction.EAST),
    /**
     * The corner from the south facing side to the west facing side.
     */
    SOUTH_WEST(Direction.SOUTH, Direction.WEST),
    /**
     * The corner from the north facing side to the west facing side.
     */
    NORTH_WEST(Direction.NORTH, Direction.WEST);

    /** String representing South West. */
    private static final String SOUTH_WEST_STRING = "SW";
    /** String representing South East. */
    private static final String SOUTH_EAST_STRING = "SE";
    /** String representing North West. */
    private static final String NORTH_WEST_STRING = "NW";
    /** String representing North East. */
    private static final String NORTH_EAST_STRING = "NE";

    /** Exception for when an invalid string is parsed. */
    private static final String INVALID_STRING_FORMAT = "String '%s' cannot be converted to a Direction";
    /**
     * The vertical direction in which this corner lies..
     */
    private final Direction vertical;
    /**
     * The horizontal direction in which this corner lies.
     */
    private final Direction horizontal;

    /**
     * Constructs a new Corner from a vertical and horizontal direction.
     *
     * @param vertical   The vertical direction in which this corner lies.
     * @param horizontal The horizonatal direction in which this corner lies.
     */
    Corner(Direction vertical, Direction horizontal) {
        this.vertical = vertical;
        this.horizontal = horizontal;
    }

    /**
     * Gets the vertical direction in which this corner lies.
     * 
     * @return A vertical direction.
     */
    public Direction getVerticalDirection() {
        return vertical;
    }

    /**
     * Gets the horizontal direction in which this corner lies.
     *
     * @return A horizontal direction.
     */
    public Direction getHorizontalDirection() {
        return horizontal;
    }

    /**
     * Create a corner from a String.
     * 
     * @param string The string to parse.
     * @return The parsed corner.
     * @throws IllegalArgumentException if invalid string format.
     */
    public static Corner fromString(String string) {
        return switch (string.toUpperCase()) {
            case NORTH_EAST_STRING -> NORTH_EAST;
            case SOUTH_EAST_STRING -> SOUTH_EAST;
            case SOUTH_WEST_STRING -> SOUTH_WEST;
            case NORTH_WEST_STRING -> NORTH_WEST;
            default -> throw new IllegalArgumentException(
                    String.format(INVALID_STRING_FORMAT, string));
        };
    }

    @Override
    public String toString() {
        return switch (this) {
            case NORTH_EAST -> NORTH_EAST_STRING;
            case NORTH_WEST -> NORTH_WEST_STRING;
            case SOUTH_EAST -> SOUTH_EAST_STRING;
            case SOUTH_WEST -> SOUTH_WEST_STRING;
        };
    }
}
