package uk.ac.swan.cs230.chip.actor;

import java.util.Objects;
import java.util.Optional;

import uk.ac.swan.cs230.chip.Position;
import uk.ac.swan.cs230.chip.Direction;
import uk.ac.swan.cs230.chip.GameTimer;
import uk.ac.swan.cs230.chip.sprite.Sprite;

/**
 * Represents an actor in a game, which can be placed on an ActorLayer.
 * This class provides a basic structure for game actors with various properties
 * and behaviors.
 */
public abstract class Actor implements Comparable<Actor> {

    /** The path to an actor sprite. */
    public static final String SPRITE_PATH = "/sprite/actor/";

    /**
     * The message for the exception produced when position is null.
     */
    private static final String POSITION_NULL_MESSAGE = "position cannot be null.";
    /**
     * The message for the exception produced when sprite is null.
     */
    private static final String SPRITE_NULL_MESSAGE = "sprite cannot be null.";

    /**
     * The layer to which the actor belongs.
     */
    private ActorLayer actorLayer;

    /**
     * The position of the actor in the game world.
     */
    private Position position;

    /**
     * The sprite representing the actor's visual appearance.
     */
    private Sprite currentSprite;

    /**
     * Constructs an actor with the specified actor layer.
     * 
     * @param actorLayer The layer on which the actor is placed.
     */
    public Actor(ActorLayer actorLayer) {
        this.actorLayer = actorLayer;
    }

    /**
     * Gets the actor layer to which the actor belongs.
     *
     * @return The actor layer.
     */
    public ActorLayer getActorLayer() {
        return actorLayer;
    }

    /**
     * Gets the position of the actor.
     *
     * @return The position of the actor.
     */
    public Position getPosition() {
        return position;
    }

    /**
     * Sets the position of the actor.
     *
     * @param position The new position of the actor.
     */
    public void setPosition(Position position) {
        if (position == null) {
            throw new NullPointerException(POSITION_NULL_MESSAGE);
        } else {
            this.position = position;
        }
    }

    /**
     * Indicates whether the actor should be updated in the game loop.
     * This method is used to determine whether to process updates for the actor.
     *
     * @return true if the actor should be updated, false otherwise.
     */
    public boolean shouldUpdate() {
        final GameTimer timer = this.actorLayer.getLevel().getTimer();
        return timer.getCurrentTick() % this.getTickRate() == 0;
    }

    /**
     * Kills the actor.
     * This method is used to handle the destruction or removal of an actor.
     */
    public abstract void kill();

    /**
     * Gets the priority for the actor's movement.
     *
     * @return The priority for movement.
     */
    public abstract int getMovePriority();

    /**
     * Gets the tick rate of the actors movement.
     * 
     * @return The ticks rate of the actor.
     */
    public abstract int getTickRate();

    /**
     * Gets the direction in which the actor should move.
     *
     * @return An optional representing the movement direction.
     */
    public abstract Optional<Direction> getMoveDirection();

    /**
     * Gets the current sprite associated with the actor.
     *
     * @return The current sprite.
     */
    public Sprite getCurrentSprite() {
        return Objects.requireNonNull(currentSprite, SPRITE_NULL_MESSAGE);

    }

    /**
     * Sets the current sprite for the actor.
     *
     * @param sprite The new sprite to set.
     */
    public void setCurrentSprite(Sprite sprite) {
        this.currentSprite = Objects.requireNonNull(sprite, SPRITE_NULL_MESSAGE);
    }

    /**
     * Converts the Actor and data to its String format.
     * 
     * @return The formatted String.
     */
    public abstract String serialize();

    @Override
    public int compareTo(Actor otherActor) {
        return Integer.compare(this.getMovePriority(), otherActor.getMovePriority());
    }
}
