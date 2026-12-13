package uk.ac.swan.cs230.chip;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.Optional;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javafx.scene.control.Alert;
import javafx.scene.control.TextArea;
import javafx.scene.control.Alert.AlertType;
import javafx.util.Pair;
import uk.ac.swan.cs230.chip.actor.Actor;
import uk.ac.swan.cs230.chip.actor.ActorLayer;
import uk.ac.swan.cs230.chip.actor.Block;
import uk.ac.swan.cs230.chip.item.ComputerChip;
import uk.ac.swan.cs230.chip.item.DoorKey;
import uk.ac.swan.cs230.chip.item.Item;
import uk.ac.swan.cs230.chip.item.ItemLayer;
import uk.ac.swan.cs230.chip.item.KeyColour;
import uk.ac.swan.cs230.chip.menu.LevelDescription;
import uk.ac.swan.cs230.chip.menu.Player;
import uk.ac.swan.cs230.chip.tile.Button;
import uk.ac.swan.cs230.chip.tile.Dirt;
import uk.ac.swan.cs230.chip.tile.Exit;
import uk.ac.swan.cs230.chip.tile.Corner;
import uk.ac.swan.cs230.chip.tile.Ice;
import uk.ac.swan.cs230.chip.tile.Path;
import uk.ac.swan.cs230.chip.tile.Tile;
import uk.ac.swan.cs230.chip.tile.TileLayer;
import uk.ac.swan.cs230.chip.tile.Trap;
import uk.ac.swan.cs230.chip.tile.Wall;
import uk.ac.swan.cs230.chip.tile.Water;
import uk.ac.swan.cs230.chip.tile.ChipSocket;
import uk.ac.swan.cs230.chip.tile.LockedDoor;
import uk.ac.swan.cs230.chip.vfx.FloodFillLightingModel;
import uk.ac.swan.cs230.chip.vfx.LightingModel;
import uk.ac.swan.cs230.chip.vfx.SmoothFloodFillLightingModel;
import uk.ac.swan.cs230.chip.actor.Character;
import uk.ac.swan.cs230.chip.actor.EdgeFollowingMovementController;
import uk.ac.swan.cs230.chip.actor.Monster;

/**
 * Deserializes data from the level file format.
 * 
 * @author Eris
 */
public class LevelDeserializer {
    /** Key for Dimension Value in level file. */
    public static final String DIMENSIONS_KEY = "DIM";
    /** Key for Time Value in level file. */
    public static final String TIME_KEY = "TIME";
    /** Key for Grid Value in level file. */
    public static final String GRID_KEY = "GRID";
    /** Key for Border Value in level file. */
    public static final String BORDER_KEY = "BORDER";
    /** Key for lighting mode in level file. */
    public static final String LIGHTING_MODEL_KEY = "LMODEL";
    /** Key for inventory in level file. */
    public static final Object INVENTORY_KEY = "INV";
    /** RegEx pattern to split each pair into key value. */
    public static final String KEY_VALUE_SEPARATOR = "=";

    /** RegEx pattern to find all whitespace. */
    private static final String REGEX_WHITE_SPACE = "[\n\s ]+";

    /** RegEx pattern to find each pair in a file. */
    private static final String REGEX_SPLIT_FILE = "\\s*;\\s*";
    /** RegEx pattern to extract data from Dimensions. */
    private static final String REGEX_DIMENSIONS_PATTERN = "(\\d+)\s*,\s*(\\d+)";
    /** RegEx pattern to extract data from Time. */
    private static final String REGEX_TIME_PATTERN = "(\\d+)";
    /** RegEx pattern to extract data from Lighting Model. */
    private static final String REGEX_LIGHTING_MODEL_PATTERN = "(.+):(\\{(.+)\\})?";
    /** RegEx pattern to find Tile Declarations. */
    private static final String REGEX_GRID_OUTER_DECLARATION_PATTERN = "\\[(.+?)\\]";
    /** RegEx pattern to exract data from a Declaration. */
    private static final String REGEX_GRID_INNER_DECLARATION_PATTERN = "(.+?)(\\{(.+)\\})?:"
            + "((.+?)(\\{(.+)\\})?)?:((.+?)(\\{(.+)\\})?)?";
    /** RegEx pattern to extract data from the inventory list. */
    private static final String REGEX_INVENTORY_PATTERN = "(.+)\\{(.+)\\}";
    /** RegEx pattern to split data by a comma. */
    private static final String REGEX_COMMA = ",";
    /** String representing the empty direction. */
    private static final String EMPTY_DIRECTION_STRING = "-";

