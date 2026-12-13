package uk.ac.swan.cs230.chip.actor;

import java.util.Optional;

import uk.ac.swan.cs230.chip.Direction;

/**
 * A controller that controls the motion of an actor in the level.
 * MovementController determines the direction in which an actor should move
 * on each tick in which the actor moves.
 */
public interface MovementController {
    /**
     * Gets the next direction that the actor should move in.
     *
     * @param actor The actor for which the direction to move should be determined.
     *
     * @return An optional containing the direction to move in or empty
     *         if the actor should not move.
     */
    Optional<Direction> getNextDirection(Actor actor);
}

