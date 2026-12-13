package uk.ac.swan.cs230.chip.tile;

import java.util.Objects;
import java.util.Optional;

import javafx.scene.image.Image;
import uk.ac.swan.cs230.chip.Direction;
import uk.ac.swan.cs230.chip.actor.Actor;
import uk.ac.swan.cs230.chip.actor.Block;
import uk.ac.swan.cs230.chip.actor.Character;
import uk.ac.swan.cs230.chip.actor.Skating;
import uk.ac.swan.cs230.chip.sprite.Sprite;
import uk.ac.swan.cs230.chip.sprite.StaticSprite;

/**
 * A tile that an actor will slide across.
 */
public class Ice extends Tile {
    /**
     * The ID used when serializing this tile.
     */
    public static final String SERIALIZATION_ID = "I";
    /**
     * The format for the tile's data's serialization.
     */
    private static final String SERIALIZATION_DATA_FORMAT = "{%s}";
    /**
     * The message for the exception when corner is null.
     */
    private static final String CORNER_NULL_MESSAGE = "corner cannot be null.";
    /**
     * The basic sprite for ice.
     */
    private static final Sprite SPRITE = new StaticSprite(new Image(Tile.SPRITE_PATH + "ice.png"));
    /**
     * The sprite for ice with a north west corner.
     */
    private static final Sprite SPRITE_NORTH_WEST = new StaticSprite(
            new Image(Tile.SPRITE_PATH + "ice_north_west.png"));
    /**
     * The sprite for ice with a osuth west corner.
     */
    private static final Sprite SPRITE_SOUTH_WEST = new StaticSprite(
            new Image(Tile.SPRITE_PATH + "ice_south_west.png"));
    /**
     * The sprite for ice with a north east corner.
     */
    private static final Sprite SPRITE_NORTH_EAST = new StaticSprite(
            new Image(Tile.SPRITE_PATH + "ice_north_east.png"));
    /**
     * The sprite for ice with a south east corner.
     */
    private static final Sprite SPRITE_SOUTH_EAST = new StaticSprite(
            new Image(Tile.SPRITE_PATH + "ice_south_east.png"));
    /**
     * The corner in which this ice tile has a curve.
     */
    private final Optional<Corner> corner;

    /**
     * Constructs a new ice tile without a curve.
     */
    public Ice() {
        super(SPRITE);
        this.corner = Optional.empty();
    }

    /**
     * Constructs a new ice tile with a curve.
     *
     * @param corner The corner in which this tile has a curve.
     *
     * @throws NullPointerException if corner is null.
     */
    public Ice(Corner corner) {
        super(getIceSprite(corner));
        this.corner = Optional.of(Objects.requireNonNull(corner, CORNER_NULL_MESSAGE));
    }

    @Override
    public boolean isEnterable(Actor actor, Direction entranceDirection) {
        final boolean required = actor instanceof Character || actor instanceof Block || actor instanceof Skating<?>;

        if (!required) {
            return false;
        }

        if (this.corner.isPresent()) {
            final Corner corner = this.corner.get();
            if (entranceDirection.equals(corner.getVerticalDirection().reverse())) {
                return true;
            } else if (entranceDirection.equals(corner.getHorizontalDirection().reverse())) {
                return true;
            }
        } else {
            return true;
        }

        return false;
    }

    @Override
    public boolean isExitable(Actor actor, Direction exitDirection) {
        if (this.corner.isPresent()) {
            final Corner corner = this.corner.get();
            if (exitDirection.equals(corner.getVerticalDirection())) {
                return true;
            } else if (exitDirection.equals(corner.getHorizontalDirection())) {
                return true;
            }
        } else {
            return true;
        }

        return false;
    }

    @Override
    public void enter(Actor enterer, Direction entranceDirection) {
        final Direction skatingDirection = getSkatingDirection(entranceDirection);

        if (enterer instanceof Skating<?> skating) {
            skating.setMoveDirection(skatingDirection);
        } else {
            final Skating<Actor> skating = new Skating<Actor>(enterer.getActorLayer(), enterer, skatingDirection);

            enterer.getActorLayer().add(skating, this.getPosition());
        }
    }

    @Override
    public void exit(Actor exiter, Direction exitDirection) {
        // if (exiter instanceof Skating<?> skating) {
        // final Position nextPosition = skating.getPosition().offset(exitDirection);

        // final Optional<Tile> nextTile = this.getTileLayer().getTileAt(nextPosition);

        // // if (nextTile.isPresent() && !(nextTile.get() instanceof Ice)) {
        // // final Actor skatingActor = skating.getSkatingActor();
        // // }
        // }
    }

    /**
     * Gets the direction that an actor should skate in upon entering this tile.
     *
     * @param entranceDirection The direction the actor is entering from.
     *
     * @return The direction in which the actor should skate.
     */
    public Direction getSkatingDirection(Direction entranceDirection) {
        if (this.corner.isPresent()) {
            final Corner corner = this.corner.get();

            if (corner.getHorizontalDirection().reverse().equals(entranceDirection)) {
                if (corner.getVerticalDirection().reverse().equals(entranceDirection.left())) {
                    return entranceDirection.right();
                } else {
                    return entranceDirection.left();
                }
            } else if (corner.getVerticalDirection().reverse().equals(entranceDirection)) {
                if (corner.getHorizontalDirection().reverse().equals(entranceDirection.left())) {
                    return entranceDirection.right();
                } else {
                    return entranceDirection.left();
                }
            } else {
                return entranceDirection;
            }
        } else {
            return entranceDirection;
        }
    }

    /**
     * Gets the sprite for an ice tile with the specified corner.
     *
     * @param corner The corner that the ice tile has.
     *
     * @return The sprite corresponding to the given corner.
     */
    private static Sprite getIceSprite(Corner corner) {
        return switch (corner) {
            case NORTH_WEST -> SPRITE_NORTH_WEST;
            case NORTH_EAST -> SPRITE_NORTH_EAST;
            case SOUTH_WEST -> SPRITE_SOUTH_WEST;
            case SOUTH_EAST -> SPRITE_SOUTH_EAST;
        };
    }

    @Override
    public String serialize() {
        return String.format(
                SERIALIZATION_ID + SERIALIZATION_DATA_FORMAT,
                this.corner.isEmpty() ? Direction.NO_DIRECTION_STRING : this.corner.get().toString()
                );
    }
}