    /** Match group the Width is contained within. */
    private static final int WIDTH_GROUP = 1;
    /** Match group the Height is contained within. */
    private static final int HEIGHT_GROUP = 2;

    /** Match group the Time is contained within. */
    private static final int TIME_GROUP = 1;

    /** Match group the Lighting model type is contained within. */
    private static final int LIGHTING_MODEL_TYPE_GROUP = 1;
    /** Match group then Lighting model data is contained within. */
    private static final int LIGHTING_MODEL_DATA_GROUP = 3;

    /** Match group the Lighting model type is contained within. */
    private static final int INVENTORY_ITEM_TYPE_GROUP = 1;
    /** Match group then Lighting model data is contained within. */
    private static final int INVENTORY_ITEM_DATA_GROUP = 2;

    /** Match group the Tile Type is contained within. */
    private static final int TILE_TYPE_GROUP = 1;
    /** Match group the Tile Data is contained within. */
    private static final int TILE_DATA_GROUP = 3;
    /** Match group the Item Type is contained within. */
    private static final int ITEM_TYPE_GROUP = 5;
    /** Match group the Item Data is contained within. */
    private static final int ITEM_DATA_GROUP = 7;
    /** Match group the Actor Type is contained within. */
    private static final int ACTOR_TYPE_GROUP = 9;
    /** Match group the Actor Data is contained within. */
    private static final int ACTOR_DATA_GROUP = 11;

    /** Exception for an Invalid Key Pair format. */
    private static final String KEY_PAIR_PARSE_EXCEPTION_FORMAT = "Invalid Format for Key Pair: '%s'";
    /** Exception for when a key is missing from the level file. */
    private static final String KEY_NOT_FOUND_EXCEPTION_FORMAT = "Key '%s' was not found in file";
    /** Exception for when a key's value could not be parsed. */
    private static final String VALUE_PARSE_EXCEPTION_FORMAT = "The value of '%s' could not be parsed: '%s'";
    /**
     * Exception for when the ammount of declarations does not match the calculated
     * number of tiles.
     */
    private static final String INCORRECT_DECLARATION_COUNT_EXCEPTION_FORMAT = "Incorrect declaration "
            + "count %d, should be %d";
    /** Exception for when a declaration is missing its content. */
    private static final String MISSING_DECLARATION_CONTENT_EXCEPTION_FORMAT = "None found in declaration %d";
    /** Exception for when there is an invalid Tile in the declaration. */
    private static final String INVALID_TILE_EXCEPTION_FORMAT = "Invalid Tile '%s' in declaration %d";
    /** Exception for when there is an invalid Item in the declaration. */
    private static final String INVALID_ITEM_EXCEPTION_FORMAT = "Invalid Item '%s' in declaration %d";
    /** Exception for when there is an invalid Actor in the declaration. */
    private static final String INVALID_ACTOR_EXCEPTION_FORMAT = "Invalid Actor '%s' in declaration %d";
    /** Exception for when the data cannot be parsed for the type. */
    private static final String INVALID_DATA_EXCEPTION_FORMAT = "Invalid Data '%s' for type '%s'";
    /** Exception for when data is expected but does not exist. */
    private static final String MISSING_DATA_EXCEPTION_FORMAT = "Missing Data for type '%s'";
    /** Exception for when multiple buttons have the same ID. */
    private static final String INVALID_BUTTON_ID_EXCEPTION_FORMAT = "Multiple Buttons with the same ID %d";

    /** Displays the Exception which occured while loading a level. */
    private static final String TRY_LOAD_LEVEL_EXCEPTION_FORMAT = "Level '%s' in file '%s' failed to load."
            + "\nException: %s";

    /** Exception for when no player is added in the level file. */
    private static final String PLAYER_DOES_NOT_EXIST_EXCEPTION = "No player added in level file";
    /** Exception for when no exit is added in the level file. */
    private static final String EXIT_DOES_NOT_EXIST_EXCEPTION = "No exit in the level file";
    /** The level itself. */
    private Level level;
    /** The description of the level. */
    private LevelDescription description;

