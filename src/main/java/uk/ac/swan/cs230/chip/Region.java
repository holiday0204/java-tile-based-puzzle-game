package uk.ac.swan.cs230.chip;

import java.util.Objects;

/**
 * A rectangular region of positions.
 *
 * @author Tomas
 */
public class Region {
    /**
     * The message for the exception thrown when the origin is null.
     */
    private static final String ORIGIN_NULL_MESSAGE = "origin cannot be null.";
    /**
     * The message for the exception from when the provided width is invalid.
     */
    private static final String INVALID_WIDTH_MESSAGE = "invalid width: %d."
            + " width must be greater than or equal to 0.";
    /**
     * The message for the exception from when the provided height is invalid.
     */
    private static final String INVALID_HEIGHT_MESSAGE = "invalid height: %d."
            + " height must be greater than or equal to 0.";
    /**
     * The message for the exception thrown when the position is null.
     */
    private static final String POSITION_NULL_MESSAGE = "position cannot be null.";
    /**
     * The message for the exception thrown when the region bounds are invalid.
     */
    private static final String INVALID_REGION_MESSAGE = "invalid region bounds:"
            + " minX: %d, maxX: %d, minY: %d, maxY: %d.";
    /**
     * The minimum X coordinate included in this region.
     */
    private final int minX;
    /**
     * The maximum X coordinate included in this region.
     */
    private final int maxX;
    /**
     * The minimum Y coordinate included in this region.
     */
    private final int minY;
    /**
     * The maximum Y coordinate included in this region.
     */
    private final int maxY;

    /**
     * Constructs a new region with the top left corner at the origin and the
     * specified dimensions.
     * 
     * @param origin The top left corner of the region.
     * @param width  The width of the region.
     * @param height The height of the region.
     *
     * @throws NullPointerException     if origin is null.
     * @throws IllegalArgumentException if width or height is less than or equal to
     *                                  0.
     */
    public Region(Position origin, int width, int height) {
        Objects.requireNonNull(origin, ORIGIN_NULL_MESSAGE);
        if (width <= 0) {
            throw new IllegalArgumentException(String.format(INVALID_WIDTH_MESSAGE, width));
        }
        if (height <= 0) {
            throw new IllegalArgumentException(String.format(INVALID_HEIGHT_MESSAGE, height));
        }

        this.minX = origin.getX();
        this.maxX = origin.getX() + width;
        this.minY = origin.getY();
        this.maxY = origin.getY() + height;
    }

    /**
     * Constructs a new region with the specified min and max values for the X and Y
     * position.
     *
     * @param minX The minimum X value for the region.
     * @param maxX The maximum X value for the region.
     * @param minY The minimum Y value for the region.
     * @param maxY The maximum Y value for the region.
     *
     * @throws IllegalArgumentException if any minimum coordinate is less than a
     *                                  maximum coordinate.
     */
    public Region(int minX, int maxX, int minY, int maxY) {
        if (minX > maxX || minY > maxY) {
            throw new IllegalArgumentException(
                    String.format(INVALID_REGION_MESSAGE, minX, maxX, minY, maxY));
        }

        this.minX = minX;
        this.minY = minY;
        this.maxX = maxX;
        this.maxY = maxY;
    }

    /**
     * Gets the top left corner of this region.
     *
     * @return A position in the top left corner of this region.
     */
    public Position getTopLeftCorner() {
        return new Position(this.minX, this.minY);
    }

    /**
     * Gets the top right corner of this region.
     *
     * @return A position in the top right corner of this region.
     */
    public Position getTopRightCorner() {
        return new Position(this.maxX, this.minY);
    }

    /**
     * Gets the bottom right corner of this region.
     *
     * @return A position in the bottom right of this region.
     */
    public Position getBottomRightCorner() {
        return new Position(this.maxX, this.maxY);
    }

    /**
     * Gets the bottom left corner of this region.
     *
     * @return A position in the bottom left corner of this region.
     */
    public Position getBottomLeftCorner() {
        return new Position(this.minX, this.maxY);
    }

    /**
     * Gets the minimum X coordinate of this region.
     *
     * @return An X coordinate.
     */
    public int getMinX() {
        return this.minX;
    }

    /**
     * Gets the maximum X coordinate of this region.
     *
     * @return An X coordinate.
     */
    public int getMaxX() {
        return this.maxX;
    }

    /**
     * Gets the minimum Y coordinate of this region.
     *
     * @return A Y coordinate.
     */
    public int getMinY() {
        return this.minY;
    }

    /**
     * Gets the maximum Y coordinate of this region.
     *
     * @return A Y coordinate.
     */
    public int getMaxY() {
        return this.maxY;
    }

    /**
     * Checks if the given position is within the bounds of this region.
     *
     * @param position The position to check
     *
     * @return {@code true} if the position is within this region, {@code false}
     *         otherwise.
     */
    public boolean isWithinBounds(Position position) {
        Objects.requireNonNull(position, POSITION_NULL_MESSAGE);

        return position.getX() >= this.minX && position.getX() < this.maxX
                && position.getY() >= this.minY && position.getY() < this.maxY;
    }

    /**
     * Produces a new region that is made larger by the specified expand value along
     * each side.
     *
     * @param expandX The amount to expand on each side on the X axis.
     * @param expandY The amount to expand on each side on the Y axis.
     *
     * @return The expanded region.
     */
    public Region expand(int expandX, int expandY) {
        return new Region(minX - expandX, maxX + expandX, minY - expandY, maxY + expandY);
    }
}
