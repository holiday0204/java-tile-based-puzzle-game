package uk.ac.swan.cs230.chip;

import java.io.FileNotFoundException;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.Optional;

import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.event.EventHandler;
import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.geometry.VPos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.transform.Affine;
import javafx.scene.transform.NonInvertibleTransformException;
import javafx.scene.transform.Scale;
import javafx.scene.transform.Transform;
import javafx.scene.transform.Translate;
import javafx.util.Duration;
import uk.ac.swan.cs230.chip.actor.ActorLayer;
import uk.ac.swan.cs230.chip.menu.CompleteLevelScene;
import uk.ac.swan.cs230.chip.item.ItemLayer;
import uk.ac.swan.cs230.chip.menu.LevelDescription;
import uk.ac.swan.cs230.chip.menu.Player;
import uk.ac.swan.cs230.chip.tile.TileLayer;
import uk.ac.swan.cs230.chip.vfx.LightingModel;
import uk.ac.swan.cs230.chip.vfx.VisualEffect;

/**
 * Class which stores Level Data.
 * 
 * @author Eris Brabham
 */
public final class Level extends AppScene {
    /**
     * The height of a tile in pixels relative to the size of a sprite.
     */
    public static final int TILE_HEIGHT = 16;
    /**
     * The width of a tile in pixels relative to the size of a sprite.
     */
    public static final int TILE_WIDTH = 16;
    /**
     * The number of tiles that will be shown in a row on the screen at any given
     * time.
     */
    private static final int TILES_PER_ROW = 16;
    /**
     * The number of tiles that will be shown in a column on the screen at any given
     * time.
     */
    private static final int TILES_PER_COLUMN = 9;
    /**
     * The position within a tile that is it's centre.
     */
    private static final double TILE_CENTER_OFFSET = 0.5;
    /**
     * The amount of overdraw on the X axis.
     */
    private static final int OVERDRAW_X = 0;
    /**
     * The amount of overdraw on the Y axis.
     */
    private static final int OVERDRAW_Y = 1;
    /**
     * The portion of the screen from the left side that at which the character
     * should be placed.
     */
    private static final double HORIZONTAL_CHARACTER_POSITIONING = 0.5;
    /**
     * The portion of the screen from the top side that at which the character
     * should be placed.
     */
    private static final double VERTICAL_CHARACTER_POSITIONING = 0.5;

    /** The scaling value for the text showing the timer remaining. */
    private static final int TIMER_FONT_SCALING = 32;
    /** Offset from the top corner of the screen. */
    private static final int TIMER_TEXT_PIXEL_OFFSET = 5;
    /** Text Prompt before the value for time remaining. */
    private static final String TIME_REMAINING_PROMPT = "Remaining: ";

    /** Speed the scene fades in. */
    private static final double FADE_IN_SPEED = 32.;

    /** File Name the Level was loaded from. */
    private final LevelDescription description;
    /** Player of the Level. */
    private final Player player;

    /** Game Timer for the Level. */
    private GameTimer timer;
    /** Tile Layer for storing the Tiles. */
    private final TileLayer tileLayer;
    /** Actor Layer for storing the Actors. */
    private final ActorLayer actorLayer;
    /** Item Layer for storing the Items. */
    private final ItemLayer itemLayer;

    /**
     * The visual effects that are being displayed.
     */
    private final Collection<VisualEffect> visualEffects = new LinkedList<>();
    /** The current lighting model for the scene. */
    private final Optional<LightingModel> lightingModel;

    /**
     * The canvas that is used for drawing.
     */
    private final Canvas canvas;

    /**
     * Constructor for a Level Object.
     * 
     * @param description Description for the level.
     * @param player      Player Playing the level.
     * @throws FileNotFoundException    if the file cannot be loaded.
     * @throws IllegalArgumentException if there is an issue parsing the file.
     */
    public Level(LevelDescription description, Player player) throws FileNotFoundException {
        super(new StackPane());
        this.description = description;
        this.player = player;

        final LevelDeserializer deserializer = new LevelDeserializer(this);
        this.tileLayer = deserializer.getTileLayer();
        this.actorLayer = deserializer.getActorLayer();
        this.itemLayer = deserializer.getItemLayer();
        this.timer = deserializer.getTimer();
        this.lightingModel = deserializer.getLightingModel();

        // JavaFx
        final StackPane root = (StackPane) this.getRoot();

        final BorderPane borderPane = new BorderPane();

        this.canvas = new Canvas(Main.WINDOW_WIDTH, Main.WINDOW_HEIGHT);

        root.widthProperty().addListener(e -> {
            this.canvas.setWidth(root.getWidth());
            draw();
        });
        root.heightProperty().addListener(e -> {
            this.canvas.setHeight(root.getHeight());
            draw();
        });

        borderPane.setCenter(this.canvas);
        root.getChildren().add(borderPane);

        final Level level = this;
        this.addEventFilter(KeyEvent.KEY_PRESSED, new EventHandler<KeyEvent>() {
            @Override
            public void handle(KeyEvent e) {
                if (e.getCode() == KeyCode.ESCAPE) {
                    if (level.timer.isPaused()) {
                        level.closePauseMenu();
                    } else {
                        level.openPauseMenu();
                    }
                }
            }
        });
    }