    /** The timer of the level. */
    private GameTimer timer;

    /** The tile layer of the level. */
    private TileLayer tileLayer;
    /** The actor layer of the level. */
    private ActorLayer actorLayer;
    /** The item layer of the level. */
    private ItemLayer itemLayer;
    /** The lighting model of the level. */
    private Optional<LightingModel> lightingModel = Optional.empty();


    /**
     * Constructor for a level deserializer.
     * 
     * @param level The level associated with the deserializer.
     * 
     * @throws FileNotFoundException    if the file cannot be loaded.
     * @throws IllegalArgumentException if there is an issue parsing the file.
     */
    public LevelDeserializer(Level level) throws FileNotFoundException {
        this.level = level;
        this.description = level.getLevelDescription();
        this.deserialize();
    }

    /**
     * Gets the built timer.
     * 
     * @return The timer.
     */
    public GameTimer getTimer() {
        return this.timer;
    }

    /**
     * Gets the built tile layer.
     * 
     * @return The tile layer.
     */
    public TileLayer getTileLayer() {
        return this.tileLayer;
    }

    /**
     * Gets the built actor layer.
     * 
     * @return The actor layer.
     */
    public ActorLayer getActorLayer() {
        return this.actorLayer;
    }

    /**
     * Gets the built item layer.
     * 
     * @return The item layer.
     */
    public ItemLayer getItemLayer() {
        return this.itemLayer;
    }

    /**
     * Gets the lighting model.
     * 
     * @return The lighting model.
     */
    public Optional<LightingModel> getLightingModel() {
        return this.lightingModel;
    }

    /**
     * Trys to load the level from the file into the SceneManager.
     * If it is unsuccessful it catches the exception and displays a prompt.
     * 
     * @param sceneManager     The scene manager to load into.
     * @param levelDescription The level description.
     * @param player           The player to play the level.
     */
    public static void tryLoadLevel(SceneManager sceneManager, LevelDescription levelDescription, Player player) {
        try {
            final Level level = new Level(levelDescription, player);
            sceneManager.loadScene(level);
        } catch (Exception e) {
            final StringWriter stringWriter = new StringWriter();
            final PrintWriter printWriter = new PrintWriter(stringWriter);
            e.printStackTrace(printWriter);

            final String formattedString = String.format(TRY_LOAD_LEVEL_EXCEPTION_FORMAT,
                    levelDescription.getTitle(),
                    levelDescription.getFileName(),
                    stringWriter.toString());

            final TextArea area = new TextArea(formattedString);
            area.setWrapText(true);
            area.setEditable(false);

            final Alert alert = new Alert(AlertType.ERROR);
            alert.getDialogPane().setContent(area);
            alert.setResizable(true);

            alert.showAndWait();
        }
    }

    private void deserialize() throws FileNotFoundException {
        final File file = this.description.getLevelFile();
        try (Scanner fileScanner = new Scanner(file)) {
            fileScanner.useDelimiter(REGEX_SPLIT_FILE);

            final HashMap<String, String> keyPairs = new HashMap<>();
            while (fileScanner.hasNext()) {
                final String keyPairString = fileScanner.next()
                        .replaceAll(REGEX_WHITE_SPACE, "")
                        .toUpperCase();

                final String[] split = keyPairString.split(KEY_VALUE_SEPARATOR);
                if (split.length > 2) {
                    throw new IllegalArgumentException(
                            String.format(KEY_PAIR_PARSE_EXCEPTION_FORMAT, keyPairString));
                }

                keyPairs.put(split[0].toUpperCase(), split[1]);
            }

            if (!keyPairs.containsKey(DIMENSIONS_KEY)) {
                throw new IllegalArgumentException(
                        String.format(KEY_NOT_FOUND_EXCEPTION_FORMAT, DIMENSIONS_KEY));
            }
            final Pair<Integer, Integer> dimensions = this.parseDimensions(keyPairs.get(DIMENSIONS_KEY));

            this.tileLayer = new TileLayer(this.level, dimensions.getKey(), dimensions.getValue());
            this.actorLayer = new ActorLayer(this.level);
            this.itemLayer = new ItemLayer(this.level);

            if (!keyPairs.containsKey(TIME_KEY)) {
                throw new IllegalArgumentException(
                        String.format(KEY_NOT_FOUND_EXCEPTION_FORMAT, TIME_KEY));
            }
            final Integer ticks = this.parseTime(keyPairs.get(TIME_KEY));
            this.timer = new GameTimer(ticks);

            if (!keyPairs.containsKey(GRID_KEY)) {
                throw new IllegalArgumentException(
                        String.format(KEY_NOT_FOUND_EXCEPTION_FORMAT, GRID_KEY));
            }
            this.parseGrid(keyPairs.get(GRID_KEY));

            if (keyPairs.containsKey(BORDER_KEY)) {
                final Tile border = this.parseBorderTile(keyPairs.get(BORDER_KEY));
                this.tileLayer.setBorderTile(border);
            }

            if (keyPairs.containsKey(LIGHTING_MODEL_KEY)) {
                this.lightingModel = this.parseLightingModel(keyPairs.get(LIGHTING_MODEL_KEY));
            }

            if (keyPairs.containsKey(INVENTORY_KEY)) {
                parseInventory(keyPairs.get(INVENTORY_KEY));
            }
        }
    }

