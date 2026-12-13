package uk.ac.swan.cs230.chip;

/**
 * A direction that an actor can move in or that an actor can face.
 *
 * @author Tomas O'Shea
 */
public enum Direction {
    /**
     * A direction for an actor moving north.
     */
    NORTH,
    /**
     * A direction for an actor moving south.
     */
    SOUTH,
    /**
     * A direction for an actor moving east.
     */
    EAST,
    /**
     * A direction for an actor moving west.
     */
    WEST;

    /**
     * The string representation of no direction.
     */
    public static final String NO_DIRECTION_STRING = "-";
    /** Exception for when an invalid string is parsed. */
    private static final String INVALID_STRING_FORMAT = "String '%s' cannot be converted to a Direction";
    /** North in a string representation. */
    private static final String NORTH_STRING = "N";
    /** East in a string representation. */
    private static final String EAST_STRING = "E";
    /** South in a string representation. */
    private static final String SOUTH_STRING = "S";
    /** West in a string representation. */
    private static final String WEST_STRING = "W";

    /**
     * Gets the direction that is to the left of an actor moving in this direction.
     *
     * @return The direction that is 90 degrees counterclockwise of this direction.
     */
    public Direction left() {
        return switch (this) {
            case EAST -> NORTH;
            case NORTH -> WEST;
            case SOUTH -> EAST;
            case WEST -> SOUTH;
        };
    }

    /**
     * Gets the direction that is to the right of an actor moving in this direction.
     *
     * @return The direction that is 90 degrees clockwise of this direction.
     */
    public Direction right() {
        return switch (this) {
            case EAST -> SOUTH;
            case NORTH -> EAST;
            case SOUTH -> WEST;
            case WEST -> NORTH;
        };
    }

    /**
     * Reverses a direction.
     *
     * @return The direction that is in the opposite to this direction.
     */
    public Direction reverse() {
        return switch (this) {
            case EAST -> WEST;
            case NORTH -> SOUTH;
            case SOUTH -> NORTH;
            case WEST -> EAST;
        };
    }

    /**
     * Parse a Direction from its String representation.
     * 
     * @param string The string to be read.
     * @return The direction if parsed correct.
     * @throws IllegalArgumentException if invalid format.
     */
    public static Direction fromString(String string) {
        return switch (string.toUpperCase()) {
            case NORTH_STRING -> Direction.NORTH;
            case EAST_STRING -> Direction.EAST;
            case SOUTH_STRING -> Direction.SOUTH;
            case WEST_STRING -> Direction.WEST;
            default -> throw new IllegalArgumentException(
                    String.format(INVALID_STRING_FORMAT, string));
        };
    }

    @Override
    public String toString() {
        return switch (this) {
            case NORTH -> NORTH_STRING;
            case EAST -> EAST_STRING;
            case SOUTH -> SOUTH_STRING;
            case WEST -> WEST_STRING;
        };
    }
}
