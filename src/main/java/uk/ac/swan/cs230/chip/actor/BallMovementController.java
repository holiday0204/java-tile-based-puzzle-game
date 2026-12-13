package uk.ac.swan.cs230.chip.actor;

import java.util.Objects;
import java.util.Optional;

import uk.ac.swan.cs230.chip.Direction;
import uk.ac.swan.cs230.chip.Position;
import uk.ac.swan.cs230.chip.tile.Tile;

/**
 * A movement controller for the motion of a ball.
 * The ball moves along a fixed direction until it collides with something
 * at which point it reverses direction.
 */
public class BallMovementController implements MovementController {
    /**
     * The message of the exception when the provided actor is null.
     */
    private static final String ACTOR_NULL_MESSAGE = "actor cannot be null.";
    /**
     * The message of the exception when the provided direction is null.
     */
    private static final String DIRECTION_NULL_MESSAGE = "direction cannot be null";

    /**
     * The direction the ball is moving in.
     */
    private Direction direction;

    /**
     * Constructs a new BallMovementController moving in the specified direction.
     *
     * @param direction The direction the ball should be moving in initially.
     */
    public BallMovementController(Direction direction) {
        this.direction = Objects.requireNonNull(direction, DIRECTION_NULL_MESSAGE);
    }

    /**
     * Get the direction the ball is currently moving.
     * @return The direction
     */
    public Direction getCurrentDirection() {
        return this.direction;
    }

    @Override
    public Optional<Direction> getNextDirection(Actor actor) {
        Objects.requireNonNull(actor, ACTOR_NULL_MESSAGE);

        if (isTraversable(actor, this.direction)) {
            return Optional.of(this.direction);
        } else {
            this.direction = this.direction.reverse();

            if (isTraversable(actor, this.direction)) {
                return Optional.of(this.direction);
            } else {
                return Optional.empty();
            }
        }
    }

    /**
     * Checks if the provided actor would collide with another actor at the specified position.
     *
     * @param actor The actor to check to collision for.
     * @param position The position to check the collision at.
     *
     * @return {@code true} if the actor is colliding with another actor, {@code false} otherwise.
     */
    private boolean isCollidingWithActor(Actor actor, Position position) {
        final Optional<Actor> collidingActor = actor.getActorLayer().getActor(position);

        if (collidingActor.isPresent()) {
            return collidingActor.get() instanceof Monster
                || collidingActor.get() instanceof Block;
        } else {
            return false;
        }
    }

    /**
     * Checks if an actor can traverse the level in the provided direction.
     *
     * @param actor The actor to check the traversal conditions for.
     * @param direction The direction that actor is moving in.
     *
     * @return {@code true} if the actor can travese in the given direction, {@code false} otherwise.
     */
    private boolean isTraversable(Actor actor, Direction direction) {
        final Position currentPosition = actor.getPosition();
        final Position nextPosition = currentPosition.offset(direction);

        final Optional<Tile> currentTile = actor.getActorLayer().getLevel().getTileLayer().getTileAt(currentPosition);
        final Optional<Tile> nextTile = actor.getActorLayer().getLevel().getTileLayer().getTileAt(nextPosition);

        return currentTile.isPresent() && nextTile.isPresent()
            && currentTile.get().isExitable(actor, direction)
            && nextTile.get().isEnterable(actor, direction)
            && !isCollidingWithActor(actor, nextPosition);
    }
}