    /**
     * Parses the values of the Dimensions key.
     * 
     * @param string The value string of the Dimensions Key.
     * @return Pair of integers (width, height).
     * @throws IllegalArgumentException if it cannot parse fully.
     */
    private Pair<Integer, Integer> parseDimensions(String string) {
        final Pattern r = Pattern.compile(REGEX_DIMENSIONS_PATTERN);
        final Matcher m = r.matcher(string);

        if (m.find()) {
            final int width = Integer.parseInt(m.group(WIDTH_GROUP));
            final int height = Integer.parseInt(m.group(HEIGHT_GROUP));
            return new Pair<Integer, Integer>(width, height);
        } else {
            throw new IllegalArgumentException(
                    String.format(VALUE_PARSE_EXCEPTION_FORMAT, DIMENSIONS_KEY, string));
        }
    }

    /**
     * Parses the value of the Time key.
     * 
     * @param string The value string of the Time Key.
     * @return The time in ticks.
     * @throws IllegalArgumentException if it cannot parse fully.
     */
    private int parseTime(String string) {
        final Pattern r = Pattern.compile(REGEX_TIME_PATTERN);
        final Matcher m = r.matcher(string);

        if (m.find()) {
            final int timeLimit = Integer.parseInt(m.group(TIME_GROUP));
            return timeLimit;
        } else {
            throw new IllegalArgumentException(
                    String.format(VALUE_PARSE_EXCEPTION_FORMAT, TIME_KEY, string));
        }
    }

    /**
     * Parses the value of the Border key.
     * 
     * @param string The value string of the Border Key.
     * @return The border tile.
     * @throws IllegalArgumentException if it cannot parse fully.
     */
    private Tile parseBorderTile(String string) {
        return this.matchTile(0, string, null);
    }

    private Optional<LightingModel> parseLightingModel(String string) {
        final Pattern r = Pattern.compile(REGEX_LIGHTING_MODEL_PATTERN);
        final Matcher m = r.matcher(string);

        if (m.find()) {
            switch (m.group(LIGHTING_MODEL_TYPE_GROUP).toUpperCase()) {
                case FloodFillLightingModel.SERIALIZATION_ID -> {
                    if (m.groupCount() >= LIGHTING_MODEL_DATA_GROUP) {
                        final String[] splitData = m.group(LIGHTING_MODEL_DATA_GROUP).split(REGEX_COMMA);
                        final LinkedList<String> stream = new LinkedList<>(Arrays.asList(splitData));

                        final FloodFillLightingModel model = new FloodFillLightingModel(
                                Double.parseDouble(stream.removeFirst()),
                                Double.parseDouble(stream.removeFirst()),
                                Integer.parseInt(stream.removeFirst()),
                                stream.removeFirst(),
                                stream.removeFirst());
                        return Optional.of(model);
                    } else {
                        return Optional.of(new FloodFillLightingModel());
                    }
                }
                case SmoothFloodFillLightingModel.SERIALIZATION_ID -> {
                    if (m.groupCount() >= LIGHTING_MODEL_DATA_GROUP) {
                        final String[] splitData = m.group(LIGHTING_MODEL_DATA_GROUP).split(REGEX_COMMA);
                        final LinkedList<String> stream = new LinkedList<>(Arrays.asList(splitData));

                        final SmoothFloodFillLightingModel model = new SmoothFloodFillLightingModel(
                                Double.parseDouble(stream.removeFirst()),
                                Double.parseDouble(stream.removeFirst()),
                                Integer.parseInt(stream.removeFirst()),
                                stream.removeFirst(),
                                stream.removeFirst());
                        return Optional.of(model);
                    } else {
                        return Optional.of(new SmoothFloodFillLightingModel());
                    }
                }
                default -> {
                    return Optional.empty();
                }
            }
        } else {
            throw new IllegalArgumentException(
                    String.format(VALUE_PARSE_EXCEPTION_FORMAT, LIGHTING_MODEL_KEY, string));
        }
    }

