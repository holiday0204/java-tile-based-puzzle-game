package uk.ac.swan.cs230.chip;

import java.util.Objects;

/**
 * Represents the position of an object in a 2D space.
 */
public class Position {
    /**
     * The message for the exception when the provided direction is null.
     */
    private static final String DIRECTION_NULL_MESSAGE = "direction cannot be null.";
    /** The x value of the Position. */
    private int x;
    /** The y value of the Position. */
    private int y;

    /**
     * Constructs a Position object with the specified x and y coordinates.
     *
     * @param x The x-coordinate.
     * @param y The y-coordinate.
     */
    public Position(int x, int y) {
        this.x = x;
        this.y = y;
    }

    /**
     * Gets the x-coordinate of the position.
     *
     * @return The x-coordinate.
     */
    public int getX() {
        return x;
    }

    /**
     * Gets the y-coordinate of the position.
     *
     * @return The y-coordinate.
     */
    public int getY() {
        return y;
    }

    /**
     * Calculates the Manhattan distance between this position and another position.
     *
     * @param toPosition The other position.
     * @return The Manhattan distance between the positions.
     */
    public int manhattanDistance(Position toPosition) {
        return Math.abs(this.x - toPosition.getX()) + Math.abs(this.y - toPosition.getY());
    }

    /**
     * Calculates the Euclidean distance between this position and another position.
     *
     * @param toPosition The other position.
     * @return The Euclidean distance between the positions.
     */
    public double distance(Position toPosition) {
        final int dx = this.x - toPosition.getX();
        final int dy = this.y - toPosition.getY();
        return Math.sqrt(dx * dx + dy * dy);
    }

    /**
     * Calculates the position obtained by moving in the specified direction from
     * this position.
     *
     * @param direction The direction to move.
     * @return The new position after moving in the specified direction.
     */
    public Position offset(Direction direction) {
        Objects.requireNonNull(direction, DIRECTION_NULL_MESSAGE);
        return switch (direction) {
            case NORTH -> new Position(this.x, this.y - 1);
            case EAST -> new Position(this.x + 1, this.y);
            case SOUTH -> new Position(this.x, this.y + 1);
            case WEST -> new Position(this.x - 1, this.y);
        };
    }

    /**
     * Calculates the position obtained by moving by the specified offset from this
     * position.
     *
     * @param offsetX The offset in the x-direction.
     * @param offsetY The offset in the y-direction.
     * @return The new position after moving by the specified offset.
     */
    public Position offset(int offsetX, int offsetY) {
        return new Position(this.x + offsetX, this.y + offsetY);
    }

    /**
     * Calculates the direction from this position to another position.
     *
     * @param toPosition The target position.
     * @return The direction from this position to the target position.
     */
    public Direction directionTo(Position toPosition) {
        final int dx = toPosition.getX() - this.x;
        final int dy = toPosition.getY() - this.y;

        if (Math.abs(dx) > Math.abs(dy)) {
            if (dx > 0) {
                return Direction.EAST;
            } else {
                return Direction.WEST;
            }
        } else if (Math.abs(dy) > Math.abs(dx)) {
            if (dy > 0) {
                return Direction.SOUTH;
            } else {
                return Direction.NORTH;
            }
        }
        return Direction.NORTH;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        final Position other = (Position) o;
        return this.x == other.x && this.y == other.getY();
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y);
    }
}
