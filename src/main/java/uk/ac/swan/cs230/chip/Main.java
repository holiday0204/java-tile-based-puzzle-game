package uk.ac.swan.cs230.chip;

import java.io.IOException;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.stage.Stage;
import javafx.util.Duration;
import uk.ac.swan.cs230.chip.menu.MenuScene;

/**
 * The Main class of the program.
 * 
 * @author Eris
 */
public class Main extends Application {
    /** Window Width for the App. */
    public static final int WINDOW_WIDTH = 800;
    /** Window Height for the App. */
    public static final int WINDOW_HEIGHT = 500;

    /** The amount of Ticks which occur in 1 Second. */
    private static final double TICKS_PER_SECOND = 12;
    /** The amount of Milliseconds in a Second. */
    private static final double MILLISECONDS_IN_A_SECOND = 1000;
    /** The duration of a tick in Milliseconds. */
    public static final double TICK_DURATION = MILLISECONDS_IN_A_SECOND / TICKS_PER_SECOND;

    /** Calls tickUpdate every Tick. */
    private Timeline tickTimeline;

    /** Scene Manager for the Program. */
    private SceneManager sceneManager;

    /**
     * Constructs a new instance of the chip game.
     */
    public Main() {
    }

    /**
     * Setup the new application.
     * 
     * @param primaryStage The stage that is to be used for the application.
     */
    public void start(Stage primaryStage) throws IOException {
        sceneManager = new SceneManager(primaryStage);
        sceneManager.loadScene(new MenuScene());

        tickTimeline = new Timeline(
                new KeyFrame(Duration.millis(TICK_DURATION), event -> this.sceneManager.updateScene()));
        tickTimeline.setCycleCount(Animation.INDEFINITE);
        tickTimeline.play();
    }

    /**
     * The entry point.
     * 
     * @param args The arguments for the Program.
     */
    public static void main(String[] args) {
        launch(args);
    }
}
