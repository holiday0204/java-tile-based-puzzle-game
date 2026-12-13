package uk.ac.swan.cs230.chip.menu;

import java.io.File;

/**
 * Level Description used for save files.
 */
public class SaveLevelDescription extends LevelDescription {

    /**
     * Constructor for a saved level desription.
     * @param fileName The file name.
     * @param levelNumber The level number.
     * @param title The title.
     * @param description The description.
     * @param author The author.
     */
    public SaveLevelDescription(String fileName, int levelNumber, String title, String description, String author) {
        super(fileName, levelNumber, title, description, author);
    }

    /**
     * Getter for the File Name.
     * 
     * @return The File Name with path.
     */
    public File getLevelFile() {
        return this.getSaveFile();
    }
}
