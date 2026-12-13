package uk.ac.swan.cs230.chip.item;

import java.util.HashMap;
import java.util.Objects;
import java.util.Optional;

import javafx.scene.canvas.GraphicsContext;
import uk.ac.swan.cs230.chip.Level;
import uk.ac.swan.cs230.chip.Position;
import uk.ac.swan.cs230.chip.Region;
import uk.ac.swan.cs230.chip.sprite.Sprite;
import uk.ac.swan.cs230.chip.actor.Character;

/**
 * Represents a layer in a game that holds items at different positions.
 */
public class ItemLayer {
    /** Item is null exception. */
    private static final String ITEM_NULL_EXCEPTION = "Item cannot be null";
    /** Position is null exception. */
    private static final String POSITION_NULL_EXCEPTION = "Position cannot be null";
    /** Level is null exception. */
    private static final String LEVEL_NULL_EXCEPTION = "Level cannot be null";
    
    /** The game level associated with this item layer. */
    private Level level;
    /** The map of item within the layer, where the key is the position. */
    private HashMap<Position, Item> items;

    /**
     * Constructs an ItemLayer.
     * 
     * @param level The level.
     * @throws NullPointerException if the level is null.
     */
    public ItemLayer(Level level) {
        this.level = Objects.requireNonNull(level, LEVEL_NULL_EXCEPTION);
        this.items = new HashMap<>();
    }

    /**
     * Update method for Item Layer.
     */
    public void update() {
        final Character character = this.level.getActorLayer().getPlayerCharacter();

        if (this.items.keySet().contains(character.getPosition())) {
            character.addToInventory(this.items.remove(character.getPosition()));
        }
    }

    /**
     * Gets the item at the specified position.
     *
     * @param position The position to check.
     * @return An Optional containing the item at the position if present, otherwise
     *         empty.
     */
    public Optional<Item> get(Position position) {
        return Optional.ofNullable(this.items.get(position));
    }

    /**
     * Sets the item at the specified position.
     *
     * @param position The position to add the item.
     * @param item     The item to set at the position.
     */
    public void add(Position position, Item item) {
        Objects.requireNonNull(item, ITEM_NULL_EXCEPTION);
        Objects.requireNonNull(position, POSITION_NULL_EXCEPTION);

        this.items.put(position, item);
    }

    /**
     * Removes and returns the item at the specified position.
     *
     * @param position The position to remove.
     * @return An Optional containing the removed item if present, otherwise empty.
     */
    public Optional<Item> remove(Position position) {
        return Optional.ofNullable(this.items.remove(position));
    }

    /**
     * Getter for the Level.
     * 
     * @return The level.
     */
    public Level getLevel() {
        return this.level;
    }

    /**
     * Draws all items in this ItemLayer.
     *
     * @param context       The graphics context to which the items should be
     *                      drawn.
     * @param cullingRegion The region in which itemss should be drawn.
     */
    public void draw(GraphicsContext context, Region cullingRegion) {
        for (int y = cullingRegion.getMinY(); y < cullingRegion.getMaxY(); y++) {
            for (int x = cullingRegion.getMinX(); x < cullingRegion.getMaxX(); x++) {
                final Position position = new Position(x, y);

                final Optional<Item> item = this.get(position);

                if (item.isPresent()) {
                    final Sprite sprite = item.get().getCurrentSprite();

                    sprite.draw(context, position, getLevel().getTimer().getCurrentTick());
                }
            }
        }
    }
}
