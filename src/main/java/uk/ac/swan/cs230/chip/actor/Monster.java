package uk.ac.swan.cs230.chip.actor;

import java.util.Optional;

import javafx.scene.image.Image;
import uk.ac.swan.cs230.chip.Direction;
import uk.ac.swan.cs230.chip.sprite.AnimatedSprite;
import uk.ac.swan.cs230.chip.sprite.DirectionalSprite;
import uk.ac.swan.cs230.chip.sprite.Sprite;
import uk.ac.swan.cs230.chip.sprite.StaticSprite;

/**
 * Represents a monster in a game, inheriting from the Actor class.
 * This class adds specific methods and behavior for game monsters.
 */
public class Monster extends Actor {
    /**
     * The serialization ID of a frog.
     */
    public static final String FROG_SERIALIZATION_ID = "?";
    /**
     * The serialization ID of a ball.
     */
    public static final String BALL_SERIALIZATION_ID = "*";
    /**
     * The serialization ID of a bug.
     */
    public static final String BUG_SERIALIZATION_ID = "~";
    /**
     * The serialization data format for a frog.
     */
    private static final String FROG_SERIALIZATION_DATA_FORMAT = "{-}";
    /**
     * The serialization data format for a ball.
     */
    private static final String BALL_SERIALIZATION_DATA_FORMAT = "{%s}";
    /**
     * The serialization data format for a bug.
     */
    private static final String BUG_SERIALIZATION_DATA_FORMAT = "{%s,%s}";

    /** Tick rate that frog updates at. */
    private static final int FROG_TICKRATE = 8;
    /** The move priority of frog. */
    private static final int FROG_MOVE_PRIORITY = 5;
    /** Tick rate that pink ball updates at. */
    private static final int PINK_BALL_TICKRATE = 4;
    /** The move priority of pink ball. */
    private static final int PINK_BALL_MOVE_PRIORITY = 3;
    /** Tick rate that bug updates at. */
    private static final int BUG_TICKRATE = 4;
    /** The move priority of bug. */
    private static final int BUG_MOVE_PRIORITY = 4;

    /** Animation speed for frog. */
    private static final int FROG_ANIMATION_SPEED = 2;
    /** Sprite used for the Frog. */
    private static final DirectionalSprite FROG_SPRITE = new DirectionalSprite(
            new AnimatedSprite(FROG_ANIMATION_SPEED, new StaticSprite[] {
                    new StaticSprite(new Image(Actor.SPRITE_PATH + "frog_north1.png")),
                    new StaticSprite(new Image(Actor.SPRITE_PATH + "frog_north2.png")),
            }),
            new AnimatedSprite(FROG_ANIMATION_SPEED, new StaticSprite[] {
                    new StaticSprite(new Image(Actor.SPRITE_PATH + "frog_east1.png")),
                    new StaticSprite(new Image(Actor.SPRITE_PATH + "frog_east2.png")),
            }),
            new AnimatedSprite(FROG_ANIMATION_SPEED, new StaticSprite[] {
                    new StaticSprite(new Image(Actor.SPRITE_PATH + "frog_south1.png")),
                    new StaticSprite(new Image(Actor.SPRITE_PATH + "frog_south2.png")),
            }),
            new AnimatedSprite(FROG_ANIMATION_SPEED, new StaticSprite[] {
                    new StaticSprite(new Image(Actor.SPRITE_PATH + "frog_west1.png")),
                    new StaticSprite(new Image(Actor.SPRITE_PATH + "frog_west2.png")),
            }));

    /** Sprite used for the Pink Ball. */
    private static final StaticSprite PINK_BALL_SPRITE = new StaticSprite(
            new Image(Actor.SPRITE_PATH + "pink_ball.png"));

    /** Sprite used for the Bug. */
    private static final DirectionalSprite BUG_SPRITE = new DirectionalSprite(
            new StaticSprite(new Image(Actor.SPRITE_PATH + "bug_north.png")),
            new StaticSprite(new Image(Actor.SPRITE_PATH + "bug_east.png")),
            new StaticSprite(new Image(Actor.SPRITE_PATH + "bug_south.png")),
            new StaticSprite(new Image(Actor.SPRITE_PATH + "bug_west.png")));


