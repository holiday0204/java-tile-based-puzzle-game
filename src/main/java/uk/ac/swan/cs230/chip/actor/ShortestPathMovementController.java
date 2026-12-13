package uk.ac.swan.cs230.chip.actor;

import java.util.Optional;
import java.util.PriorityQueue;
import java.util.Random;
import java.util.function.Function;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import uk.ac.swan.cs230.chip.Direction;
import uk.ac.swan.cs230.chip.Position;
import uk.ac.swan.cs230.chip.tile.Tile;
import uk.ac.swan.cs230.chip.tile.TileLayer;

/**
 * A movement controller that always moves along the shortest path to the target
 * actor.
 *
 * @author Tomas O'Shea
 */
public class ShortestPathMovementController implements MovementController {
    /**
     * The messages for the exception thrown when distanceCalculator is null.
     */
    private static final String DISTANCE_CALCULATOR_NULL_MESSAGE = "distanceCalculator cannot be null.";
    /**
     * The message for the exception thrown when the target is null.
     */
    private static final String TARGET_NULL_MESSAGE = "target cannot be null.";
    /**
     * The message for the exception thrown when actor is null.
     */
    private static final String ACTOR_NULL_MESSAGE = "actor cannot be null.";
    /**
     * The graph cost of the starting position.
     */
    private static final int INITIAL_GRAPH_COST = 0;
    /**
     * The cost of traversing between two positions.
     */
    private static final int TRAVERSAL_COST = 1;
    /**
     * The minimum length for which a path contains movement.
     */
    private static final int MINIMUM_PATH_LENGTH = 2;
    /**
     * The distance calculator to be used for calculating node costs.
     */
    private final DistanceCalculator distanceCalculator;
    /**
     * Function to calculate the target actor.
     */
    private Optional<Function<Actor, Actor>> targetCalculator;
    /**
     * The actor that is being targetted by this shortest path movement controller.
     */
    private Actor target;

    /**
     * Constructs a new ShortestPathMovementController with the specified
     * distanceCalculator and no target.
     * 
     * @param distanceCalculator The calculator for the distance between positions.
     *
     * @throws NullPointerException if distanceCalculator is null.
     */
    public ShortestPathMovementController(DistanceCalculator distanceCalculator) {
        this.distanceCalculator = Objects.requireNonNull(distanceCalculator, DISTANCE_CALCULATOR_NULL_MESSAGE);
    }

    /**
     * Constructs a new ShortestPathMovementController with the specified
     * distanceCalculator and the specified target.
     *
     * @param distanceCalculator The calculator for the distance between positions.
     * @param target             The actor that should be moved towards.
     * 
     * @throws NullPointerException if distanceCalculator or target is null.
     */
    public ShortestPathMovementController(DistanceCalculator distanceCalculator, Actor target) {
        this(distanceCalculator);
        this.target = Objects.requireNonNull(target, TARGET_NULL_MESSAGE);
    }

    /**
     * Constructs a new ShortestPathMovementController with the specified target.
     * A distance calculator is used that assumes movement along only one axis at a
     * time.
     * 
     * @param target The actor that should be moved towards.
     *
     * @throws NullPointerException if target is null.
     */
    public ShortestPathMovementController(Actor target) {
        this();
        this.target = Objects.requireNonNull(target, TARGET_NULL_MESSAGE);
    }

    /**
     * Constructs a new ShortestPathMovementController with a function to get the
     * target.
     * A distance calculator is used that assumes movement along only one axis at a
     * time.
     * 
     * @param targetCalculator The function to calculate the target with.
     *
     * @throws NullPointerException if calculator is null.
     */
    public ShortestPathMovementController(Function<Actor, Actor> targetCalculator) {
        this();
        this.targetCalculator = Optional.of(targetCalculator);
    }

    /**
     * Constructs a new ShortestPathMovementController with no target.
     * A distance calculator is used that assumes movement along only one axis at a
     * time.
     */
    public ShortestPathMovementController() {
        this((fromPosition, toPosition) -> fromPosition.manhattanDistance(toPosition));
    }

    /**
     * Sets the target that this movement controller should move towards.
     *
     * @param target The actor that should be moved towards.
     *
     * @throws NullPointerException if target is null.
     */
    public void setTarget(Actor target) {
        this.target = Objects.requireNonNull(target, TARGET_NULL_MESSAGE);
    }

    @Override
    public Optional<Direction> getNextDirection(Actor actor) {
        Objects.requireNonNull(actor, ACTOR_NULL_MESSAGE);

        if (this.targetCalculator.isPresent() && this.target == null) {
            this.target = this.targetCalculator.get().apply(actor);
        }

        if (target == null) {
            // No target has been set.
            return Optional.empty();
        }

        return findShortestPath(actor)
                .flatMap(this::getDirectionFromPath)
                .or(() -> this.getRandomDirection(actor));
    }

    /**
     * Gets a random direction.
     *
     * @param actor The actor.
     * @return An optional containing a random direction that is never empty.
     */
    private Optional<Direction> getRandomDirection(Actor actor) {
        final Direction[] directions = Direction.values();

        final Random randomNumberGenerator = new Random();

        final TileLayer tileLayer = actor.getActorLayer().getLevel().getTileLayer();
        final Direction direction = directions[randomNumberGenerator.nextInt(directions.length)];

        final Tile fromTile = tileLayer.getTileAt(actor.getPosition()).get();
        final Optional<Tile> toTile = tileLayer.getTileAt(actor.getPosition().offset(direction));
        if (fromTile.isExitable(actor, direction) && toTile.isPresent()
                && toTile.get().isEnterable(actor, direction)) {
            return Optional.of(direction);
        }
        return Optional.empty();
    }

