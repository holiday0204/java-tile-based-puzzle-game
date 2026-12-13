package uk.ac.swan.cs230.chip.tile;

import java.util.Objects;
import java.util.Optional;

import uk.ac.swan.cs230.chip.Direction;
import uk.ac.swan.cs230.chip.actor.Actor;
import uk.ac.swan.cs230.chip.sprite.Sprite;

/**
 * A generic class for a tile that replaces itself.
 *
 * @author Tomas O'Shea
 */
public abstract class ReplaceableTile extends Tile {
    /**
     * The message for the exception when the replacement tile is null.
     */
    private static final String REPLACEMENT_NULL_MESSAGE = "Replacement cannot be null.";

    /**
     * The tile that this tile should replace itself with.
     */
    private final Tile replacement;

    /**
     * Constructs a new ReplaceableTile.
     *
     * @param sprite The sprite to display for the tile.
     *
     * @param replacement The replacement to replace this tile with.
     */
    public ReplaceableTile(Sprite sprite, Tile replacement) {
        super(sprite);

        this.replacement = Objects.requireNonNull(replacement, REPLACEMENT_NULL_MESSAGE);
    }

    /**
     * Replace this tile with its replacement.
     */
    protected void replaceSelf() {
        final Optional<Actor> actorOnTile = this.getTileLayer().getLevel().getActorLayer().getActor(getPosition());

        if (actorOnTile.isPresent()) {
            // Make sure exit is called on this tile.
            // We use north here as there is no sensible value that can be obtained for this.
            this.exit(actorOnTile.get(), Direction.NORTH);
        }

        this.getTileLayer().setTileAt(getPosition(), this.replacement);

        if (actorOnTile.isPresent()) {
            replacement.enter(actorOnTile.get(), Direction.NORTH);
        }
    }
}