    /**
     * Parses the Values of the Inventory key.
     * 
     * @param string The value string of the Inventory Key.
     * @throws IllegalArgumentException if it cannot parse fully.
     */
    private void parseInventory(String string) {
        final Character player = this.actorLayer.getPlayerCharacter();

        final String[] splitData = string.split(REGEX_COMMA);
        final LinkedList<String> stream = new LinkedList<>(Arrays.asList(splitData));

        final Pattern r = Pattern.compile(REGEX_INVENTORY_PATTERN);
        while (stream.peek() != null) {
            final Matcher m = r.matcher(stream.removeFirst());

            if (m.find()) {
                final String type = m.group(INVENTORY_ITEM_TYPE_GROUP);
                final String data = m.group(INVENTORY_ITEM_DATA_GROUP);

                player.addToInventory(this.matchItem(0, type, Optional.of(data)));
            }
        }
    }

    /**
     * Parses the Values of the Grid key.
     * 
     * @param string The value string of the Grid Key.
     * @throws IllegalArgumentException if it cannot parse fully.
     */
    private void parseGrid(String string) {
        final Pattern declarationOuterPattern = Pattern.compile(REGEX_GRID_OUTER_DECLARATION_PATTERN);
        final Matcher declarationOuterMatcher = declarationOuterPattern.matcher(string);

        final ArrayList<String> declarations = new ArrayList<>();
        while (declarationOuterMatcher.find()) {
            declarations.add(declarationOuterMatcher.group(1));
        }

        final Pattern declarationInnnerPattern = Pattern.compile(REGEX_GRID_INNER_DECLARATION_PATTERN);

        final int tileCount = this.tileLayer.getWidth() * this.tileLayer.getHeight();
        if (declarations.size() != tileCount) {
            throw new IllegalArgumentException(
                    String.format(INCORRECT_DECLARATION_COUNT_EXCEPTION_FORMAT,
                            declarations.size(), tileCount));
        }

        for (int i = 0; i < declarations.size(); i++) {
            final Matcher declarationInnerMatcher = declarationInnnerPattern.matcher(declarations.get(i));
            if (!declarationInnerMatcher.find()) {
                throw new IllegalArgumentException(
                        String.format(MISSING_DECLARATION_CONTENT_EXCEPTION_FORMAT, i));
            }

            final String[] groups = new String[declarationInnerMatcher.groupCount() + 1];
            for (int j = 0; j <= declarationInnerMatcher.groupCount(); j++) {
                groups[j] = declarationInnerMatcher.group(j);
            }

            final Position tilePosition = new Position(
                    i % this.tileLayer.getWidth(),
                    i / this.tileLayer.getWidth());

            // Load Tile Data
            final String tileType = groups[TILE_TYPE_GROUP];
            final Optional<String> tileData = Optional.ofNullable(groups[TILE_DATA_GROUP]);
            final Tile tile = this.matchTile(i, tileType, tileData);
            this.tileLayer.setTileAt(tilePosition, tile);

            // Load Item Data
            final Optional<String> itemType = Optional.ofNullable(groups[ITEM_TYPE_GROUP]);
            final Optional<String> itemData = Optional.ofNullable(groups[ITEM_DATA_GROUP]);
            if (itemType.isPresent()) {
                final Item item = this.matchItem(i, itemType.get(), itemData);
                this.itemLayer.add(tilePosition, item);
            }

            // Load Actor Data
            final Optional<String> actorType = Optional.ofNullable(groups[ACTOR_TYPE_GROUP]);
            final Optional<String> actorData = Optional.ofNullable(groups[ACTOR_DATA_GROUP]);
            if (actorType.isPresent()) {
                final Actor actor = this.matchActor(i, actorType.get(), actorData);
                this.actorLayer.add(actor, tilePosition);
            }
        }

        final HashMap<Integer, LinkedList<Trap>> trapMap = new HashMap<>();
        for (int i = 0; i < declarations.size(); i++) {
            final Position tilePosition = new Position(
                    i % this.tileLayer.getWidth(),
                    i / this.tileLayer.getWidth());

            if (this.tileLayer.getTileAt(tilePosition).get() instanceof Trap tileTrap) {
                final int id = tileTrap.getTrapID();

                if (trapMap.get(id) == null) {
                    trapMap.put(id, new LinkedList<>());
                }

                trapMap.get(id).add(tileTrap);
            }
        }

        final HashSet<Integer> buttonIDS = new HashSet<>();
        for (int i = 0; i < declarations.size(); i++) {
            final Position tilePosition = new Position(
                    i % this.tileLayer.getWidth(),
                    i / this.tileLayer.getWidth());

            if (this.tileLayer.getTileAt(tilePosition).get() instanceof Button tileButton) {
                final int id = tileButton.getButtonID();
                if (!buttonIDS.add(id)) {
                    throw new IllegalArgumentException(
                            String.format(INVALID_BUTTON_ID_EXCEPTION_FORMAT, id));
                }

                final LinkedList<Trap> traps = trapMap.get(id);
                if (traps != null) {
                    for (final Trap trap : traps) {
                        tileButton.addTrap(trap);
                    }
                }
            }
        }

        // Test if player exists
        try {
            this.actorLayer.getPlayerCharacter();
        } catch (IllegalStateException e) {
            throw new IllegalStateException(PLAYER_DOES_NOT_EXIST_EXCEPTION);
        }

        // Test if the exist exists
        boolean hasExit = false;
        for (int i = 0; i < declarations.size(); i++) {
            final Position tilePosition = new Position(
                    i % this.tileLayer.getWidth(),
                    i / this.tileLayer.getWidth());

            if (this.tileLayer.getTileAt(tilePosition).get() instanceof Exit) {
                hasExit = true;
            }
        }
        if (!hasExit) {
            throw new IllegalStateException(EXIT_DOES_NOT_EXIST_EXCEPTION);
        }
    }

