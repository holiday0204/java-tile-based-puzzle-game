package uk.ac.swan.cs230.chip.actor;

import uk.ac.swan.cs230.chip.Position;

/**
 * A record holding a position with an associated priority.PrioritisedPosition.
 *
 * @param position The position that is to be prioritised.
 * @param graphCost The cost of the position in the graph.
 * @param distanceCost The cost based on the distance calculator.
 */
record PrioritisedPosition(Position position, int graphCost, double distanceCost)
        implements Comparable<PrioritisedPosition> {
    /**
     * Gets the priority of this priortised position.
     */
    public double getCost() {
        return (double) this.graphCost() + this.distanceCost();
    }

    @Override
    public int compareTo(PrioritisedPosition other) {
        final double cost = this.getCost();
        final double otherCost = other.getCost();

        // Sort by reversed cost.
        return Double.compare(cost, otherCost);
    }
}

