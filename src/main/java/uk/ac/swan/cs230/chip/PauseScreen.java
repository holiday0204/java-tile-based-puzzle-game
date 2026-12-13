package uk.ac.swan.cs230.chip;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import uk.ac.swan.cs230.chip.menu.LevelSelectScene;

/**
 * Pause screen for the Level.
 * 
 * @author Eris
 */
public class PauseScreen extends VBox {
    /** Width of Items in the Pause Menu relative to window. */
    private static final int PAUSE_MENU_ITEM_WIDTH = 6;
    /** Height of Items in the Pause Menu relative to itself. */
    private static final int PAUSE_MENU_ITEM_HEIGHT = 3;
    /** Spacing between Pause Menu Items. */
    private static final int PAUSE_MENU_ITEM_SPACING = 50;
    /** Text displayed on the Play button. */
    private static final String RESUME_BUTTON_TEXT = "Resume";
    /** Text displayed on the Retry button. */
    private static final String RETRY_BUTTON_TEXT = "Restart";
    /** Text displayed on the Play button. */
    private static final String SAVE_BUTTON_TEXT = "Save";
    /** Text displayed on the Play button. */
    private static final String QUIT_BUTTON_TEXT = "Quit";

    /**
     * Constructor for a Pause screen Pane.
     * 
     * @param level The level the pause screen is for.
     */
    public PauseScreen(Level level) {
        final StackPane root = (StackPane) level.getRoot();

        final Button resumeButton = new Button(RESUME_BUTTON_TEXT);
        final Button retryButton = new Button(RETRY_BUTTON_TEXT);
        final Button saveButton = new Button(SAVE_BUTTON_TEXT);
        final Button quitButton = new Button(QUIT_BUTTON_TEXT);
        resumeButton.setOnAction(e -> {
            level.closePauseMenu();
        });
        retryButton.setOnAction(e -> {
            level.reloadLevel();
        });
        saveButton.setOnAction(e -> {
            new LevelSerializer(level);
        });
        quitButton.setOnAction(e -> {
            level.getSceneManager().get().loadScene(new LevelSelectScene(level.getPlayer()));
        });

        resumeButton.prefWidthProperty().bind(root.widthProperty().divide(PAUSE_MENU_ITEM_WIDTH));
        resumeButton.prefHeightProperty().bind(resumeButton.widthProperty().divide(PAUSE_MENU_ITEM_HEIGHT));

        retryButton.prefWidthProperty().bind(root.widthProperty().divide(PAUSE_MENU_ITEM_WIDTH));
        retryButton.prefHeightProperty().bind(retryButton.widthProperty().divide(PAUSE_MENU_ITEM_HEIGHT));

        saveButton.prefWidthProperty().bind(root.widthProperty().divide(PAUSE_MENU_ITEM_WIDTH));
        saveButton.prefHeightProperty().bind(saveButton.widthProperty().divide(PAUSE_MENU_ITEM_HEIGHT));

        quitButton.prefWidthProperty().bind(root.widthProperty().divide(PAUSE_MENU_ITEM_WIDTH));
        quitButton.prefHeightProperty().bind(quitButton.widthProperty().divide(PAUSE_MENU_ITEM_HEIGHT));

        this.setAlignment(Pos.CENTER);
        this.getChildren().addAll(resumeButton, retryButton, saveButton, quitButton);

        this.setSpacing(PAUSE_MENU_ITEM_SPACING);
    }
}
