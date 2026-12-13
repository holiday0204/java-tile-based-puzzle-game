package uk.ac.swan.cs230.chip.item;

/**
 * The Colour of a Key.
 * 
 * @author Eris
 */
public enum KeyColour {
    /**
     * The Red key colour.
     */
    RED,
    /**
     * The Green key colour.
     */
    GREEN,
    /**
     * The Blue key colour.
     */
    BLUE,
    /**
     * The Yellow key colour.
     */
    YELLOW;

    /** Yellow as a string. */
    private static final String YELLOW_STRING = "Y";
    /** Red as a string. */
    private static final String RED_STRING = "R";
    /** Green as a string. */
    private static final String GREEN_STRING = "G";
    /** Blue as a string. */
    private static final String BLUE_STRING = "B";
    /** Exception for when an invalid string is parsed. */
    private static final String INVALID_STRING_FORMAT = "String '%s' cannot be converted to a Colour";

    @Override
    public String toString() {
        return switch (this) {
            case BLUE -> BLUE_STRING;
            case GREEN -> GREEN_STRING;
            case RED -> RED_STRING;
            case YELLOW -> YELLOW_STRING;
        };
    }

    /**
     * Parse a KeyColour from its String representation.
     * 
     * @param string The string to be read.
     * @return The colour if parsed correct.
     * @throws IllegalArgumentException if invalid format.
     */
    public static KeyColour fromString(String string) {
        return switch (string) {
            case BLUE_STRING -> BLUE;
            case GREEN_STRING -> GREEN;
            case RED_STRING -> RED;
            case YELLOW_STRING -> YELLOW;
            default -> throw new IllegalArgumentException(
                    String.format(INVALID_STRING_FORMAT, string));
        };
    }

}