    /** The movement controller for the Monster. */
    private final MovementController movementController;

    /** The move priority of the Monster. */
    private final int movePriority;

    /** The tick rate of the Monster. */
    private final int tickRate;
    /**
     * Constructs a monster with the specified sprite and movement controller.
     *
     * @param actorLayer   The sprite representing the appearance of the monster.
     * @param sprite       The sprite representing the appearance of the monster.
     * @param controller   The movement controller for the monster.
     * @param movePriority The move priority of the monster.
     * @param tickRate     The tick rate of the monster.
     */
    public Monster(ActorLayer actorLayer, Sprite sprite, MovementController controller, int movePriority,
            int tickRate) {
        super(actorLayer);
        this.setCurrentSprite(sprite);
        this.movementController = controller;
        this.movePriority = movePriority;
        this.tickRate = tickRate;
    }

    /**
     * Factory method for Pink Ball.
     * 
     * @param actorLayer The actor layer.
     * @param direction  The direction the ball starts moving.
     * @return A pink ball.
     */
    public static Monster buildPinkBall(ActorLayer actorLayer, Direction direction) {
        return new Monster(
                actorLayer,
                PINK_BALL_SPRITE,
                new BallMovementController(direction),
                PINK_BALL_MOVE_PRIORITY,
                PINK_BALL_TICKRATE);
    }

    /**
     * Factory method for Frog.
     * 
     * @param actorLayer The actor layer.
     * @param velocity   The velocity of the frog.
     * @return A frog.
     */
    public static Monster buildFrog(ActorLayer actorLayer, Optional<Direction> velocity) {
        final DirectionalSprite sprite = FROG_SPRITE;
        if (velocity.isPresent()) {
            sprite.setDirection(velocity.get());
        }
        return new Monster(
                actorLayer,
                sprite,
                new ShortestPathMovementController(x -> x.getActorLayer().getPlayerCharacter()),
                FROG_MOVE_PRIORITY,
                FROG_TICKRATE);
    }

    /**
     * Factory method for Pink Ball.
     *
     * @param actorLayer The actor layer.
     * @param direction  The actor layer.
     * @param edge       The actor layer.
     * @return A pink ball.
     */
    public static Monster buildBug(ActorLayer actorLayer, Direction direction, boolean edge) {
        return new Monster(actorLayer, BUG_SPRITE, new EdgeFollowingMovementController(direction, edge),
                BUG_MOVE_PRIORITY, BUG_TICKRATE);
    }

    @Override
    public void kill() {
        // throw new RuntimeException("kill");
    }

    @Override
    public int getMovePriority() {
        return this.movePriority;
    }

    @Override
    public int getTickRate() {
        return this.tickRate;
    }

    @Override
    public Optional<Direction> getMoveDirection() {
        final Optional<Direction> direction = this.movementController.getNextDirection(this);
        if (direction.isPresent() && this.getCurrentSprite() instanceof DirectionalSprite s) {
            s.setDirection(direction.get());
        }
        return direction;
    }

    @Override
    public String serialize() {
        if (this.movementController instanceof ShortestPathMovementController controller) {
            return FROG_SERIALIZATION_ID + FROG_SERIALIZATION_DATA_FORMAT;
        } else if (this.movementController instanceof BallMovementController controller) {
            return String.format(
                    BALL_SERIALIZATION_ID + BALL_SERIALIZATION_DATA_FORMAT,
                    controller.getCurrentDirection().toString());
        } else if (this.movementController instanceof EdgeFollowingMovementController controller) {
            return String.format(
                    BUG_SERIALIZATION_ID + BUG_SERIALIZATION_DATA_FORMAT,
                    controller.getMoveDirection().toString(),
                    controller.getIsLeftFollowing()
                        ? EdgeFollowingMovementController.LEFT_STRING
                        : EdgeFollowingMovementController.RIGHT_STRING
                        );
        }
        throw new UnsupportedOperationException(getClass().getName());
    }
}
