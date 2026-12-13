package uk.ac.swan.cs230.chip.menu;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import uk.ac.swan.cs230.chip.AppScene;
import uk.ac.swan.cs230.chip.LevelDeserializer;

/**
 * A scene that displays upon completing or failing a level.
 */
public class CompleteLevelScene extends AppScene {

    /** Text for when the player wins the level. */
    private static final String WIN_STRING_FORMAT = "You beat %s with %d ticks remaining!";
    /** Text for when the player loses the level. */
    private static final String LOSE_STRING_FORMAT = "Better luck next time.";
    /** Text for the Retry Level Button. */
    private static final String RETRY_LEVEL_FORMAT = "Retry Level";
    /** Text for the Exit Level Button. */
    private static final String EXIT_LEVEL_FORMAT = "Exit";

    /** Width of Items in the Menu relative to window. */
    private static final int MENU_ITEM_WIDTH = 6;
    /** Height of Items in the Menu relative to itself. */
    private static final int MENU_ITEM_HEIGHT = 3;

    /** Font used for the title. */
    private static final Font TITLE_FONT = Font.font("verdana", FontWeight.BOLD, FontPosture.REGULAR, 20);
    /** Vertical separation between items. */
    private static final int VERTICAL_SPACING = 50;
    /** The player who played the level. */
    private Player player;
    /** The descriptor of the level. */
    private LevelDescription levelDescriptor;
    /** If the player completed the level successfully. */
    private boolean successfulCompletion;
    /** Ticks remaining in the level. */
    private int remainingTicks;

    /**
     * Constructor for complete level scene.
     * 
     * @param player               The player who played the Level.
     * @param levelDescriptor      The level descriptor.
     * @param successfulCompletion The level completion status.
     * @param remainingTicks       The ticks remaining.
     */
    public CompleteLevelScene(Player player, LevelDescription levelDescriptor, boolean successfulCompletion,
            int remainingTicks) {
        super(new StackPane());
        this.player = player;
        this.levelDescriptor = levelDescriptor;
        this.successfulCompletion = successfulCompletion;
        this.remainingTicks = remainingTicks;

        if (this.successfulCompletion) {
            final ScoreData scoreData = new ScoreData(this.levelDescriptor.getHighScoreFileName());
            scoreData.add(new Score(this.player.getName(), this.remainingTicks));

            final PlayerData playerData = new PlayerData();
            final Player foundPlayer = playerData.findPlayer(this.player.getName()).get();
            if (foundPlayer.getMaxLevel() < this.levelDescriptor.getLevelNumber()) {
                foundPlayer.setMaxLevel(this.levelDescriptor.getLevelNumber());
                this.player = foundPlayer;
            }
            playerData.sync();
        }

        final StackPane root = (StackPane) this.getRoot();

        final VBox layout = new VBox(VERTICAL_SPACING);
        layout.setAlignment(Pos.CENTER);

        final Text title;
        if (this.successfulCompletion) {
            title = new Text(String.format(
                    WIN_STRING_FORMAT,
                    this.levelDescriptor.getTitle(),
                    this.remainingTicks));
        } else {
            title = new Text(LOSE_STRING_FORMAT);
        }
        title.setFont(TITLE_FONT);
        layout.getChildren().add(title);

        if (!this.successfulCompletion) {
            final Button retry = new Button(RETRY_LEVEL_FORMAT);
            retry.setOnAction(
                    x -> LevelDeserializer.tryLoadLevel(this.getSceneManager().get(), levelDescriptor, player));
            layout.getChildren().add(retry);

            retry.prefWidthProperty().bind(root.widthProperty().divide(MENU_ITEM_WIDTH));
            retry.prefHeightProperty().bind(retry.widthProperty().divide(MENU_ITEM_HEIGHT));
        }

        final Button exit = new Button(EXIT_LEVEL_FORMAT);
        exit.setOnAction(x -> {
            this.getSceneManager().get().loadScene(new LevelSelectScene(player));
        });
        layout.getChildren().add(exit);

        exit.prefWidthProperty().bind(root.widthProperty().divide(MENU_ITEM_WIDTH));
        exit.prefHeightProperty().bind(exit.widthProperty().divide(MENU_ITEM_HEIGHT));

        root.getChildren().add(layout);
    }

    @Override
    public void start() {
    }

    @Override
    public void update() {
    }

    @Override
    public void exit() {
    }
}
