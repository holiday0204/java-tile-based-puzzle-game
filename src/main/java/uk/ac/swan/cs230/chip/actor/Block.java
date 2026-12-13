package uk.ac.swan.cs230.chip.actor;

import uk.ac.swan.cs230.chip.Direction;
import uk.ac.swan.cs230.chip.Position;
import uk.ac.swan.cs230.chip.sprite.Sprite;
import uk.ac.swan.cs230.chip.sprite.StaticSprite;

import java.util.Optional;

import javafx.scene.image.Image;
import uk.ac.swan.cs230.chip.tile.Tile;

/**
 * Class of a Block in the Game.
 */
public class Block extends Actor {
    /**
     * The serialization ID of a block.
     */
    public static final String SERIALIZATION_ID = "#";
    /**
     * The format for the serialized data of a block.
     */
    public static final String SERIALIZATION_DATA_FORMAT = "{%s}";
    /** Move Priority for Block. */
    private static final int MOVE_PRIORITY = 6;

    /** Tick Rate for Block. */
    private static final int TICK_RATE = 1;

    /**
     * An optional field that represents the direction of movement for the block.
     */
    private Optional<Direction> moveDirection;

    /** Sprite for the Block. */
    private static final Sprite SPRITE = new StaticSprite(new Image(Actor.SPRITE_PATH + "block.png"));

    /**
     * Creates a new Block with the specified actor layer and velocity.
     *
     * @param actorLayer - the actor layer of the character
     * @param velocity   - the velocity of the character (optional)
     */
    public Block(ActorLayer actorLayer, Optional<Direction> velocity) {
        super(actorLayer);
        this.setCurrentSprite(SPRITE);

        this.moveDirection = velocity;
    }

    @Override
    public void kill() {

    }

    @Override
    public int getMovePriority() {
        return MOVE_PRIORITY;
    }

    @Override
    public int getTickRate() {
        return TICK_RATE;
    }

    @Override
    public boolean shouldUpdate() {
        return this.moveDirection.isPresent();
    }

    @Override
    public Optional<Direction> getMoveDirection() {
        final Optional<Direction> direction = this.moveDirection;
        this.moveDirection = Optional.empty();
        return direction;
    }

    /**
     * Returns true if the object can be pushed in the given direction.
     *
     * @param direction the direction in which the object is to be pushed
     * @return true if the object can be pushed in the given direction
     */
    public boolean isPushable(Direction direction) {
        final Position currentPosition = getPosition();
        final Position nextPosition = currentPosition.offset(direction);

        final Optional<Tile> currentTile = getActorLayer().getLevel().getTileLayer().getTileAt(currentPosition);
        final Optional<Tile> nextTile = getActorLayer().getLevel().getTileLayer().getTileAt(nextPosition);

        final Optional<Actor> nextTileActor = this.getActorLayer().getActor(nextPosition);

        return currentTile.isPresent() && nextTile.isPresent()
                && currentTile.get().isExitable(this, direction)
                && nextTile.get().isEnterable(this, direction)
                && (nextTileActor.isEmpty()
                        || (nextTileActor.get() instanceof Character
                                || nextTileActor.get() instanceof Monster));

    }

    /**
     * Pushes the actor in the given direction.
     *
     * @param direction the direction in which the actor is to be pushed
     */
    public void push(Direction direction) {
        if (isPushable(direction)) {
            this.moveDirection = Optional.of(direction);
        }

    }

    @Override
    public String serialize() {
        final String velocity;
        if (this.moveDirection.isPresent()) {
            velocity = this.moveDirection.get().toString();
        } else {
            velocity = Direction.NO_DIRECTION_STRING;
        }
        return String.format(SERIALIZATION_ID + SERIALIZATION_DATA_FORMAT, velocity);
    }
}
