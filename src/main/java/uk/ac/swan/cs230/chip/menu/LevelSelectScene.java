package uk.ac.swan.cs230.chip.menu;

import java.io.File;
import java.util.Optional;

import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import uk.ac.swan.cs230.chip.AppScene;
import uk.ac.swan.cs230.chip.LevelDeserializer;

/**
 * Scene for the Level Select Screen.
 */
public class LevelSelectScene extends AppScene {

    /** The Title font used in the Scene. */
    private static final Font TITLE_FONT = Font.font("verdana", FontWeight.BOLD, FontPosture.REGULAR, 20);
    /** Padding used for styling a pane. */
    private static final Insets PANE_PADDING = new Insets(50);
    /** Gap used for styling a pane. */
    private static final int PANE_GAP = 20;

    /** Name of the column displaying level names. */
    private static final String LEVEL_NAME_COLUMN_NAME = "Level Name";
    /** Name of the column displaying player score. */
    private static final String PLAYER_SCORE_COLUMN_NAME = "Ticks Remaining";
    /** Name of the column displaying player names. */
    private static final String PLAYER_NAME_COLUMN_NAME = "Name";
    /** Level Select screen title text. */
    private static final String SELECT_A_LEVEL_TEXT = "Select a Level";
    /** Text displayed on the play button. */
    private static final String PLAY_BUTTON_TEXT = "Play";
    /** Text displayed on the return button. */
    private static final String RETURN_BUTTON_TEXT = "Return";
    /** Text displayed when no entries in the highscore table. */
    private static final String EMPTY_TABLE_TEXT = "No available players";
    /** Text displayed on the back button. */
    private static final String BACK_BUTTON_TEXT = "Back";
    /** Text displayed on the load save button. */
    private static final String LOAD_SAVE_BUTTON_TEXT = "Load Save";
    /** Text between the level name and author name. */
    private static final String BY_TEXT = " by ";

    /** Column Width Preference. */
    private static final double COLUMN_WIDTH_PREFERENCE = 0.5;
    /** Side Bar width preference. */
    private static final double SIDE_BAR_WIDTH_PREFERENCE = 0.5;
    /** Table Height Preference. */
    private static final double TABLE_HEIGHT_PREFERENCE = 0.75;
    /** The Player playing the Level. */
    private Player player;
    /** The level which is currently selected. */
    private Optional<Integer> currentLevelSelection = Optional.empty();
    /** The LevelDescriptor Data Store. */
    private LevelDescriptionData levelDescriptorData;

    /**
     * Constructor for LevelSelectScene.
     * 
     * @param player The Player who is playing the game.
     */
    public LevelSelectScene(Player player) {
        super(new BorderPane());
        this.player = player;
        this.levelDescriptorData = new LevelDescriptionData(this.player.getMaxLevel());
        this.levelDescriptorData.load();

        // Build GUI
        final BorderPane root = (BorderPane) this.getRoot();

        final TableColumn<LevelDescription, String> levelNameColumn = new TableColumn<>(LEVEL_NAME_COLUMN_NAME);
        levelNameColumn.setCellValueFactory(p -> new SimpleStringProperty(p.getValue().getTitle()));

        final TableView<LevelDescription> levelTable = new TableView<>(this.levelDescriptorData.getObservableList());
        levelTable.getColumns().add(levelNameColumn);

        levelNameColumn.setSortable(false);

        levelTable.setOnMouseClicked(e -> {
            final int index = levelTable.getSelectionModel().getFocusedIndex();
            if (this.currentLevelSelection.isPresent()) {
                if (this.currentLevelSelection.get() != index) {
                    this.showSideBar(index);
                }
            } else {
                this.showSideBar(index);
            }
        });

        levelTable.prefWidthProperty().bind(root.widthProperty().multiply(COLUMN_WIDTH_PREFERENCE));
        levelTable.prefHeightProperty().bind(root.heightProperty().multiply(TABLE_HEIGHT_PREFERENCE));

        final Text title = new Text(SELECT_A_LEVEL_TEXT);
        title.setFont(TITLE_FONT);

        final Button button = new Button(BACK_BUTTON_TEXT);
        button.setOnAction(x -> this.getSceneManager().get().loadScene(new MenuScene(player)));

        final VBox vbox = new VBox(PANE_GAP);

        vbox.getChildren().addAll(title, levelTable, button);

        vbox.setPadding(PANE_PADDING);

        root.setCenter(vbox);
    }