    /**
     * Builds the pause menu.
     */
    public void openPauseMenu() {
        this.timer.pause();
        final StackPane root = (StackPane) this.getRoot();
        root.getChildren().add(new PauseScreen(this));
    }

    /**
     * Remove the pause menu.
     */
    public void closePauseMenu() {
        this.timer.unpause();
        final StackPane root = (StackPane) this.getRoot();
        if (root.getChildren().size() > 1) {
            root.getChildren().removeLast();
        }
    }

    /**
     * Load the complete level screen.
     * 
     * @param success If the level was completed successfully or not.
     */
    public void loadCompleteLevel(boolean success) {
        this.getSceneManager().get()
                .loadScene(new CompleteLevelScene(this.player, this.description, success,
                        this.timer.getMaxTicks() - this.timer.getCurrentTick()));
    }

    /**
     * Reload the level from the beginning.
     */
    public void reloadLevel() {
        LevelDeserializer.tryLoadLevel(this.getSceneManager().get(), this.description, this.player);
    }

    /**
     * Getter for the current Player of the Level.
     * 
     * @return The player of the Level
     */
    public Player getPlayer() {
        return this.player;
    }

    /**
     * Getter for the GameTimer.
     * 
     * @return The Game Timer
     */
    public GameTimer getTimer() {
        return this.timer;
    }

    /**
     * Getter for the TileLayer.
     * 
     * @return The Tile Layer
     */
    public TileLayer getTileLayer() {
        return this.tileLayer;
    }

    /**
     * Getter for the ActorLayer.
     * 
     * @return The Actor Layer
     */
    public ActorLayer getActorLayer() {
        return this.actorLayer;
    }

    /**
     * Getter for the ItemLayer.
     *
     * @return The Item Layer
     */
    public ItemLayer getItemLayer() {
        return this.itemLayer;
    }

    /**
     * Getter for LevelDescription.
     * 
     * @return The Description.
     */
    public LevelDescription getLevelDescription() {
        return this.description;
    }

    /**
     * Getter for Lighting Model.
     * 
     * @return The description.
     */
    public Optional<LightingModel> getLightingModel() {
        return this.lightingModel;
    }

    /**
     * Serialize the Level Object into String format.
     * 
     * @return String of the Level
     */
    public String serialize() {
        throw new UnsupportedOperationException();
    }

    /**
     * Adds a visual effect that is to be displayed.
     *
     * @param effect The effect to display.
     */
    public void displayEffect(VisualEffect effect) {
        this.visualEffects.add(effect);
    }

    @Override
    public void start() {
        final Timeline fadein = new Timeline(
                new KeyFrame(Duration.millis(Main.TICK_DURATION), event -> {
                    if (this.lightingModel.isPresent()) {
                        this.lightingModel.get().setEffectScale(
                                Math.min(this.timer.getCurrentTick()
                                        / FADE_IN_SPEED, 1.0));
                    }
                }));
        fadein.setCycleCount((int) FADE_IN_SPEED);
        fadein.playFromStart();
    }

    @Override
    public void update() {
        if (!timer.isPaused()) {
            if (timer.isFinished()) {
                this.loadCompleteLevel(false);
            }

            this.actorLayer.update();
            this.itemLayer.update();

            clearFinishedVisualEffects();

            draw();


            this.timer.tick();
        }
    }

    @Override
    public void exit() {

    }

    /**
     * Remove any visual effects that have finished.
     */
    private void clearFinishedVisualEffects() {
        final Iterator<VisualEffect> visualEffectIterator = this.visualEffects.iterator();

        while (visualEffectIterator.hasNext()) {
            final VisualEffect visualEffect = visualEffectIterator.next();

            if (visualEffect.isDone(getTimer())) {
                visualEffectIterator.remove();
            }
        }
    }