    /**
     * Retrieves the next direction to move from a path.
     * 
     * @param path The list of positions in the path.
     *
     * @return The direction to move in or empty if the path did not include
     *         movement.
     */
    private Optional<Direction> getDirectionFromPath(List<Position> path) {
        // Avoid checking the entire linked list to get the length.
        if (path.stream().limit(MINIMUM_PATH_LENGTH).count() == MINIMUM_PATH_LENGTH) {
            final Position startPosition = path.get(0);
            final Position nextPosition = path.get(1);

            return Optional.of(startPosition.directionTo(nextPosition));
        } else {
            return Optional.empty();
        }
    }

    /**
     * Finds the shortest path to the target for the specified actor.
     *
     * @param actor The actor for which the path should be found.
     *
     * @return A list of positions forming the path to take or empty if a path could
     *         not be found.
     */
    private Optional<List<Position>> findShortestPath(Actor actor) {
        final PriorityQueue<PrioritisedPosition> queue = new PriorityQueue<>();
        final Map<Position, Position> shortestAccess = new HashMap<>();
        final Map<Position, Double> costs = new HashMap<>();

        final double distance = this.distanceCalculator.calculateDistance(actor.getPosition(), target.getPosition());
        queue.add(new PrioritisedPosition(actor.getPosition(), INITIAL_GRAPH_COST, distance));

        PrioritisedPosition currentBest = queue.poll();

        while (currentBest != null && !currentBest.position().equals(target.getPosition())) {
            for (Direction direction : Direction.values()) {
                updateQueueAndAccessForDirection(actor, currentBest, direction, queue, shortestAccess, costs);
            }

            currentBest = queue.poll();
        }

        if (currentBest != null) {
            return Optional.of(reconstructPath(actor.getPosition(), shortestAccess));
        } else {
            return Optional.empty();
        }
    }

    /**
     * Reconstruct a path from the shortest accessible positions from a given
     * position.
     * This method assumes that a path exists and has been found.
     *
     * @param startPosition  The position to start from.
     * @param shortestAccess A map from each position to the position with the
     *                       shortest path to that position.
     *
     * @return A list of the positions that form the path.
     */
    private List<Position> reconstructPath(Position startPosition, Map<Position, Position> shortestAccess) {
        final LinkedList<Position> path = new LinkedList<>();

        Position currentPosition = target.getPosition();
        path.push(currentPosition);

        while (!currentPosition.equals(startPosition)) {
            currentPosition = shortestAccess.get(currentPosition);

            path.push(currentPosition);
        }

        return path;
    }

    /**
     * Updates the pathfinding queue and the accessable information for the given
     * direction.
     *
     * @param actor          The actor for which pathfinding is being performed.
     * @param currentBest    The current lowest cost item from the queue.
     * @param direction      The direction in which the checks should be performed.
     * @param queue          The queue containing the positions that should be
     *                       searched next.
     * @param shortestAccess A map from each position to the position with the
     *                       shortest path to that position..
     * @param costs          The cost to reach each position.
     */
    private void updateQueueAndAccessForDirection(
            Actor actor,
            PrioritisedPosition currentBest,
            Direction direction,
            PriorityQueue<PrioritisedPosition> queue,
            Map<Position, Position> shortestAccess,
            Map<Position, Double> costs) {
        final Position nextPosition = currentBest.position().offset(direction);

        if (isTraversable(actor, currentBest.position(), nextPosition, direction)) {
            final double distance = distanceCalculator.calculateDistance(nextPosition, target.getPosition());

            final PrioritisedPosition nextPositionCost = new PrioritisedPosition(
                    nextPosition,
                    currentBest.graphCost() + TRAVERSAL_COST,
                    distance);

            if (!(costs.containsKey(nextPosition) && costs.get(nextPosition) <= nextPositionCost.getCost())) {
                queue.add(nextPositionCost);
                shortestAccess.put(nextPosition, currentBest.position());
                costs.put(nextPosition, nextPositionCost.getCost());
            }
        }
    }

    /**
     * Checks whether the given actor can travese between the given positions.
     *
     * @param actor           The actor to check traversability for.
     * @param currentPosition The current position of the actor.
     * @param nextPosition    The next position thet actor is trying to move to.
     * @param direction       The direction the actor is moving in.
     *
     * @return {@code true} if the actor can travese in the given direction,
     *         {@code false} otherwise.
     */
    private boolean isTraversable(
            Actor actor,
            Position currentPosition,
            Position nextPosition,
            Direction direction) {
        final Optional<Tile> currentTile = actor.getActorLayer().getLevel().getTileLayer().getTileAt(currentPosition);
        final Optional<Tile> nextTile = actor.getActorLayer().getLevel().getTileLayer().getTileAt(nextPosition);

        if (currentTile.isPresent() && nextTile.isPresent()) {
            final Optional<Actor> actorAtNext = actor.getActorLayer().getActor(nextPosition);

            return currentTile.get().isExitable(actor, direction)
                    && nextTile.get().isEnterable(actor, direction)
                    && !(actorAtNext.isPresent() && !(actorAtNext.get() instanceof Character));
        } else {
            return false;
        }
    }
}