    /**
     * Shows the Level in the sidebar specified by index.
     * 
     * @param i Index of Level.
     */
    public void showSideBar(int i) {
        final BorderPane root = (BorderPane) this.getRoot();

        final LevelDescription descriptor = this.levelDescriptorData.getAt(i).orElseThrow();

        final GridPane pane = new GridPane();
        pane.setAlignment(Pos.CENTER);

        final Text title = new Text(descriptor.getTitle());
        title.setFont(TITLE_FONT);
        final Text by = new Text(BY_TEXT);
        final Text author = new Text(descriptor.getAuthor());

        final HBox titleBar = new HBox(title, by, author);
        titleBar.setAlignment(Pos.BOTTOM_LEFT);

        final Text description = new Text(descriptor.getDescription());

        final TableColumn<Score, String> nameColumn = new TableColumn<>(PLAYER_NAME_COLUMN_NAME);
        nameColumn.setCellValueFactory(s -> new SimpleStringProperty(s.getValue().getPlayer()));
        final TableColumn<Score, String> ticksRemainingColumn = new TableColumn<>(PLAYER_SCORE_COLUMN_NAME);
        ticksRemainingColumn.setCellValueFactory(
                s -> new SimpleStringProperty(Integer.toString(s.getValue().getScore())));

        final ScoreData currentScoreData = new ScoreData(descriptor.getHighScoreFileName());

        final TableView<Score> scoreTable = new TableView<Score>(currentScoreData.getObservableList());
        scoreTable.getColumns().add(nameColumn);
        scoreTable.getColumns().add(ticksRemainingColumn);
        nameColumn.setSortable(false);
        ticksRemainingColumn.setSortable(false);

        nameColumn.prefWidthProperty().bind(scoreTable.widthProperty().multiply(COLUMN_WIDTH_PREFERENCE));
        ticksRemainingColumn.prefWidthProperty().bind(scoreTable.widthProperty().multiply(COLUMN_WIDTH_PREFERENCE));

        scoreTable.refresh();

        scoreTable.setPlaceholder(new Label(EMPTY_TABLE_TEXT));
        scoreTable.prefHeightProperty().bind(root.heightProperty().multiply(TABLE_HEIGHT_PREFERENCE));

        final Button exit = new Button(RETURN_BUTTON_TEXT);
        exit.setOnAction(x -> this.clearSideBar());
        final Button play = new Button(PLAY_BUTTON_TEXT);
        play.setOnAction(x -> LevelDeserializer.tryLoadLevel(this.getSceneManager().get(), descriptor, player));

        final HBox buttons = new HBox(exit, play);

        final File saveFile = descriptor.getSaveFile();
        if (saveFile.exists()) {
            final Button loadSave = new Button(LOAD_SAVE_BUTTON_TEXT);
            loadSave.setOnAction(x -> LevelDeserializer.tryLoadLevel(this.getSceneManager().get(),
                    descriptor.getSaveFileDescription(), player));

            buttons.getChildren().add(loadSave);
        }

        buttons.setAlignment(Pos.CENTER);

        final VBox vbox = new VBox();

        vbox.getChildren().addAll(titleBar, description, scoreTable, buttons);
        vbox.prefWidthProperty().bind(root.widthProperty().multiply(SIDE_BAR_WIDTH_PREFERENCE));
        vbox.setAlignment(Pos.CENTER);
        vbox.setPadding(PANE_PADDING);

        vbox.setFillWidth(true);

        root.setRight(vbox);
    }

    /**
     * Clears the Sidebar.
     */
    public void clearSideBar() {
        final BorderPane root = (BorderPane) this.getRoot();
        root.getChildren().remove(root.getRight());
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
