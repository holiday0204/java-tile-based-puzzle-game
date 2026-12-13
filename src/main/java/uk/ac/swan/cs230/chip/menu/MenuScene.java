package uk.ac.swan.cs230.chip.menu;

import java.util.Optional;

import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import uk.ac.swan.cs230.chip.AppScene;
import uk.ac.swan.cs230.chip.SceneManager;

/**
 * Scene for the Menu Screen.
 * 
 * @author Eris
 */
public final class MenuScene extends AppScene {

    /** The padding used for the Player Select Panel. */
    private static final Insets PLAYER_SELECT_PANEL_PADDING = new Insets(50);
    /** Width of Items in the Menu relative to window. */
    private static final int MENU_ITEM_WIDTH = 6;
    /** Height of Items in the Menu relative to itself. */
    private static final int MENU_ITEM_HEIGHT = 3;
    /** Spacing between Menu Items. */
    private static final int MENU_ITEM_SPACING = 50;
    /** Tables preference for how wide it is. */
    private static final double TABLE_WIDTH_PREFERENCE = 0.5;
    /** The columns preference for how wide it is. */
    private static final double COLUMN_WIDTH_PREFERENCE = 0.5;
    /** Text displayed when the table is empty. */
    private static final String EMPTY_TABLE_TEXT = "No available players";
    /** Text displayed on the Play button. */
    private static final String PLAY_BUTTON_TEXT = "Play";
    /** Text displayed on the Change Player button. */
    private static final String CHANGE_PLAYER_BUTTON_TEXT = "Change Player";
    /** Text displayed on the Quit button. */
    private static final String QUIT_BUTTON_TEXT = "Quit";
    /** Name of the column displaying player names. */
    private static final String PLAYER_NAME_COLUMN_NAME = "Player Name";
    /** Name of the column displaying the Max level achieved by the player. */
    private static final String MAX_LEVEL_ACHIEVED_COLUMN_NAME = "Max Level Achieved";
    /** Text displayed on the delete player button. */
    private static final String DELETE_BUTTON_TEXT = "Delete";
    /** Text displayed on the add player button. */
    private static final String ADD_BUTTON_TEXT = "Add";
    /** Text displayed when prompted to enter a player name. */
    private static final String ENTER_PLAYER_PROMPT = "Enter Player Name:";
    /** Text displayed on the select player button. */
    private static final String SELECT_BUTTON_TEXT = "Select";
    /**
     * Text displayed as the title of the game.
     */
    private static final String GAME_TITLE = "Chip's Challenge";
    /** Font for the title. */
    private static final Font TITLE_FONT = Font.font("verdana", FontWeight.BOLD, FontPosture.REGULAR, 60);
    
    /** The Player Data store. */
    private final PlayerData players = new PlayerData();
    /** The current Player if available. */
    private Optional<Player> currentPlayer = Optional.empty();

    /**
     * Constuctor for Default Menu Scene.
     */
    public MenuScene() {
        super(new StackPane());
        this.createMenuButtons();
        this.createPlayerSelectionBox();
    }

    /**
     * Constuctor for Menu Scene with player selected.
     * 
     * @param player The Player.
     */
    public MenuScene(Player player) {
        super(new StackPane());

        this.createMenuButtons();

        final Optional<Player> playerOpt = this.players.findPlayer(player.getName());
        if (playerOpt.isPresent()) {
            this.currentPlayer = playerOpt;
        } else {
            this.createPlayerSelectionBox();
        }
    }

