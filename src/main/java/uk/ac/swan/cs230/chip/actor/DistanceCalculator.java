package uk.ac.swan.cs230.chip.actor;

import uk.ac.swan.cs230.chip.Position;

/**
 * A functional interface for a function that calculates the distance between two positions.
 * Here the word "distance" refers to any estimator of the cost of traversing the level between
 * two positions.
 * <p>
 * A function implementing this interface must satisfy certain properties for it to be used
 * with {@code ShortestPathMovementController}. The distance function must never overestimate
 * the distance that must be travelled. That is, it must be an admissable function.
 * Furthermore, it should be consistent. That is, it should decrease monotonically as the
 * target position is approached.
 * </p>
 *
 * @see uk.ac.swan.cs230.chip.actor.ShortestPathMovementController
 *
 * @author Tomas O'Shea
 */
@FunctionalInterface
public interface DistanceCalculator {
    /**
     * Calculates the distance from {@code fromPosition} to {@code toPosition}.
     *
     * @param fromPosition The position from which to calculate distance.
     * @param toPosition The position to which to calculate distance.
     *
     * @return The distance between the two positions.
     */
    double calculateDistance(Position fromPosition, Position toPosition);
}

