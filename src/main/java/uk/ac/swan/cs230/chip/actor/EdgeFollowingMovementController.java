package uk.ac.swan.cs230.chip.actor;

import java.util.Objects;
import java.util.Optional;

import uk.ac.swan.cs230.chip.Direction;
import uk.ac.swan.cs230.chip.Position;
import uk.ac.swan.cs230.chip.tile.Tile;

/**
 * Controls the movement of an actor by following the edges of the map or
 * obstacles within it.
 * The actor can either follow the left or right edges based on the specified
 * behavior.
 */
public class EdgeFollowingMovementController implements MovementController {
    /**
     * The serialised string for the left direction.
     */
    public static final String LEFT_STRING = "L";
    /**
     * The serialised string for the right direction.
     */
    public static final String RIGHT_STRING = "R";
    /**
     * The message of the exception when the provided actor is null.
     */
    private static final String ACTOR_NULL_MESSAGE = "actor cannot be null.";

    /**
     * Indicates whether the controller is set to left following mode.
     * If false, it is set to right following mode.
     */
    private final boolean leftFollowing;

    /**
     * The direction in which the actor is moving.
     */
    private Direction direction;

    /**
     * Constructs a new EdgeFollowingMovementController.
     *
     * @param direction     The initial direction of the actor.
     * @param leftFollowing if true, the actor will follow the left edges;
     *                      if false, the actor will follow the right edges.
     */
    public EdgeFollowingMovementController(Direction direction, boolean leftFollowing) {
        this.direction = direction;
        this.leftFollowing = leftFollowing;
    }

    /**
     * Gets the next direction that the actor should move in based on the
     * edge-following behavior.
     *
     * @param actor The actor for which the direction to move should be determined.
     *
     * @return An Optional containing the next direction if there is a valid move;
     *         an empty Optional otherwise.
     */
    @Override
    public Optional<Direction> getNextDirection(Actor actor) {
        Objects.requireNonNull(actor, ACTOR_NULL_MESSAGE);

        final Direction nextDirection = determineNextDirection(actor, direction);

        if (nextDirection != null) {
            this.direction = nextDirection;
        }

        return Optional.ofNullable(nextDirection);
    }

    /**
     * Gets if the controller is left following.
     * 
     * @return True if left following.
     */
    public boolean getIsLeftFollowing() {
        return this.leftFollowing;
    }

    /**
     * Gets the direction of the controllerr.
     * 
     * @return The direction.
     */
    public Direction getMoveDirection() {
        return this.direction;
    }

    /**
     * Determines if the actor is colliding with another actor at the specified
     * position.
     *
     * @param actor    The actor to check the collision for.
     * @param position The position to check the collision at.
     * @return true if there is a collision; false otherwise.
     */
    private boolean isCollidingWithActor(Actor actor, Position position) {
        final Optional<Actor> collidingActor = actor.getActorLayer().getActor(position);

        return collidingActor.isPresent()
                && (collidingActor.get() instanceof Monster || collidingActor.get() instanceof Block);
    }

    /**
     * Determines if the actor can traverse to the next position based on the
     * current direction.
     *
     * @param actor     The actor to check the traversal conditions for.
     * @param direction The direction the actor is attempting to move in.
     * @return true if the actor can traverse in the given direction; false
     *         otherwise.
     */
    private boolean isTraversable(Actor actor, Direction direction) {
        final Position currentPosition = actor.getPosition();
        final Position nextPosition = currentPosition.offset(direction);

        final Optional<Tile> currentTile = actor.getActorLayer().getLevel().getTileLayer().getTileAt(currentPosition);
        final Optional<Tile> nextTile = actor.getActorLayer().getLevel().getTileLayer().getTileAt(nextPosition);

        // Assuming Tile class has a method isTraversable()
        return nextTile.isPresent() && currentTile.isPresent()
                && nextTile.get().isEnterable(actor, direction)
                && currentTile.get().isExitable(actor, direction)
                && !isCollidingWithActor(actor, nextPosition);
    }

    /**
     * Determines the next direction for the actor based on the edge-following
     * behavior.
     *
     * @param actor     The actor whose next direction is to be determined.
     * @param direction The current direction of the actor.
     * @return The next direction for the actor to move in.
     */
    private Direction determineNextDirection(Actor actor, Direction direction) {
        final Direction leftDirection = direction.left();
        final Direction rightDirection = direction.right();
        final Direction forwardDirection = direction;
        final Direction oppositeDirection = direction.reverse();

        if (leftFollowing) {
            if (isTraversable(actor, leftDirection)) {
                return leftDirection;
            } else if (isTraversable(actor, forwardDirection)) {
                return forwardDirection;
            } else if (isTraversable(actor, rightDirection)) {
                return rightDirection; // Turn right if left and forward are not possible
            } else if (isTraversable(actor, oppositeDirection)) {
                return oppositeDirection;
            } else {
                return null;
            }
        } else {
            if (isTraversable(actor, rightDirection)) {
                return rightDirection;
            } else if (isTraversable(actor, forwardDirection)) {
                return forwardDirection;
            } else if (isTraversable(actor, leftDirection)) {
                return leftDirection; // Turn right if left and forward are not possible
            } else if (isTraversable(actor, oppositeDirection)) {
                return oppositeDirection;
            } else {
                return null;
            }
        }
    }
}
