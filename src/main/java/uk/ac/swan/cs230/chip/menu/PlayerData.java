package uk.ac.swan.cs230.chip.menu;

import java.util.ArrayList;
import java.util.Optional;
import java.util.Scanner;

/**
 * LocalData store for the Player Data.
 * 
 * @author Eris
 */
public class PlayerData extends StoredList<Player> {

    /** The File the Players Data is stored in. */
    private static final String FILE = "Players.csv";

    /** RegEx pattern to split on a comma. */
    private static final String COMMA_REGEX = ",";

    /** The amount of entries there should be in a Player. */
    private static final int PLAYER_DATA_LENGTH = 2;

    /** Error message if there is an error in line. */
    private static final String PLAYER_ERROR_FORMAT = "Error in player data '%s'";
    /**
     * The separator between values in a player record.
     */
    private static final char VALUE_SEPARATOR = ',';
    /**
     * The separator between player records.
     */
    private static final char ENTRY_SEPARATOR = '\n';

    /**
     * Constructor for PlayersData.
     */
    public PlayerData() {
        super(StoredList.LOCAL_DATA_PATH, FILE, true);
    }

    @Override
    public ArrayList<Player> deserialize(String input) {
        final Scanner scanner = new Scanner(input);
        final ArrayList<Player> players = new ArrayList<>();
        while (scanner.hasNextLine()) {
            final String line = scanner.nextLine();
            if (!line.isEmpty()) {
                final String[] splitLine = line.split(COMMA_REGEX);

                if (splitLine.length == PLAYER_DATA_LENGTH) {
                    final String name = splitLine[0];
                    final Integer maxLevel = Integer.parseInt(splitLine[1]);

                    players.add(new Player(name, maxLevel));
                } else {
                    System.err.println(String.format(PLAYER_ERROR_FORMAT, line));
                }
            }
        }
        scanner.close();

        return players;
    }

    /**
     * Creates a new player if the name is not used already.
     * 
     * @param name The players name.
     * @return True if created, false if not.
     */
    public boolean createNewPlayer(String name) {
        if (this.findPlayer(name).isEmpty()) {
            this.add(new Player(name, 0));
            return true;
        }
        return false;
    }

    /**
     * Deletes the player with the name if they exist.
     * 
     * @param name The players name.
     */
    public void deletePlayer(String name) {
        final Optional<Player> playerOpt = this.findPlayer(name);
        playerOpt.ifPresent(p -> {
            this.remove(p);
        });
    }

    /**
     * Search for the player by name.
     * 
     * @param name The player name.
     * @return The player if it exists.
     */
    public Optional<Player> findPlayer(String name) {
        return this.getStored().stream().filter(o -> o.getName().equals(name)).findFirst();
    }

    @Override
    protected String serialize() {
        final StringBuilder fileBuilder = new StringBuilder();
        for (final Player player : this.getStored()) {
            fileBuilder.append(player.getName());
            fileBuilder.append(VALUE_SEPARATOR);
            fileBuilder.append(player.getMaxLevel());
            fileBuilder.append(ENTRY_SEPARATOR);
        }

        return fileBuilder.toString();
    }
}
