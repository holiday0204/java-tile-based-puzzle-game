package uk.ac.swan.cs230.chip.actor;

import java.util.ArrayList;
import java.util.Optional;

import javafx.event.EventHandler;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import uk.ac.swan.cs230.chip.Direction;
import uk.ac.swan.cs230.chip.Level;
import uk.ac.swan.cs230.chip.Position;
import uk.ac.swan.cs230.chip.item.Item;
import uk.ac.swan.cs230.chip.sprite.DirectionalSprite;
import uk.ac.swan.cs230.chip.sprite.Sprite;
import uk.ac.swan.cs230.chip.sprite.StaticSprite;
import uk.ac.swan.cs230.chip.tile.Tile;

/**
 * class of a character in the Game.
 */
public class Character extends Actor {
    /**
     * The serialization ID of a character.
     */
    public static final String SERIALIZATION_ID = "@";
    /**
     * The format for the serialized data of a character.
     */
    public static final String SERIALIZATION_DATA_FORMAT = "{%s}";
    /** Move Priority for Character. */
    private static final int MOVE_PRIORITY = 0;

    /** Tick Rate for Character. */
    private static final int TICK_RATE = 2;

    /**
     * Sprite for the Chracter.
     */
    private static final Sprite SPRITE = new DirectionalSprite(
            new StaticSprite(new Image(Actor.SPRITE_PATH + "character_north.png")),
            new StaticSprite(new Image(Actor.SPRITE_PATH + "character_east.png")),
            new StaticSprite(new Image(Actor.SPRITE_PATH + "character_south.png")),
            new StaticSprite(new Image(Actor.SPRITE_PATH + "character_west.png")));
    /**
     * An optional field that represents the direction of movement for the
     * character.
     */
    private Optional<Direction> moveDirection;

    /** The players inventory. */
    private ArrayList<Item> inventory = new ArrayList<>();

    /**
     * Creates a new character with the specified actor layer and velocity.
     *
     * @param actorLayer - the actor layer of the character
     * @param velocity   - the velocity of the character (optional)
     */

    public Character(ActorLayer actorLayer, Optional<Direction> velocity) {
        super(actorLayer);
        this.moveDirection = velocity;
        this.setCurrentSprite(SPRITE);

        final Character character = this;
        final Level level = this.getActorLayer().getLevel();
        level.addEventFilter(KeyEvent.KEY_PRESSED, new EventHandler<KeyEvent>() {
            @Override
            public void handle(KeyEvent e) {
                switch (e.getCode()) {
                    case KeyCode.UP:
                    case KeyCode.W:
                        character.setMoveDirection(Direction.NORTH);
                        break;
                    case KeyCode.LEFT:
                    case KeyCode.A:
                        character.setMoveDirection(Direction.WEST);
                        break;
                    case KeyCode.DOWN:
                    case KeyCode.S:
                        character.setMoveDirection(Direction.SOUTH);
                        break;
                    case KeyCode.RIGHT:
                    case KeyCode.D:
                        character.setMoveDirection(Direction.EAST);
                        break;
                    default:
                        break;
                }
            }
        });
    }

    @Override
    public void kill() {
        this.getActorLayer().getLevel().loadCompleteLevel(false);
    }

    /**
     * Method that gives priority to move the character
     * if other actors try to move to the same position with the character.
     */
    @Override
    public int getMovePriority() {
        return MOVE_PRIORITY;
    }

    @Override
    public int getTickRate() {
        return TICK_RATE;
    }

    /**
     * Method get the direction of the next move.
     */
    @Override
    public Optional<Direction> getMoveDirection() {
        final Optional<Direction> direction = this.moveDirection;
        this.moveDirection = Optional.empty();
        if (direction.isPresent() && canMove(direction.get())) {
            if (this.getCurrentSprite() instanceof DirectionalSprite directionalSprite) {
                directionalSprite.setDirection(direction.get());
            }
            return direction;
        }
        return Optional.empty();
    }

    /**
     * Method move the character to the given direction.
     * 
     * @param direction - the direction to set
     */
    public void setMoveDirection(Direction direction) {
        this.moveDirection = Optional.of(direction);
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

    /**
     * Getter for the inventory.
     * 
     * @return The inventory.
     */
    public ArrayList<Item> getInventory() {
        return this.inventory;
    }

    /**
     * Inserts an item into the inventory.
     * 
     * @param item The item to insert.
     */
    public void addToInventory(Item item) {
        for (int i = 0; i < this.inventory.size(); i++) {
            final Item inInventory = this.inventory.get(i);

            if (inInventory.isSameAs(item)) {
                inInventory.setCount(inInventory.getCount() + item.getCount());
                item.setCount(0);
            }
        }
        if (item.getCount() > 0) {
            this.inventory.add(item);
        }
    }

    /**
     * Checks if there is sufficient of an item in the inventory.
     * 
     * @param item The item to check for.
     * @return True if the inventory has the item.
     */
    public boolean hasInInventory(Item item) {
        for (int i = 0; i < this.inventory.size(); i++) {
            final Item inInventory = this.inventory.get(i);

            if (inInventory.isSameAs(item) && inInventory.getCount() >= item.getCount()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Checks if there is sufficient of an item in the inventory.
     * 
     * @param item The item to remove.
     */
    public void removeFromInventory(Item item) {
        for (int i = 0; i < this.inventory.size(); i++) {
            final Item inInventory = this.inventory.get(i);

            if (inInventory.isSameAs(item)) {
                inInventory.setCount(inInventory.getCount() - item.getCount());
            }
        }
    }

    /**
     * Method checks if the character can move in the give direction.
     * 
     * @param direction - the direction to set
     * @return true if the character can move in the given direction
     */
    private boolean canMove(Direction direction) {
        final Position currentPosition = getPosition();
        final Position nextPosition = currentPosition.offset(direction);

        final Optional<Tile> currentTile = getActorLayer().getLevel().getTileLayer().getTileAt(currentPosition);
        final Optional<Tile> nextTile = getActorLayer().getLevel().getTileLayer().getTileAt(nextPosition);

        final Optional<Actor> nextTileActor = getActorLayer().getActor(nextPosition);

        return currentTile.isPresent() && nextTile.isPresent()
                && currentTile.get().isExitable(this, direction)
                && nextTile.get().isEnterable(this, direction)
                && (nextTileActor.isEmpty()
                        || ((nextTileActor.get() instanceof Skating<?> skating)
                                || (nextTileActor.get() instanceof Block block && block.isPushable(direction))
                                || (nextTileActor.get() instanceof Monster)));
    }
}
