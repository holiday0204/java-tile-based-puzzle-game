package uk.ac.swan.cs230.chip.menu;

import java.io.File;
import java.io.FileNotFoundException;
import java.net.URISyntaxException;
import java.net.URL;

import javafx.application.Platform;

/**
 * Represents a playable level selectable in the Level Selection Screen.
 * 
 * @author Eris
 */
public class LevelDescription {
    /** RegEx pattern to split on fullstop. */
    private static final String DOT_REGEX = "\\.";
    /** Extension used for highscore files. */
    private static final String HIGHSCORE_EXTENSION = ".highscore";
    /** Extension used for save files. */
    private static final String SAVE_EXTENSION = ".save";
    /** Resource path for Levels. */
    private static final String LEVELS_RESOURCE_PATH = "levels/";
    /** File Not found Exception Message. */
    private static final String NO_FILE_FOUND_EXCEPTION = "No Level found with name '%s'";
    
    /** The File Name the Level Data is stored in. */
    private final String fileName;
    /** The index of the level. */
    private final int levelNumber;
    /** The Title of the Level. */
    private final String title;
    /** The Description of the Level. */
    private final String description;
    /** The Author of the Level. */
    private final String author;

    /**
     * Constructor for a LevelDescriptor.
     * 
     * @param fileName    The File Name.
     * @param levelNumber The Level Number.
     * @param title       The Title.
     * @param description The Description.
     * @param author      The Author.
     */
    public LevelDescription(String fileName, int levelNumber, String title, String description, String author) {
        this.fileName = fileName;
        this.levelNumber = levelNumber;
        this.title = title;
        this.description = description;
        this.author = author;
    }

    /**
     * Returns an altered FileName with 'saved' as the extension.
     * 
     * @return The Save File name
     */
    public String getSaveFileName() {
        return this.fileName.split(DOT_REGEX)[0] + SAVE_EXTENSION;
    }

    /**
     * Returns an altered FileName with 'highscore' as the extension.
     * 
     * @return The Highscore File name
     */
    public String getHighScoreFileName() {
        return this.fileName.split(DOT_REGEX)[0] + HIGHSCORE_EXTENSION;
    }

    /**
     * Getter for File Name.
     * 
     * @return the File Name.
     */
    public String getFileName() {
        return this.fileName;
    }

    /**
     * Getter for the File Name.
     * 
     * @return The File Name with path.
     * @throws FileNotFoundException if the file could not be found in resources.
     */
    public File getLevelFile() throws FileNotFoundException {
        final ClassLoader loader = getClass().getClassLoader();
        final URL input = loader.getResource(LEVELS_RESOURCE_PATH + this.fileName);
        if (input == null) {
            throw new FileNotFoundException(String.format(NO_FILE_FOUND_EXCEPTION, this.fileName));
        }
        File internalFile = null;
        try {
            internalFile = new File(input.toURI());
        } catch (URISyntaxException e) {
            e.printStackTrace();
            Platform.exit();
        }
        return internalFile;
    }

    /**
     * Getter for the File Name.
     * 
     * @return The File Name with path.
     */
    public File getSaveFile() {
        return new File(StoredList.LOCAL_DATA_PATH + this.getSaveFileName());
    }

    /**
     * Createas a save level description so that a save file can be loaded.
     * @return The level description for the save file.
     */
    public LevelDescription getSaveFileDescription() {
        return new SaveLevelDescription(this.getSaveFileName(), levelNumber, title, description, author);
    }

    /**
     * Getter for the Level Number.
     * 
     * @return The level number.
     */
    public int getLevelNumber() {
        return levelNumber;
    }

    /**
     * Getter for the Title.
     * 
     * @return The Title.
     */
    public String getTitle() {
        return title;
    }

    /**
     * Getter for the Description.
     * 
     * @return The Description.
     */
    public String getDescription() {
        return description;
    }

    /**
     * Getter for the Author.
     * 
     * @return The Author.
     */
    public String getAuthor() {
        return author;
    }
}
