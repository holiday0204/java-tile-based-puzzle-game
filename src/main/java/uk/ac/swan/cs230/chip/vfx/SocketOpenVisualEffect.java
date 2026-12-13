package uk.ac.swan.cs230.chip.vfx;

import javafx.scene.image.Image;
import uk.ac.swan.cs230.chip.Position;
import uk.ac.swan.cs230.chip.sprite.AnimatedSprite;
import uk.ac.swan.cs230.chip.sprite.Sprite;
import uk.ac.swan.cs230.chip.sprite.StaticSprite;

/**
 * A visual effect of a chip socket opening.
 */
public class SocketOpenVisualEffect extends SpriteVisualEffect {
    /**
     * The number of ticks between each frame of the effect.
     */
    private static final int TICKS_PER_FRAME = 1;

    /**
     * The sprite for the animation of a chip socket opening.
     */
    private static final AnimatedSprite SPRITE = new AnimatedSprite(TICKS_PER_FRAME, new Sprite[] {
        new StaticSprite(new Image(SpriteVisualEffect.SPRITE_PATH + "socket_open1.png")),
        new StaticSprite(new Image(SpriteVisualEffect.SPRITE_PATH + "socket_open2.png")),
        new StaticSprite(new Image(SpriteVisualEffect.SPRITE_PATH + "socket_open3.png")),
        new StaticSprite(new Image(SpriteVisualEffect.SPRITE_PATH + "socket_open4.png")),
        new StaticSprite(new Image(SpriteVisualEffect.SPRITE_PATH + "socket_open5.png")),
        new StaticSprite(new Image(SpriteVisualEffect.SPRITE_PATH + "socket_open6.png")),
        new StaticSprite(new Image(SpriteVisualEffect.SPRITE_PATH + "socket_open7.png")),
        new StaticSprite(new Image(SpriteVisualEffect.SPRITE_PATH + "socket_open8.png")),
    });

    /**
     * Creates a new SocketOpenVisualEffect at the given position and at the given time with the specified colour.
     *
     * @param position The position to display the effect at.
     * @param startTick The tick the effect should start on.
     */
    public SocketOpenVisualEffect(Position position, int startTick) {
        super(position, SPRITE, startTick);
    }
}
