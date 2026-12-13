package uk.ac.swan.cs230.chip.menu;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.Scanner;

/**
 * LocalData store for LevelDescriptors.
 * 
 * @author Eri
 */
public class LevelDescriptionData extends StoredList<LevelDescription> {
    /** The amount of entries there should be in a Description. */
    private static final int DESCRIPTION_DATA_LENGTH = 4;

    /** Error message if there is an error in line. */
    private static final String LEVEL_DESCRIPTION_ERROR_FORMAT = "Error in description data '%s'";
    /**
     * The path to the list of levels.
     */
    private static final String LEVEL_LIST_PATH = "levels/Levels.tsv";
    /** Max Level to show up to. */
    private int maxLevel;


    /**
     * Constructor for LevelDescriptorData.
     * 
     * @param maxLevel The max level to load up to.
     */
    public LevelDescriptionData(final int maxLevel) {
        super(LEVEL_LIST_PATH, false);
        this.maxLevel = maxLevel;
        this.load();
    }

    @Override
    protected ArrayList<LevelDescription> deserialize(String input) {
        final Scanner scanner = new Scanner(input);
        final ArrayList<LevelDescription> descriptors = new ArrayList<>();
        int levelCount = 0;
        while (scanner.hasNextLine() && levelCount < (this.maxLevel + 1)) {
            final String line = scanner.nextLine();
            if (!line.isEmpty()) {
                final String[] splitLine = line.split("\\t");
                final LinkedList<String> stream = new LinkedList<>(Arrays.asList(splitLine));

                if (stream.size() == DESCRIPTION_DATA_LENGTH) {
                    descriptors.add(new LevelDescription(
                            stream.removeFirst(),
                            levelCount,
                            stream.removeFirst(),
                            stream.removeFirst(),
                            stream.removeFirst()));
                    levelCount += 1;
                } else {
                    System.err.println(String.format(LEVEL_DESCRIPTION_ERROR_FORMAT, line));
                }
            }
        }
        scanner.close();

        return descriptors;
    }

    @Override
    protected String serialize() {
        return "";
    }
}