    /**
     * Matches the type of the Tile and the data it might have associated with it.
     * 
     * @param index      The index of the declaration.
     * @param type       The type of the Tile as a String.
     * @param dataOption The data it might have as a String.
     * @return The Tile.
     * @throws IllegalArgumentException if a parsing issue occurs.
     */
    private Tile matchTile(int index, String type, Optional<String> dataOption) {
        switch (type) {
            case Path.SERIALIZATION_ID -> { // Path
                return new Path();
            }
            case Wall.SERIALIZATION_ID -> { // Wall
                return new Wall();
            }
            case Dirt.SERIALIZATION_ID -> { // Dirt
                return new Dirt();
            }
            case Water.SERIALIZATION_ID -> { // Water
                return new Water();
            }
            case Exit.SERIALIZATION_ID -> { // Exit
                return new Exit();
            }
            case Button.SERIALIZATION_ID -> { // Button
                if (dataOption.isEmpty()) {
                    throw new IllegalArgumentException(
                            String.format(MISSING_DATA_EXCEPTION_FORMAT, type));
                }
                final String data = dataOption.get();
                final int id;
                try {
                    id = Integer.parseInt(data);
                } catch (IllegalArgumentException e) {
                    throw new IllegalArgumentException(
                            String.format(INVALID_DATA_EXCEPTION_FORMAT, dataOption, type));
                }
                return new Button(false, id);
            }
            case Trap.SERIALIZATION_ID -> { // Trap
                if (dataOption.isEmpty()) {
                    throw new IllegalArgumentException(
                            String.format(MISSING_DATA_EXCEPTION_FORMAT, type));
                }
                final String data = dataOption.get();
                final int id;
                try {
                    id = Integer.parseInt(data);
                } catch (IllegalArgumentException e) {
                    throw new IllegalArgumentException(
                            String.format(INVALID_DATA_EXCEPTION_FORMAT, dataOption, type));
                }
                return new Trap(id);
            }
            case ChipSocket.SERIALIZATION_ID -> { // Socket
                if (dataOption.isEmpty()) {
                    throw new IllegalArgumentException(
                            String.format(MISSING_DATA_EXCEPTION_FORMAT, type));
                }
                final String data = dataOption.get();
                final int count;
                try {
                    count = Integer.parseInt(data);
                } catch (IllegalArgumentException e) {
                    throw new IllegalArgumentException(
                            String.format(INVALID_DATA_EXCEPTION_FORMAT, dataOption, type));
                }
                return new ChipSocket(count);
            }
            case LockedDoor.SERIALIZATION_ID -> { // Locked Door
                if (dataOption.isEmpty()) {
                    throw new IllegalArgumentException(
                            String.format(MISSING_DATA_EXCEPTION_FORMAT, type));
                }
                final String data = dataOption.get();
                final KeyColour colour;
                try {
                    colour = KeyColour.fromString(data);
                } catch (IllegalArgumentException e) {
                    throw new IllegalArgumentException(
                            String.format(INVALID_DATA_EXCEPTION_FORMAT, dataOption, type));
                }
                return new LockedDoor(colour);
            }
            case Ice.SERIALIZATION_ID -> { // Ice
                if (dataOption.isEmpty()) {
                    throw new IllegalArgumentException(
                            String.format(MISSING_DATA_EXCEPTION_FORMAT, type));
                }
                final String data = dataOption.get();
                final Optional<Corner> corner;
                corner = switch (data) {
                    case EMPTY_DIRECTION_STRING -> Optional.empty();
                    default -> Optional.of(Corner.fromString(data));
                };

                if (corner.isPresent()) {
                    return new Ice(corner.get());
                } else {
                    return new Ice();
                }
            }
            default -> {
                throw new IllegalArgumentException(
                        String.format(INVALID_TILE_EXCEPTION_FORMAT, type, index));
            }
        }
    }

