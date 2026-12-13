package uk.ac.swan.cs230.chip.vfx;

import javafx.scene.image.Image;
import uk.ac.swan.cs230.chip.Position;
import uk.ac.swan.cs230.chip.item.KeyColour;
import uk.ac.swan.cs230.chip.sprite.AnimatedSprite;
import uk.ac.swan.cs230.chip.sprite.Sprite;
import uk.ac.swan.cs230.chip.sprite.StaticSprite;

/**
 * A visual effect of a door opening.
 */
public class DoorOpenVisualEffect extends SpriteVisualEffect {
    /**
     * The number of ticks between each frame of the effect.
     */
    private static final int TICKS_PER_FRAME = 1;

    /**
     * The sprite for the animation of a red door opening.
     */
    private static final AnimatedSprite SPRITE_RED = new AnimatedSprite(TICKS_PER_FRAME, new Sprite[] {
        new StaticSprite(new Image(SpriteVisualEffect.SPRITE_PATH + "door_open_red1.png")),
        new StaticSprite(new Image(SpriteVisualEffect.SPRITE_PATH + "door_open_red2.png")),
        new StaticSprite(new Image(SpriteVisualEffect.SPRITE_PATH + "door_open_red3.png")),
        new StaticSprite(new Image(SpriteVisualEffect.SPRITE_PATH + "door_open_red4.png")),
        new StaticSprite(new Image(SpriteVisualEffect.SPRITE_PATH + "door_open_red5.png")),
        new StaticSprite(new Image(SpriteVisualEffect.SPRITE_PATH + "door_open_red6.png")),
        new StaticSprite(new Image(SpriteVisualEffect.SPRITE_PATH + "door_open_red7.png")),
        new StaticSprite(new Image(SpriteVisualEffect.SPRITE_PATH + "door_open_red8.png")),
    }); 
    
    /**
     * The sprite for the animation of a green door opening.
     */
    private static final AnimatedSprite SPRITE_GREEN = new AnimatedSprite(TICKS_PER_FRAME, new Sprite[] {
        new StaticSprite(new Image(SpriteVisualEffect.SPRITE_PATH + "door_open_green1.png")),
        new StaticSprite(new Image(SpriteVisualEffect.SPRITE_PATH + "door_open_green2.png")),
        new StaticSprite(new Image(SpriteVisualEffect.SPRITE_PATH + "door_open_green3.png")),
        new StaticSprite(new Image(SpriteVisualEffect.SPRITE_PATH + "door_open_green4.png")),
        new StaticSprite(new Image(SpriteVisualEffect.SPRITE_PATH + "door_open_green5.png")),
        new StaticSprite(new Image(SpriteVisualEffect.SPRITE_PATH + "door_open_green6.png")),
        new StaticSprite(new Image(SpriteVisualEffect.SPRITE_PATH + "door_open_green7.png")),
        new StaticSprite(new Image(SpriteVisualEffect.SPRITE_PATH + "door_open_green8.png")),
    }); 
    
    /**
     * The sprite for the animation of a yellow door opening.
     */
    private static final AnimatedSprite SPRITE_YELLOW = new AnimatedSprite(TICKS_PER_FRAME, new Sprite[] {
        new StaticSprite(new Image(SpriteVisualEffect.SPRITE_PATH + "door_open_yellow1.png")),
        new StaticSprite(new Image(SpriteVisualEffect.SPRITE_PATH + "door_open_yellow2.png")),
        new StaticSprite(new Image(SpriteVisualEffect.SPRITE_PATH + "door_open_yellow3.png")),
        new StaticSprite(new Image(SpriteVisualEffect.SPRITE_PATH + "door_open_yellow4.png")),
        new StaticSprite(new Image(SpriteVisualEffect.SPRITE_PATH + "door_open_yellow5.png")),
        new StaticSprite(new Image(SpriteVisualEffect.SPRITE_PATH + "door_open_yellow6.png")),
        new StaticSprite(new Image(SpriteVisualEffect.SPRITE_PATH + "door_open_yellow7.png")),
        new StaticSprite(new Image(SpriteVisualEffect.SPRITE_PATH + "door_open_yellow8.png")),
    }); 
    
    /**
     * The sprite for the animation of a blue door opening.
     */
    private static final AnimatedSprite SPRITE_BLUE = new AnimatedSprite(TICKS_PER_FRAME, new Sprite[] {
        new StaticSprite(new Image(SpriteVisualEffect.SPRITE_PATH + "door_open_blue1.png")),
        new StaticSprite(new Image(SpriteVisualEffect.SPRITE_PATH + "door_open_blue2.png")),
        new StaticSprite(new Image(SpriteVisualEffect.SPRITE_PATH + "door_open_blue3.png")),
        new StaticSprite(new Image(SpriteVisualEffect.SPRITE_PATH + "door_open_blue4.png")),
        new StaticSprite(new Image(SpriteVisualEffect.SPRITE_PATH + "door_open_blue5.png")),
        new StaticSprite(new Image(SpriteVisualEffect.SPRITE_PATH + "door_open_blue6.png")),
        new StaticSprite(new Image(SpriteVisualEffect.SPRITE_PATH + "door_open_blue7.png")),
        new StaticSprite(new Image(SpriteVisualEffect.SPRITE_PATH + "door_open_blue8.png")),
    }); 

    /**
     * Creates a new DoorOpenEffect at the given position and at the given time with the specified colour.
     *
     * @param position The position to display the effect at.
     * @param startTick The tick the effect should start on.
     * @param colour The colour of the door that the effect is for.
     */
    public DoorOpenVisualEffect(Position position, int startTick, KeyColour colour) {
        super(position, getSpriteForColour(colour), startTick);
    }

    /**
     * Gets the sprite to use for the specified colour.
     *
     * @param colour The colour of the door to create a sprite for.
     *
     * @return An animated sprite corresponding to the specified colour.
     */
    private static AnimatedSprite getSpriteForColour(KeyColour colour) {
        return switch (colour) {
            case BLUE -> SPRITE_BLUE;
            case GREEN -> SPRITE_GREEN;
            case RED -> SPRITE_RED;
            case YELLOW -> SPRITE_YELLOW;
        };
    }
}