    /**
     * Create the Buttons for navigaging the Menu with.
     */
    public void createMenuButtons() {
        final StackPane root = (StackPane) this.getRoot();

        final Text titleText = new Text(GAME_TITLE);
        titleText.setFont(TITLE_FONT);

        final Button playButton = new Button(PLAY_BUTTON_TEXT);
        playButton.setOnAction(e -> {
            final SceneManager sceneManager = this.getSceneManager().get();
            sceneManager.loadScene(new LevelSelectScene(this.currentPlayer.get()));
        });

        playButton.prefWidthProperty().bind(root.widthProperty().divide(MENU_ITEM_WIDTH));
        playButton.prefHeightProperty().bind(playButton.widthProperty().divide(MENU_ITEM_HEIGHT));

        final Button quitButton = new Button(QUIT_BUTTON_TEXT);
        quitButton.setOnAction(e -> Platform.exit());

        quitButton.prefWidthProperty().bind(root.widthProperty().divide(MENU_ITEM_WIDTH));
        quitButton.prefHeightProperty().bind(quitButton.widthProperty().divide(MENU_ITEM_HEIGHT));

        final Button changePlayer = new Button(CHANGE_PLAYER_BUTTON_TEXT);
        changePlayer.setOnAction(e -> this.createPlayerSelectionBox());

        changePlayer.prefWidthProperty().bind(root.widthProperty().divide(MENU_ITEM_WIDTH));
        changePlayer.prefHeightProperty().bind(changePlayer.widthProperty().divide(MENU_ITEM_HEIGHT));

        final VBox vbox = new VBox();
        vbox.setAlignment(Pos.CENTER);
        vbox.getChildren().addAll(titleText, playButton, changePlayer, quitButton);

        vbox.setSpacing(MENU_ITEM_SPACING);

        root.getChildren().add(vbox);
    }

    /**
     * Shows the player selection pane.
     */
    public void createPlayerSelectionBox() {
        final StackPane root = (StackPane) this.getRoot();

        final TableColumn<Player, String> nameColumn = new TableColumn<>(PLAYER_NAME_COLUMN_NAME);
        nameColumn.setCellValueFactory(p -> new SimpleStringProperty(p.getValue().getName()));
        final TableColumn<Player, String> levelColumn = new TableColumn<>(MAX_LEVEL_ACHIEVED_COLUMN_NAME);
        levelColumn.setCellValueFactory(
                p -> new SimpleStringProperty(Integer.toString(p.getValue().getMaxLevel())));

        final TableView<Player> table = new TableView<>(this.players.getObservableList());
        table.getColumns().add(nameColumn);
        table.getColumns().add(levelColumn);
        nameColumn.setSortable(false);
        levelColumn.setSortable(false);

        table.prefWidthProperty().bind(root.widthProperty().multiply(TABLE_WIDTH_PREFERENCE));
        nameColumn.prefWidthProperty().bind(table.widthProperty().multiply(COLUMN_WIDTH_PREFERENCE));
        levelColumn.prefWidthProperty().bind(table.widthProperty().multiply(COLUMN_WIDTH_PREFERENCE));

        table.setPlaceholder(new Label(EMPTY_TABLE_TEXT));

        final Button delete = new Button(DELETE_BUTTON_TEXT);
        delete.setOnAction(x -> {
            final Optional<Player> entry = Optional.ofNullable(table.getSelectionModel().getSelectedItem());
            entry.ifPresent(e -> {
                this.players.deletePlayer(e.getName());
                table.getSelectionModel().clearSelection();
                table.refresh();
            });
        });

        final Button create = new Button(ADD_BUTTON_TEXT);
        create.setOnAction(x -> {
            final TextInputDialog td = new TextInputDialog();
            td.setHeaderText(ENTER_PLAYER_PROMPT);
            final Optional<String> result = td.showAndWait();

            if (result.isPresent()) {
                final String resultString = result.get().trim();
                if (!resultString.isEmpty()) {
                    this.players.createNewPlayer(result.get().trim());
                    root.getChildren().removeLast();
                    this.createPlayerSelectionBox();
                }
            }
        });

        final Button select = new Button(SELECT_BUTTON_TEXT);
        select.setOnAction(x -> {
            final Optional<Player> entry = Optional.ofNullable(table.getSelectionModel().getSelectedItem());
            entry.ifPresent(e -> {
                this.currentPlayer = Optional.of(e);
                ((StackPane) this.getRoot()).getChildren().removeLast();
            });
        });

        final HBox buttons = new HBox(delete, create, select);
        HBox.setHgrow(buttons, Priority.NEVER);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        final VBox playerSelectPane = new VBox();
        playerSelectPane.setAlignment(Pos.CENTER);

        playerSelectPane.setPadding(PLAYER_SELECT_PANEL_PADDING);
        playerSelectPane.getChildren().addAll(table, buttons);

        root.getChildren().add(playerSelectPane);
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