    /**
     * Matches the type of the Item and the data it might have associated with it.
     * 
     * @param index      The index of the declaration.
     * @param type       The type of the Item as a String.
     * @param dataOption The data it might have as a String.
     * @return The Item.
     * @throws IllegalArgumentException if a parsing issue occurs.
     */
    private Item matchItem(int index, String type, Optional<String> dataOption) {
        switch (type) {
            case ComputerChip.SERIALIZATION_ID -> { // Chip
                if (dataOption.isEmpty()) {
                    return new ComputerChip();
                } else {
                    final String data = dataOption.get();
                    final int count;
                    try {
                        count = Integer.parseInt(data);
                    } catch (IllegalArgumentException e) {
                        throw new IllegalArgumentException(
                                String.format(INVALID_DATA_EXCEPTION_FORMAT, dataOption, type));
                    }
                    return new ComputerChip(count);
                }

            }
            case DoorKey.SERIALIZATION_ID -> { // Key
                if (dataOption.isEmpty()) {
                    throw new IllegalArgumentException(
                            String.format(MISSING_DATA_EXCEPTION_FORMAT, type));
                }
                final String data = dataOption.get();
                final KeyColour colour;
                try {
                    colour = KeyColour.fromString(data);
                } catch (IllegalArgumentException e) {
                    throw new IllegalArgumentException(
                            String.format(INVALID_DATA_EXCEPTION_FORMAT, dataOption, type));
                }
                return new DoorKey(colour);
            }
            default -> {
                throw new IllegalArgumentException(
                        String.format(INVALID_ITEM_EXCEPTION_FORMAT, type, index));
            }
        }
    }

