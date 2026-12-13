package uk.ac.swan.cs230.chip.actor;

import javafx.scene.canvas.GraphicsContext;
import uk.ac.swan.cs230.chip.Direction;
import uk.ac.swan.cs230.chip.Level;
import uk.ac.swan.cs230.chip.Position;
import uk.ac.swan.cs230.chip.Region;
import uk.ac.swan.cs230.chip.sprite.Sprite;
import uk.ac.swan.cs230.chip.tile.Ice;
import uk.ac.swan.cs230.chip.tile.TileLayer;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Objects;
import java.util.Optional;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.Map.Entry;

/**
 * Represents a layer that contains actors in a game level.
 * This class manages the actors within a specific game layer.
 */
public class ActorLayer {
    /** Level is null exception. */
    private static final String LEVEL_NULL_EXCEPTION = "Level cannot be null";
    /** Position is null exception. */
    private static final String POSITION_NULL_EXCEPTION = "Position cannot be null";
    /** Actor is null exception. */
    private static final String ACTOR_NULL_EXCEPTION = "Actor cannot be null";
    /** Character accessed before set exception. */
    private static final String NO_CHARACTER_EXCEPTION = "Character is not present";

    /** The game level associated with this actor layer. */
    private final Level level;

    /** The player character within the layer. */
    private Character playerCharacter;

    /** The map of actors within the layer, where the key is the position. */
    private final HashMap<Position, Actor> actors;

    /**
     * Constructs an empty actor layer.
     * 
     * @param level The level.
     * @throws NullPointerException if the level is null.
     */
    public ActorLayer(Level level) {
        this.level = Objects.requireNonNull(level, LEVEL_NULL_EXCEPTION);
        this.actors = new HashMap<>();
    }

    /**
     * Gets the level associated with this actor layer.
     *
     * @return The level associated with the actor layer.
     */
    public Level getLevel() {
        return level;
    }

    /**
     * Gets the player character actor, if one exists in the layer.
     *
     * @return An optional representing the player character actor.
     * @throws IllegalStateException if the character does not exist yet.
     */
    public Character getPlayerCharacter() {
        if (playerCharacter == null) {
            throw new IllegalStateException(NO_CHARACTER_EXCEPTION);
        }
        return playerCharacter;
    }

    /**
     * Gets the set of all positions containing actors.
     * 
     * @return The set.
     */
    public Set<Position> getAllActorPositions() {
        return this.actors.keySet();
    }

    /**
     * Gets the collection of all actors.
     * 
     * @return The set.
     */
    public Collection<Actor> getAllActors() {
        return this.actors.values();
    }

