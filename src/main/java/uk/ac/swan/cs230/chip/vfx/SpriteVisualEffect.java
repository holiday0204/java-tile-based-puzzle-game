package uk.ac.swan.cs230.chip.vfx;

import java.util.Objects;

import javafx.scene.canvas.GraphicsContext;

import uk.ac.swan.cs230.chip.GameTimer;
import uk.ac.swan.cs230.chip.Position;
import uk.ac.swan.cs230.chip.Region;
import uk.ac.swan.cs230.chip.sprite.AnimatedSprite;
import uk.ac.swan.cs230.chip.sprite.Sprite;

/**
 * A visual effect that displays a sprite for the duration of the effect.
 */
public class SpriteVisualEffect extends TransientVisualEffect {
    /**
     * The path to the sprites for visual effects.
     */
    public static final String SPRITE_PATH = "/sprite/vfx/";
    /**
     * The message for the exception thrown when the provided sprite is null.
     */
    private static final String SPRITE_NULL_MESSAGE = "sprite cannot be null";
    /**
     * The message for the exception thrown when the provided position is null.
     */
    private static final String POSITION_NULL_MESSAGE = "position cannot be null";

    /**
     * The position at which the effect should be displayed.
     */
    private final Position position;
    /**
     * The sprite to display for the visual effect.
     */
    private final Sprite sprite;

    /**
     * Constructs a new SpriteVisualEffect with a position, a sprite, a start time, and a duration.
     *
     * @param position The position at which the effect should be displayed.
     * @param sprite The sprite to draw.
     * @param startTick The tick the effect should start on.
     * @param duration The duration of the effect.
     */
    public SpriteVisualEffect(Position position, Sprite sprite, int startTick, int duration) {
        super(startTick, duration);

        this.position = Objects.requireNonNull(position, POSITION_NULL_MESSAGE);
        this.sprite = Objects.requireNonNull(sprite, SPRITE_NULL_MESSAGE);
    }
    
    /**
     * Constructs a new SpriteVisualEffect with a position, an animated sprite, a start time.
     *
     * @param position The position at which the effect should be displayed.
     * @param sprite The animated sprite to draw.
     * @param startTick The tick the effect should start on.
     */
    public SpriteVisualEffect(Position position, AnimatedSprite sprite, int startTick) {
        super(startTick, sprite.getDuration());

        this.position = Objects.requireNonNull(position, POSITION_NULL_MESSAGE);
        this.sprite = Objects.requireNonNull(sprite, SPRITE_NULL_MESSAGE);
    }

    @Override
    public void draw(GraphicsContext context, Region region, GameTimer timer) {
        this.sprite.draw(context, this.position, timer.getCurrentTick() - getStartTick());
    }
}

