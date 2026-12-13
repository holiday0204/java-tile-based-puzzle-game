package uk.ac.swan.cs230.chip;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Optional;

import javafx.application.Platform;
import uk.ac.swan.cs230.chip.actor.Actor;
import uk.ac.swan.cs230.chip.actor.Character;
import uk.ac.swan.cs230.chip.actor.ActorLayer;
import uk.ac.swan.cs230.chip.item.Item;
import uk.ac.swan.cs230.chip.item.ItemLayer;
import uk.ac.swan.cs230.chip.menu.LevelDescription;
import uk.ac.swan.cs230.chip.menu.StoredList;
import uk.ac.swan.cs230.chip.tile.Tile;
import uk.ac.swan.cs230.chip.tile.TileLayer;
import uk.ac.swan.cs230.chip.vfx.LightingModel;

/**
 * Serializes the given level to a file.
 * 
 * @author Eris
 */
public class LevelSerializer {
    /** Error message for when IO is unavailable. */
    private static final String IO_ACCESS_ERROR = "Could not access IO, exiting...";
    /** String to end line. */
    private static final String LINE_END = ";\n";
    /**
     * The format for the dimensions data.
     */
    private static final String DIMENSIONS_FORMAT = "%d,%d";
    /**
     * The format for the time data.
     */
    private static final String TIME_FORMAT = "%d";
    /** The level serializing from. */
    private Level level;
    /** String builder for the file. */
    private StringBuilder out;

    /**
     * Constructor for LevelSerializer.
     * 
     * @param level The level you are saving.
     */
    public LevelSerializer(Level level) {
        this.level = level;
        this.out = new StringBuilder();
        this.serialize();

        final LevelDescription description = this.level.getLevelDescription();
        final File file = new File(StoredList.LOCAL_DATA_PATH + description.getSaveFileName());
        final String saveString = this.out.toString();
        try (FileWriter fileWriter = new FileWriter(file)) {
            fileWriter.write(saveString);
        } catch (final IOException e) {
            e.printStackTrace();
            System.err.println(IO_ACCESS_ERROR);
            Platform.exit();
        }
    }

    /**
     * Serialzes each key into the file.
     */
    public void serialize() {
        this.dimensionsKey();
        this.timeKey();
        this.gridKey();
        this.borderKey();
        this.lightingModelKey();
        this.playerInventoryKey();
    }

    /**
     * Serializes the dimensions key.
     */
    private void dimensionsKey() {
        final TileLayer tileLayer = this.level.getTileLayer();
        out.append(String.format(LevelDeserializer.DIMENSIONS_KEY 
                    + LevelDeserializer.KEY_VALUE_SEPARATOR
                    + DIMENSIONS_FORMAT
                    + LINE_END,
                    tileLayer.getWidth(), tileLayer.getHeight()));
    }

    /**
     * Serializes the time key.
     */
    private void timeKey() {
        final GameTimer timer = this.level.getTimer();
        out.append(String.format(LevelDeserializer.TIME_KEY
                    + LevelDeserializer.KEY_VALUE_SEPARATOR
                    + TIME_FORMAT
                    + LINE_END,
                    timer.getMaxTicks() - timer.getCurrentTick()));
    }

    /**
     * Serializes the grid key.
     */
    private void gridKey() {
        out.append(LevelDeserializer.GRID_KEY + LevelDeserializer.KEY_VALUE_SEPARATOR);

        final TileLayer tileLayer = this.level.getTileLayer();
        final ItemLayer itemLayer = this.level.getItemLayer();
        final ActorLayer actorLayer = this.level.getActorLayer();

        for (int y = 0; y < tileLayer.getHeight(); y++) {
            for (int x = 0; x < tileLayer.getWidth(); x++) {
                final Position position = new Position(x, y);
                final Tile tile = tileLayer.getTileAt(position).get();
                final Optional<Item> item = itemLayer.get(position);
                final Optional<Actor> actor = actorLayer.getActor(position);

                out.append('[');
                out.append(tile.serialize());
                out.append(':');
                if (item.isPresent()) {
                    out.append(item.get().serialize());
                }
                out.append(':');
                if (actor.isPresent()) {
                    out.append(actor.get().serialize());
                }
                out.append(']');
            }
        }
        out.append(LINE_END);
    }

    /**
     * Serialize the border key.
     */
    private void borderKey() {
        final Optional<Tile> border = this.level.getTileLayer().getBorderTile();

        if (border.isPresent()) {
            out.append(LevelDeserializer.BORDER_KEY + LevelDeserializer.KEY_VALUE_SEPARATOR);
            out.append(border.get().serialize());
            out.append(LINE_END);
        }
    }

    /**
     * Serialize the lighting model key.
     */
    private void lightingModelKey() {
        final Optional<LightingModel> model = this.level.getLightingModel();

        if (model.isPresent()) {
            out.append(LevelDeserializer.LIGHTING_MODEL_KEY + LevelDeserializer.KEY_VALUE_SEPARATOR);
            out.append(model.get().serialize());
            out.append(LINE_END);
        }
    }

    /**
     * Serialize the inventory key.
     */
    private void playerInventoryKey() {
        final Character player = (Character) this.level.getActorLayer().getPlayerCharacter();
        out.append(LevelDeserializer.INVENTORY_KEY + LevelDeserializer.KEY_VALUE_SEPARATOR);
        final ArrayList<Item> inventory = player.getInventory();
        for (int i = 0; i < inventory.size(); i++) {
            out.append(inventory.get(i).serialize());
            if (i != (inventory.size() - 1)) {
                out.append(',');
            }
        }
        out.append(',');
        out.append(LINE_END);
    }
}
