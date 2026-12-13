package uk.ac.swan.cs230.chip.menu;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Optional;
import java.util.Scanner;

/**
 * LocalData store for HighScore's.
 * 
 * @author Eris
 */
public class ScoreData extends StoredList<Score> {
    /** Limit for how many scores are stored per Level. */
    private static final int SCORE_LIMIT = 10;
    /** RegEx pattern to split on a comma. */
    private static final String REGEX_COMMA = ",";

    /** The amount of entries there should be in a Score. */
    private static final int SCORE_DATA_LENGTH = 2;
    /** Error message if there is an error in line. */
    private static final String SCORE_ERROR_FORMAT = "Error in score data '%s'";
    /**
     * The separator between values in a score record.
     */
    private static final char VALUE_SEPARATOR = ',';
    /**
     * The separator between score records.
     */
    private static final char ENTRY_SEPARATOR = '\n';

    /**
     * Constructor for ScoreData.
     * 
     * @param file The file being stored in.
     */
    public ScoreData(String file) {
        super(StoredList.LOCAL_DATA_PATH, file, true);
    }

    @Override
    public void preSync() {
        Collections.sort(this.getStored());
        for (int i = SCORE_LIMIT; i < this.getStored().size(); i++) {
            this.getStored().removeLast();
        }
    }

    @Override
    public void add(Score element) {
        final Optional<Score> scoreOpt = this.getStored().stream()
                .filter(o -> o.getPlayer().equals(element.getPlayer()))
                .findFirst();
        if (scoreOpt.isPresent()) {
            if (scoreOpt.get().getScore() > element.getScore()) {
                this.getStored().remove(scoreOpt.get());
                super.add(element);
            }
        } else {
            super.add(element);
        }
    }

    @Override
    protected ArrayList<Score> deserialize(String input) {
        final Scanner scanner = new Scanner(input);
        final ArrayList<Score> scores = new ArrayList<>();
        while (scanner.hasNextLine()) {
            final String line = scanner.nextLine();
            if (!line.isEmpty()) {
                final String[] splitLine = line.split(REGEX_COMMA);

                if (splitLine.length == SCORE_DATA_LENGTH) {
                    final String name = splitLine[0];
                    final Integer score = Integer.parseInt(splitLine[1]);

                    scores.add(new Score(name, score));
                } else {
                    System.err.println(String.format(SCORE_ERROR_FORMAT, line));
                }
            }
        }
        scanner.close();

        return scores;
    }

    @Override
    protected String serialize() {
        final StringBuilder fileBuilder = new StringBuilder();
        for (final Score player : this.getStored()) {
            fileBuilder.append(player.getPlayer());
            fileBuilder.append(VALUE_SEPARATOR);
            fileBuilder.append(player.getScore());
            fileBuilder.append(ENTRY_SEPARATOR);
        }
        return fileBuilder.toString();
    }
}
