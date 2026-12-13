package uk.ac.swan.cs230.chip.vfx;

import javafx.scene.image.Image;
import uk.ac.swan.cs230.chip.Position;
import uk.ac.swan.cs230.chip.sprite.AnimatedSprite;
import uk.ac.swan.cs230.chip.sprite.Sprite;
import uk.ac.swan.cs230.chip.sprite.StaticSprite;

/**
 * A visual effect that displays a splash.
 *
 * @author Tomas O'Shea
 */
public class Splash extends SpriteVisualEffect {
    /**
     * The number of ticks between frames of the splash animation.
     */
    private static final int TICKS_PER_FRAME = 1;
    /**
     * The sprite for the splash animation.
     */
    private static final AnimatedSprite SPRITE = new AnimatedSprite(TICKS_PER_FRAME, new Sprite[] {
        new StaticSprite(new Image(SpriteVisualEffect.SPRITE_PATH + "splash1.png")),
        new StaticSprite(new Image(SpriteVisualEffect.SPRITE_PATH + "splash2.png")),
        new StaticSprite(new Image(SpriteVisualEffect.SPRITE_PATH + "splash3.png")),
        new StaticSprite(new Image(SpriteVisualEffect.SPRITE_PATH + "splash4.png")),
        new StaticSprite(new Image(SpriteVisualEffect.SPRITE_PATH + "splash5.png")),
    });

    /**
     * Constructs a new SpriteVisualEffect with a position, an animated sprite, a start time.
     *
     * @param position The position at which the effect should be displayed.
     * @param startTick The tick the effect should start on.
     */
    public Splash(Position position, int startTick) {
        super(position, SPRITE, startTick);
    }
}

