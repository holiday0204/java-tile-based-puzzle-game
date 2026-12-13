package uk.ac.swan.cs230.chip.tile;

import uk.ac.swan.cs230.chip.Direction;
import uk.ac.swan.cs230.chip.actor.Actor;
import uk.ac.swan.cs230.chip.actor.Character;
import uk.ac.swan.cs230.chip.sprite.Sprite;

/**
 * Abstract class representing a tile that can be unlocked by an actor.
 * Upon unlocking, the tile replaces itself with another tile.
 */
public abstract class UnlockableTile extends ReplaceableTile {
    /**
     * Constructs a new UnlockableTile with a given sprite, sprite path, and a replacement tile.
     *
     * @param sprite The sprite for the unlockable tile.
     * @param replacement The tile to replace this tile with upon unlocking.
     */
    public UnlockableTile(Sprite sprite, Tile replacement) {
        super(sprite, replacement);
    }
    
    /**
     * Handles the cost of unlocking the tile by the actor. If the actor can unlock the tile,
     * the cost (e.g., a key) is consumed.
     *
     * @param character The character who is paying the cost to unlock the tile.
     */
    public abstract void payUnlockCost(Character character);

    /**
     * Determines if the actor has the ability to unlock this tile.
     *
     * @param character The character attempting to unlock the tile.
     * @return true if the tile can be unlocked by the actor; otherwise false.
     */
    public abstract boolean canUnlock(Character character);

    @Override
    public boolean isEnterable(Actor actor, Direction direction) {
        if (actor instanceof Character character) {
            return canUnlock(character);
        } else {
            return false;
        }
    }

    @Override
    public void enter(Actor actor, Direction direction) {
        if (actor instanceof Character character) {
           unlock(character);
        }
    }

    /**
     * Unlocks this unlockable tile.
     *
     * @param character The character that is unlocking the tile.
     */
    protected void unlock(Character character) {
        if (canUnlock(character)) {
            payUnlockCost(character);
            replaceSelf();
        }
    }
}

