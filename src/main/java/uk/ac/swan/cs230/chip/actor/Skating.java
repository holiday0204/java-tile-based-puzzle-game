package uk.ac.swan.cs230.chip.actor;

import java.util.Objects;
import java.util.Optional;

import uk.ac.swan.cs230.chip.Direction;
import uk.ac.swan.cs230.chip.Position;
import uk.ac.swan.cs230.chip.sprite.Sprite;
import uk.ac.swan.cs230.chip.tile.Ice;
import uk.ac.swan.cs230.chip.tile.Tile;
import uk.ac.swan.cs230.chip.tile.TileLayer;

/**
 * Encapsulates an Actor which is currently skating.
 * 
 * @param <T> The type of actor that is skating.
 */
public class Skating<T extends Actor> extends Actor {

    /**
     * The message for the exception when direction is null.
     */
    private static final String DIRECTION_NULL_MESSAGE = "direction cannot be null.";
    /**
     * The movement prioritu of a skating block.
     */
    private static final int BLOCK_MOVE_PRIORITY = -1;
    /** The direction the actor is currently skating. */
    private Direction currentDirection;
    /** The encapsulated actor. */
    private T skatingActor;

    /**
     * Constructor for a Skating Actor.
     *
     * @param actorLayer   The Actor Layer.
     * @param skatingActor The Actor.
     * @param direction    The skating direction.
     */
    public Skating(ActorLayer actorLayer, T skatingActor, Direction direction) {
        super(actorLayer);
        this.skatingActor = skatingActor;
        this.currentDirection = direction;
    }

    @Override
    public Sprite getCurrentSprite() {
        return this.skatingActor.getCurrentSprite();
    }

    @Override
    public void setCurrentSprite(Sprite sprite) {
        this.skatingActor.setCurrentSprite(sprite);
    }

    @Override
    public Position getPosition() {
        return this.skatingActor.getPosition();
    }

    @Override
    public void setPosition(Position position) {
        this.skatingActor.setPosition(position);
    }

    @Override
    public void kill() {
        this.skatingActor.kill();
    }

    @Override
    public int getMovePriority() {
        if (this.skatingActor instanceof Block) {
            return BLOCK_MOVE_PRIORITY;
        } else {
            return 1;
        }
    }

    @Override
    public int getTickRate() {
        return 1;
    }

    @Override
    public Optional<Direction> getMoveDirection() {
        this.skatingActor.getMoveDirection();

        final TileLayer layer = this.getActorLayer().getLevel().getTileLayer();
        final Tile currentTile = layer.getTileAt(getPosition()).get();

        if (currentTile instanceof Ice iceTile) {
            final Direction iceDirection = ((Ice) currentTile).getSkatingDirection(currentDirection);

            final Position nextPosition = getPosition().offset(iceDirection);
            final Optional<Tile> nextTile = layer.getTileAt(nextPosition);
            final Optional<Actor> nextTileActor = this.getActorLayer().getActor(nextPosition);

            if (currentTile.isExitable(skatingActor, iceDirection) && nextTile.isPresent()
                    && nextTile.get().isEnterable(skatingActor, iceDirection)
                    && (nextTileActor.isEmpty()
                            || (nextTileActor.isPresent()
                                    && ((nextTileActor.get() instanceof Character
                                            && (this.skatingActor instanceof Block))
                                            || (nextTileActor.get() instanceof Block block)
                                            || (nextTileActor.get() instanceof Skating<?> skating)
                                            || nextTileActor.get() instanceof Monster)))) {
                this.currentDirection = iceDirection;
                return Optional.of(iceDirection);
            } else {
                this.currentDirection = this.currentDirection.reverse();
                return Optional.of(this.currentDirection);
            }
        } else {
            return Optional.empty();
        }
    }

    /**
     * Sets the movement direction for this skating actor.
     *
     * @param direction The direction the skating actor should move in.
     */
    public void setMoveDirection(Direction direction) {
        this.currentDirection = Objects.requireNonNull(direction, DIRECTION_NULL_MESSAGE);
    }

    /**
     * Getter for the skating actor.
     *
     * @return The result the skating actor.
     */
    public T getSkatingActor() {
        return this.skatingActor;
    }

    @Override
    public String serialize() {
        if (this.skatingActor instanceof Character) {
            return String.format(Character.SERIALIZATION_ID
                    + Character.SERIALIZATION_DATA_FORMAT, this.currentDirection);
        } else if (this.skatingActor instanceof Block) {
            return String.format(Block.SERIALIZATION_ID
                    + Block.SERIALIZATION_DATA_FORMAT, this.currentDirection);
        } else {
            throw new UnsupportedOperationException(this.skatingActor.getClass().getName());
        }
    }
}
