package uk.ac.swan.cs230.chip.vfx;

import javafx.scene.image.Image;
import uk.ac.swan.cs230.chip.Position;
import uk.ac.swan.cs230.chip.sprite.AnimatedSprite;
import uk.ac.swan.cs230.chip.sprite.Sprite;
import uk.ac.swan.cs230.chip.sprite.StaticSprite;

/**
 * A visual effect that displays smoke when a trap is switching states.
 */
public class TrapSmoke extends SpriteVisualEffect {
    /**
     * The number of ticks between frames of the smoke animation.
     */
    private static final int TICKS_PER_FRAME = 1;
    /**
     * The sprite for the smoke animation.
     */
    private static final AnimatedSprite SPRITE = new AnimatedSprite(TICKS_PER_FRAME, new Sprite[] {
        new StaticSprite(new Image(SpriteVisualEffect.SPRITE_PATH + "trap_smoke1.png")),
        new StaticSprite(new Image(SpriteVisualEffect.SPRITE_PATH + "trap_smoke2.png")),
        new StaticSprite(new Image(SpriteVisualEffect.SPRITE_PATH + "trap_smoke3.png")),
        new StaticSprite(new Image(SpriteVisualEffect.SPRITE_PATH + "trap_smoke4.png")),
    });

    /**
     * Constructs a new trap smoke effect at the specified position and start time.
     *
     * @param position The position at which the effect should be displayed.
     * @param startTick The tick the effect should start on.
     */

    public TrapSmoke(Position position, int startTick) {
        super(position, SPRITE, startTick);
    }
}