    /**
     * Updates the actor layer, processing any necessary updates for all actors.
     */
    public void update() {
        // Get all Actors which need updating
        final ArrayList<Position> removals = new ArrayList<>();
        for (final Entry<Position, Actor> entry : this.actors.entrySet()) {
            if (entry.getValue().shouldUpdate()) {
                removals.add(entry.getKey());
            }
        }

        if (removals.size() == 0) {
            return;
        }

        // Put all the updating actors in a queue
        final PriorityQueue<Actor> queue = new PriorityQueue<>();
        queue.add(this.actors.remove(removals.removeFirst()));

        // Iterate over the actor queue until it is empty
        while (!queue.isEmpty()) {
            final Actor actor = queue.remove();
            final Optional<Direction> direction = actor.getMoveDirection();
            final Position currentPosition = actor.getPosition();

            // Calculate the new position
            Position newPosition = currentPosition;
            if (direction.isPresent()) {
                newPosition = currentPosition.offset(direction.get());
            }

            // Get the tile layer
            final TileLayer tileLayer = this.getLevel().getTileLayer();

            // Get the Actor it is moving into
            final Actor other = this.actors.get(newPosition);
            boolean freeToMove = false;
            if (other != null) {
                if (actor instanceof Block && direction.isPresent()) { // Actor is a Block

                    // Block is moving into the character and kills it
                    if (other instanceof Character || other instanceof Monster) {
                        other.kill();
                        this.actors.remove(other.getPosition());
                        freeToMove = true;
                    }

                } else if (actor instanceof Character) { // Actor is a Character

                    // Other is a block and is pushable
                    if (other instanceof Block block && block.isPushable(direction.get())) {
                        block.push(direction.get());
                        this.actors.remove(block.getPosition());
                        queue.add(block);
                        freeToMove = true;

                        // Character has moved into a monster and dies
                    } else if (other instanceof Monster) {
                        actor.kill();
                        freeToMove = true;
                    }

                } else if (actor instanceof Monster) { // Actor is a Monster

                    // Monster has moved into the character and kills the character
                    if (other instanceof Character) {
                        other.kill();
                        freeToMove = true;
                    }

                } else if (actor instanceof Skating<?> skating) {

                    // Skater is a Player
                    if (skating.getSkatingActor() instanceof Character) {

                        Actor playerEnemy = other;
                        if (other instanceof Skating<?> otherskater) {
                            playerEnemy = otherskater.getSkatingActor();
                        }

                        // Other is a block and is gonna kill the character
                        if (playerEnemy instanceof Block block || playerEnemy instanceof Monster) {
                            actor.kill();
                            freeToMove = false;
                        }

                        // Skater is a block
                    } else if (skating.getSkatingActor() instanceof Block block) {

                        Actor blockEnemy = other;
                        if (other instanceof Skating<?> otherskater) {
                            blockEnemy = otherskater.getSkatingActor();
                        }

                        // Block is moving into the character and kills it
                        if (blockEnemy instanceof Character) {
                            blockEnemy.kill();
                            freeToMove = false;
                        }

                        if (blockEnemy instanceof Monster) {
                            blockEnemy.kill();
                            freeToMove = true;
                        }

                    }

                }
            } else {
                freeToMove = true;
            }

            // Actor can move
            if (freeToMove && currentPosition != newPosition) {
                tileLayer.getTileAt(currentPosition).get().exit(actor, direction.get());
                actor.setPosition(newPosition);
                if (actor instanceof Skating<?> skating && !(tileLayer.getTileAt(newPosition).get() instanceof Ice)) {
                    this.add(skating.getSkatingActor(), newPosition);
                } else {
                    this.add(actor, newPosition);
                }

                tileLayer.getTileAt(newPosition).get().enter(actor, direction.get());

                // Actor has not moved, insert it back in the same position
            } else {
                // this.actors.put(currentPosition, actor);
                this.add(actor, newPosition);
            }

            if (queue.isEmpty() && !removals.isEmpty()) {
                queue.add(this.actors.remove(removals.removeFirst()));
            }
        }
    }

    /**
     * Gets the actor at the specified position within the layer.
     *
     * @param position The position to query for an actor.
     * @return The actor which might be at the specified position.
     */
    public Optional<Actor> getActor(Position position) {
        return Optional.ofNullable(this.actors.get(position));
    }

    /**
     * Adds an actor to the layer at the specified position.
     *
     * @param actor    The actor to add.
     * @param position The position at which to add the actor.
     * @throws IllegalStateException if more than one players are present.
     * @throws NullPointerException  if actor or position is null.
     */
    public void add(Actor actor, Position position) {
        Objects.requireNonNull(actor, ACTOR_NULL_EXCEPTION);
        Objects.requireNonNull(position, POSITION_NULL_EXCEPTION);

        actor.setPosition(position);
        actors.put(position, actor);

        if (actor instanceof Character) {
            // if (this.playerCharacter == null) {
            this.playerCharacter = (Character) actor;
            // } else if (this.playerCharacter != actor) {
            // throw new IllegalStateException(MULTIPLE_PLAYER_EXCEPTION);
            // }
        } else if (actor instanceof Skating<?> skating && skating.getSkatingActor() instanceof Character character) {
            // if (this.playerCharacter == null) {
            this.playerCharacter = (Character) character;
            // } else if (this.playerCharacter != actor) {
            // throw new IllegalStateException(MULTIPLE_PLAYER_EXCEPTION);
            // }
        }
    }

    /**
     * Removes an actor from the layer at the specified position.
     *
     * @param position The position from which to remove the actor.
     */
    public void remove(Position position) {
        this.actors.remove(position);
    }

    /**
     * Draws all actors in this ActorLayer.
     *
     * @param context       The graphics context to which the actors should be
     *                      drawn.
     * @param cullingRegion The region in which actors should be drawn.
     */
    public void draw(GraphicsContext context, Region cullingRegion) {
        for (int y = cullingRegion.getMinY(); y < cullingRegion.getMaxY(); y++) {
            for (int x = cullingRegion.getMinX(); x < cullingRegion.getMaxX(); x++) {
                final Position position = new Position(x, y);

                final Optional<Actor> actor = this.getActor(position);

                if (actor.isPresent()) {
                    final Sprite sprite = actor.get().getCurrentSprite();

                    sprite.draw(context, position, getLevel().getTimer().getCurrentTick());
                }
            }
        }
    }
}
