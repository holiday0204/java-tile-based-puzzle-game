package uk.ac.swan.cs230.chip.tile;

import java.util.Objects;
import java.util.Optional;

import javafx.scene.canvas.GraphicsContext;
import uk.ac.swan.cs230.chip.Level;
import uk.ac.swan.cs230.chip.Position;
import uk.ac.swan.cs230.chip.Region;
import uk.ac.swan.cs230.chip.sprite.Sprite;

/**
 * Represents a layer of tiles in a level.
 */
public class TileLayer {
    /**
     * The message for the exception thrown when the provided border tile is null.
     */
    private static final String BORDER_NULL_MESSAGE = "borderTile cannot be null.";
    /** String format for invalid Tile Position. */
    private static final String INVALID_TILE_POSITION_FORMAT = "Tile Position ('%d', %d) is not valid";
    /** The width of the tile layer. */
    private int width;
    /** The height of the tile layer. */
    private int height;
    /** The level which refer to the tile layer. */
    private Level level;
    /** The tiles the tile layer stores. */
    private Tile[][] tiles;
    /**
     * The tile used as a border around the level.
     */
    private Optional<Tile> borderTile;

    /**
     * Constructs a tile layer with the specified width and height based on the
     * given level.
     * 
     * @param level  The level to which the tile layer belongs.
     * @param width  The width of the tile layer.
     * @param height The height of the tile layer.
     */
    public TileLayer(Level level, int width, int height) {
        this.level = level;
        this.width = width;
        this.height = height;
        this.tiles = new Tile[width][height];
        this.borderTile = Optional.empty();
    }

    /**
     * Gets the width of the tile layer.
     * 
     * @return The width of the tile layer.
     **/
    public int getWidth() {
        return width;
    }

    /**
     * Gets the height of the tile layer.
     * 
     * @return The height of the tile layer.
     **/
    public int getHeight() {
        return height;
    }

    /**
     * Gets the level to the tile layer.
     * 
     * @return The level which refer to the tile layer..
     */
    public Level getLevel() {
        return level;
    }
    /**
     * Gets the border tile for this tile layer.
     *
     * @return A tile that should render as a border or empty if a tile is not set.
     */
    public Optional<Tile> getBorderTile() {
        return borderTile;
    }

    /**
     * Sets the border tile for this tile layer.
     *
     * @param borderTile A tile that should render as a border.
     *
     * @throws NullPointerException if the provided borderTile is null.
     */
    public void setBorderTile(Tile borderTile) {
        this.borderTile = Optional.of(Objects.requireNonNull(borderTile, BORDER_NULL_MESSAGE));
    }

    /**
     * Gets the tile at the specified position in the layer.
     * 
     * @param position The position of the tile.
     * @return The tile at the specified position.
     */
    public Optional<Tile> getTileAt(Position position) {
        if (isValidPosition(position)) {
            return Optional.ofNullable(tiles[position.getX()][position.getY()]);
        }
        return Optional.empty();
    }

    /**
     * Sets the tile at the specified position in the layer.
     * 
     * @param position The position of the tile.
     * @param tile     The new tile for the specified position.
     * 
     * @throws IllegalArgumentException if the position is not valid.
     */
    public void setTileAt(Position position, Tile tile) {
        if (isValidPosition(position)) {
            tiles[position.getX()][position.getY()] = tile;
            tile.setTileLayer(this);
            tile.setPosition(position);
        } else {
            throw new IllegalArgumentException(
                    String.format(INVALID_TILE_POSITION_FORMAT, position.getX(), position.getY()));
        }
    }

    /**
     * Draws all tiles in this TileLayer.
     *
     * @param context The graphics context to which the tiles should be drawn.
     * @param cullingRegion The region in which tiles should be drawn.
     */
    public void draw(GraphicsContext context, Region cullingRegion) {
        for (int y = cullingRegion.getMinY(); y < cullingRegion.getMaxY(); y++) {
            for (int x = cullingRegion.getMinX(); x < cullingRegion.getMaxX(); x++) {
                final Position position = new Position(x, y);

                final Optional<Tile> tile = this.getTileAt(position);

                final Optional<Sprite> sprite = tile.or(() -> borderTile).map(Tile::getCurrentSprite);
                
                if (sprite.isPresent()) {
                    sprite.get().draw(context, position, getLevel().getTimer().getCurrentTick());
                }
            }
        }
    }


    /**
     * Helper method to check if a position is inside the bounds of the layer.
     * 
     * @param position The position to be checked for validity.
     * @return Return true if the position is within the bounds.
     */
    private boolean isValidPosition(Position position) {
        return position.getX() >= 0 && position.getX() < width
                && position.getY() >= 0 && position.getY() < height;
    }
}
