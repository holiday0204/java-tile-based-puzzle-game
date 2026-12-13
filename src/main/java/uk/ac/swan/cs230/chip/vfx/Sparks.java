package uk.ac.swan.cs230.chip.vfx;

import javafx.scene.image.Image;
import uk.ac.swan.cs230.chip.Position;
import uk.ac.swan.cs230.chip.sprite.AnimatedSprite;
import uk.ac.swan.cs230.chip.sprite.Sprite;
import uk.ac.swan.cs230.chip.sprite.StaticSprite;

/**
 * A visual effect that displays a small amount of sparks around a button.
 */
public class Sparks extends SpriteVisualEffect {
    /**
     * The number of ticks between frames of the splash animation.
     */
    private static final int TICKS_PER_FRAME = 1;
    /**
     * The sprite for the splarks animation.
     */
    private static final AnimatedSprite SPRITE = new AnimatedSprite(TICKS_PER_FRAME, new Sprite[] {
        new StaticSprite(new Image(SpriteVisualEffect.SPRITE_PATH + "spark1.png")),
        new StaticSprite(new Image(SpriteVisualEffect.SPRITE_PATH + "spark2.png")),
        new StaticSprite(new Image(SpriteVisualEffect.SPRITE_PATH + "spark3.png")),
    });

    /**
     * Constructs a new Sparks effect at the given position and starting at the provided time.
     *
     * @param position The position at which the effect should be displayed.
     * @param startTick The tick the effect should start on.
     */
    public Sparks(Position position, int startTick) {
        super(position, SPRITE, startTick);
    }
}