    /**
     * Calculates the inverse transform for the camera.
     * This is the transform from world space pixel coordinates to view space
     * corodinates.
     * The resulting transform takes a position in sprite pixels from the origin and
     * maps
     * it to a position measured from the center of the screen in screen pixels.
     *
     * @return An affine transformation that maps world space to view space.
     */
    private Affine getViewSpaceTransform() {
        final Position cameraPosition = getActorLayer().getPlayerCharacter().getPosition();

        final double pixelScaleHorizontal = (double) this.canvas.getWidth() / (TILES_PER_ROW * TILE_WIDTH);
        final double pixelScaleVertical = (double) this.canvas.getHeight() / (TILES_PER_COLUMN * TILE_HEIGHT);
        final double pixelScale = Math.min(pixelScaleHorizontal, pixelScaleVertical);

        final double cameraXPixels = cameraPosition.getX() * TILE_WIDTH;
        final double cameraYPixels = cameraPosition.getY() * TILE_HEIGHT;

        final Translate cameraPositionTransform = Transform.translate(-cameraXPixels, -cameraYPixels);
        final Scale cameraZoomTransform = Scale.scale(pixelScale, pixelScale);

        final Affine viewTransform = new Affine(cameraZoomTransform);
        viewTransform.append(cameraPositionTransform);

        return viewTransform;
    }

    /**
     * Calculate the region of the level in which the game will be rendered.
     * Any tile, actor, or item within the region will be drawn.
     *
     * @param renderTransform The transform applied to the render.
     *
     * @return A region containing everything that will be drawn.
     */
    private Region getCullingRegion(Affine renderTransform) {
        try {
            final Affine inverseTransform = renderTransform.clone();
            inverseTransform.invert();

            final Bounds canvasBounds = new BoundingBox(
                    0, 0,
                    this.canvas.getWidth(),
                    this.canvas.getHeight());

            final Bounds levelBounds = inverseTransform.transform(canvasBounds);

            final int minX = (int) Math.floor(levelBounds.getMinX() / TILE_WIDTH);
            final int maxX = (int) Math.ceil(levelBounds.getMaxX() / TILE_WIDTH);
            final int minY = (int) Math.floor(levelBounds.getMinY() / TILE_HEIGHT);
            final int maxY = (int) Math.ceil(levelBounds.getMaxY() / TILE_HEIGHT);

            return new Region(minX, maxX, minY, maxY)
                    .expand(OVERDRAW_X, OVERDRAW_Y);
        } catch (NonInvertibleTransformException e) {
            // Transform cannot be inverted so it must map the entire level to a point or
            // line.
            // Therefore, it is possible for the whole level to be in view.

            return new Region(
                    new Position(0, 0),
                    getTileLayer().getWidth(),
                    getTileLayer().getHeight()).expand(OVERDRAW_X, OVERDRAW_Y);
        }
    }

    /**
     * Draws this level onto the level canvas.
     */
    private void draw() {
        final GraphicsContext context = this.canvas.getGraphicsContext2D();

        context.setImageSmoothing(false);

        context.setFill(Color.BLACK);
        context.fillRect(0, 0, this.canvas.getWidth(), this.canvas.getHeight());

        final Affine renderTransform = new Affine();
        final double screenCentreX = this.canvas.getWidth() * HORIZONTAL_CHARACTER_POSITIONING
                - TILE_WIDTH * TILE_CENTER_OFFSET;
        final double screenCentreY = this.canvas.getHeight() * VERTICAL_CHARACTER_POSITIONING
                - TILE_HEIGHT * TILE_CENTER_OFFSET;
        renderTransform.appendTranslation(screenCentreX, screenCentreY);
        renderTransform.append(getViewSpaceTransform());

        final Affine previousTransform = context.getTransform();

        context.transform(renderTransform);

        final Region cullingRegion = getCullingRegion(renderTransform);

        getTileLayer().draw(context, cullingRegion);
        getActorLayer().draw(context, cullingRegion);
        getItemLayer().draw(context, cullingRegion);

        for (VisualEffect visualEffect : visualEffects) {
            visualEffect.draw(context, cullingRegion, getTimer());
        }

        if (this.lightingModel.isPresent()) {
            this.lightingModel.get().draw(this, context, cullingRegion);
        }

        context.setTransform(previousTransform);

        context.setFill(Color.WHITE);
        context.setTextBaseline(VPos.TOP);
        context.setFont(new Font(
                Math.min(this.canvas.getWidth(), this.canvas.getHeight()) / TIMER_FONT_SCALING));
        context.fillText(TIME_REMAINING_PROMPT
                + Integer.toString(this.timer.getMaxTicks() - this.timer.getCurrentTick()),
                TIMER_TEXT_PIXEL_OFFSET,
                TIMER_TEXT_PIXEL_OFFSET);
    }
}
