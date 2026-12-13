package uk.ac.swan.cs230.chip.sprite;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Random;

import javafx.scene.canvas.GraphicsContext;

import uk.ac.swan.cs230.chip.Position;

/**
 * A sprite that displays a different sprite depending on the position it is drawn at.
 * This can be used to prodide additional variation when the same sprite is re-used for different objects.
 *
 * @author Tomas O'Shea
 */
public class VariatedSprite implements Sprite {
    /**
     * The message for the exception thrown when sprites is null.
     */
    private static final String SPRITES_NULL_MESSAGE = "sprites cannot be null or contain null.";
    /**
     * The message for the exception when the provided sprite is null.
     */
    private static final String SPRITE_NULL_MESSAGE = "sprite cannot be null.";
    /**
     * The variations of this sprite.
     */
    private final List<Sprite> variations = new ArrayList<Sprite>(); 

    /**
     * Constructs an empty VariatedSprite.
     */
    public VariatedSprite() {
    }

    /**
     * Constructs a new VariatedSprite from an array of sprites.
     *
     * @param sprites The sprites to randomly select from.
     * 
     * @throws NullPointerException if sprites is null or any sprite in sprites is null.
     */
    public VariatedSprite(Sprite[] sprites) {
        Objects.requireNonNull(sprites, SPRITES_NULL_MESSAGE);
        if (Arrays.stream(sprites).anyMatch(Objects::isNull)) {
            throw new NullPointerException(SPRITES_NULL_MESSAGE);
        }

        for (Sprite sprite : sprites) {
            this.variations.add(sprite);
        }
    }

    /**
     * Constructs a new VariatedSprite from a collection of sprites.
     *
     * @param sprites The sprites to randomly select from.
     * 
     * @throws NullPointerException if sprites is null or any sprite in sprites is null.
     */
    public VariatedSprite(Collection<? extends Sprite> sprites) {
        Objects.requireNonNull(sprites, SPRITES_NULL_MESSAGE);
        if (sprites.contains(null)) {
            throw new NullPointerException(SPRITES_NULL_MESSAGE);
        }

        this.variations.addAll(sprites);
    }

    /**
     * Adds a variation to this sprite.
     *
     * @param sprite The sprite to add as a variation.
     *
     * @throws NullPointerException if sprite is null.
     */
    public void addVariation(Sprite sprite) {
        variations.add(Objects.requireNonNull(sprite, SPRITE_NULL_MESSAGE));
    }
    
    /**
     * Removes a variation from this sprite.
     *
     * @param sprite The sprite to remove.
     *
     * @return {@code true} if the sprite was a variation of this sprite, {@code false} otherwise.
     * 
     * @throws NullPointerException if sprite is null.
     */
    public boolean removeVariation(Sprite sprite) {
        return variations.remove(Objects.requireNonNull(sprite, SPRITE_NULL_MESSAGE));
    }

    @Override
    public void draw(GraphicsContext context, Position position, int time) {
        final Random random = new Random(position.hashCode());
    
        final int index = random.nextInt(variations.size());
        variations.get(index).draw(context, position, time);
    }
}

