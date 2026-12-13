package uk.ac.swan.cs230.chip.sprite;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import javafx.scene.canvas.GraphicsContext;

import uk.ac.swan.cs230.chip.Position;

/**
 * A sprite that displays a different sprite depending on the current game timer.
 * These frames are displayed in sequence with the animation looping back to the start
 * once the frames have been exhauseted. This can be controlled by changing the Number
 * of ticks between each from of animation.
 *
 * @author Tomas O'Shea
 */
public class AnimatedSprite implements Sprite {
    /**
     * The message for the exception thrown when the number of ticks per frame is invalid.
     */
    private static final String TICKS_PER_FRAME_INVALID_MESSAGE = "ticksPerFrame must be a positive integer >0.";
    /**
     * The message for the exception thrown when sprites is null.
     */
    private static final String SPRITES_NULL_MESSAGE = "sprites cannot be null or contain null.";
    /**
     * The message for the exception thrown when a provided frame is null.
     */
    private static final String FRAME_NULL_MESSAGE = "frame cannot be null.";

    /**
     * The number of ticks between each frame of the animation.
     */
    private int ticksPerFrame;

    /**
     * The sprites to use for the frames of the animation.
     */
    private final List<Sprite> frames = new ArrayList<>();

    /**
     * Constructs a new AnimatedSprite with no frames and a frame rate of 1 tick per frame.
     */
    public AnimatedSprite() {
        this(1);
    }

    /**
     * Constructs a new AnimatedSprite with no frames.
     *
     * @param ticksPerFrame The time, measured as a number of ticks, between each frame of the animation.
     *
     * @throws IllegalArgumentException if ticksPerFrame is less than or equal to 0.
     */
    public AnimatedSprite(int ticksPerFrame) {
        if (ticksPerFrame <= 0) {
            throw new IllegalArgumentException(TICKS_PER_FRAME_INVALID_MESSAGE);
        }

        this.ticksPerFrame = ticksPerFrame;
    }

    /**
     * Constructs a new AnimatedSprite that cycles through an array of sprites.
     *
     * @param ticksPerFrame The time, measured as a number of ticks, between each frame of the animation.
     * @param sprites The sprites to display.
     *
     * @throws IllegalArgumentException if ticksPerFrame is less than or equal to 0.
     * @throws NullPointerException if sprites is null or any sprite in sprites is null.
     */
    public AnimatedSprite(int ticksPerFrame, Sprite[] sprites) {
        this(ticksPerFrame);
   
        Objects.requireNonNull(sprites, SPRITES_NULL_MESSAGE);
        if (Arrays.stream(sprites).anyMatch(Objects::isNull)) {
            throw new NullPointerException(SPRITES_NULL_MESSAGE);
        }

        for (Sprite sprite : sprites) {
            this.frames.add(sprite);
        }
    }
    
    /**
     * Constructs a new AnimatedSprite that cycles through a list of sprites.
     *
     * @param ticksPerFrame The time, measured as a number of ticks, between each frame of the animation.
     * @param sprites The sprites to display.
     *
     * @throws IllegalArgumentException if ticksPerFrame is less than or equal to 0.
     * @throws NullPointerException if sprites is null or any sprite in sprites is null.
     */
    public AnimatedSprite(int ticksPerFrame, List<? extends Sprite> sprites) {
        this(ticksPerFrame);
        
        Objects.requireNonNull(sprites, SPRITES_NULL_MESSAGE);
        if (sprites.contains(null)) {
            throw new NullPointerException(SPRITES_NULL_MESSAGE);
        }

        this.frames.addAll(sprites);
    }

    /**
     * Gets the number of ticks that occur between each frame of this sprite's animation.
     *
     * @return The number of ticks that can occur between each frame.
     */
    public int getTicksPerFrame() {
        return ticksPerFrame;
    }
    
    /**
     * Sets the number of ticks that occur between each frame of this sprite's animation.
     *
     * @param ticksPerFrame The number of ticks that can should occur between each frame.
     *
     * @throws IllegalArgumentException if ticksPerFrame is less than or equal to 0.
     */
    public void setTicksPerFrame(int ticksPerFrame) {
        if (ticksPerFrame <= 0) {
            throw new IllegalArgumentException(TICKS_PER_FRAME_INVALID_MESSAGE);
        }

        this.ticksPerFrame = ticksPerFrame;
    }

    /**
     * Adds a frame to this sprite's animation.
     * The added frame will be displayed after all other frames in the animation.
     *
     * @param frame The frame to add.
     *
     * @throws NullPointerException if frame is null.
     */
    public void addFrame(Sprite frame) {
        this.frames.add(Objects.requireNonNull(frame, FRAME_NULL_MESSAGE));
    }
    
    /**
     * Inserts a frame at the specified index into this sprite's animation.
     * After this method is called, the sprite will be rendered at the provided index.
     * The sprite that was previously at the specified index will be displayed after the provided frame.
     *
     * @param index The index that the frame should be inserted at.
     * @param frame The frame to insert.
     * 
     * @throws IndexOutOfBoundsException if index is less than 0 or more than or equal to the number of frames..
     * @throws NullPointerException if frame is null.
     */
    public void insertFrame(int index, Sprite frame) {
        this.frames.add(index, Objects.requireNonNull(frame, FRAME_NULL_MESSAGE));
    }

    /**
     * Removes the frame at the provided index from this sprite's animation.
     *
     * @param index The index of the sprite to remove.
     *
     * @return The sprite that was removed.
     * 
     * @throws IndexOutOfBoundsException if index is less than 0 or more than or equal to the number of frames..
     */
    public Sprite removeFrame(int index) {
        return this.frames.remove(index);
    }

    /**
     * Gets the number of frames displayed by this sprite.
     *
     * @return A positive integer if this sprite has frames or 0 otherwise.
     */
    public int frameCount() {
        return frames.size();
    }

    /**
     * Gets the duration of one cycle of this animation.
     *
     * @return A duration in ticks.
     */
    public int getDuration() {
        return getTicksPerFrame() * frameCount();
    }

    @Override
    public void draw(GraphicsContext context, Position position, int time) {
        final int frameNumber = (time / ticksPerFrame);
        final int frameIndex = frameNumber % frameCount();

        frames.get(frameIndex).draw(context, position, time);
    }
}