    /**
     * Matches the type of the Actor and the data it might have associated with it.
     * 
     * @param index      The index of the declaration.
     * @param type       The type of the Actor as a String.
     * @param dataOption The data it might have as a String.
     * @return The Actor.
     * @throws IllegalArgumentException if a parsing issue occurs.
     */
    private Actor matchActor(int index, String type, Optional<String> dataOption) {
        switch (type) {
            case Character.SERIALIZATION_ID -> { // Player
                if (dataOption.isEmpty()) {
                    throw new IllegalArgumentException(
                            String.format(MISSING_DATA_EXCEPTION_FORMAT, type));
                }
                final String data = dataOption.get();
                final Optional<Direction> direction;
                try {
                    direction = this.parseOptionalDirection(data);
                } catch (IllegalArgumentException e) {
                    throw new IllegalArgumentException(
                            String.format(INVALID_DATA_EXCEPTION_FORMAT, dataOption, type));
                }
                return new Character(this.actorLayer, direction);
            }
            case Block.SERIALIZATION_ID -> {
                if (dataOption.isEmpty()) {
                    throw new IllegalArgumentException(
                            String.format(MISSING_DATA_EXCEPTION_FORMAT, type));
                }
                final String data = dataOption.get();
                final Optional<Direction> direction;
                try {
                    direction = this.parseOptionalDirection(data);
                } catch (IllegalArgumentException e) {
                    throw new IllegalArgumentException(
                            String.format(INVALID_DATA_EXCEPTION_FORMAT, dataOption, type));
                }
                return new Block(this.actorLayer, direction);
            }
            case Monster.FROG_SERIALIZATION_ID -> { // Frog
                if (dataOption.isEmpty()) {
                    throw new IllegalArgumentException(
                            String.format(MISSING_DATA_EXCEPTION_FORMAT, type));
                }
                final String data = dataOption.get();
                final Optional<Direction> velocity;
                try {
                    velocity = this.parseOptionalDirection(data);
                } catch (IllegalArgumentException e) {
                    throw new IllegalArgumentException(
                            String.format(INVALID_DATA_EXCEPTION_FORMAT, dataOption, type));
                }
                return Monster.buildFrog(this.actorLayer, velocity);
            }
            case Monster.BUG_SERIALIZATION_ID -> { // Bug
                if (dataOption.isEmpty()) {
                    throw new IllegalArgumentException(
                            String.format(MISSING_DATA_EXCEPTION_FORMAT, type));
                }
                final String data = dataOption.get();
                final String[] dataSplit = data.split(REGEX_COMMA);

                final Direction direction;
                try {
                    direction = Direction.fromString(dataSplit[0]);
                } catch (IllegalArgumentException e) {
                    throw new IllegalArgumentException(
                            String.format(INVALID_DATA_EXCEPTION_FORMAT, dataOption, type));
                }

                final boolean edgeDirection;
                try {
                    edgeDirection = switch (dataSplit[1]) {
                        case EdgeFollowingMovementController.LEFT_STRING -> true;
                        case EdgeFollowingMovementController.RIGHT_STRING -> false;
                        default -> throw new IllegalArgumentException();
                    };
                } catch (IllegalArgumentException e) {
                    throw new IllegalArgumentException(
                            String.format(INVALID_DATA_EXCEPTION_FORMAT, dataOption, type));
                }

                return Monster.buildBug(this.actorLayer, direction, edgeDirection);
            }
            case Monster.BALL_SERIALIZATION_ID -> { // Ball
                if (dataOption.isEmpty()) {
                    throw new IllegalArgumentException(
                            String.format(MISSING_DATA_EXCEPTION_FORMAT, type));
                }
                final String data = dataOption.get();
                final Direction direction;
                try {
                    direction = Direction.fromString(data);
                } catch (IllegalArgumentException e) {
                    throw new IllegalArgumentException(
                            String.format(INVALID_DATA_EXCEPTION_FORMAT, dataOption, type));
                }
                return Monster.buildPinkBall(this.actorLayer, direction);
            }
            default -> {
                throw new IllegalArgumentException(
                        String.format(INVALID_ACTOR_EXCEPTION_FORMAT, type, index));
            }
        }
    }

    /**
     * Parse a String for an Optional Direction.
     * 
     * @param value The String parsing from.
     * @return The direction.
     */
    private Optional<Direction> parseOptionalDirection(String value) {
        switch (value) {
            case EMPTY_DIRECTION_STRING -> {
                return Optional.empty();
            }
            default -> {
                return Optional.of(Direction.fromString(value));
            }
        }
    }
}
