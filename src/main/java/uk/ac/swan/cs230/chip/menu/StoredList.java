package uk.ac.swan.cs230.chip.menu;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Optional;
import java.util.Scanner;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * Represents a file stored at a path storing a list of data.
 * Deriving classes implement their own load and sync methods.
 * 
 * @param <T> The type to be stored.
 * @author Eris
 */
public abstract class StoredList<T> {
    /** Default local data path. */
    public static final String LOCAL_DATA_PATH = "./LocalData/";
    /** Soft Error Message if trying to sync when it is disabled. */
    private static final String FILE_SYNC_ERROR_MESSAGE = "File not synced, syncOnWrite Disabled";
    /** Error message for when IO is unavailable. */
    private static final String IO_ACCESS_ERROR = "Could not access IO, exiting...";
    /** RegEx to match remaining characters. */
    private static final String BEGINNING_REGEX = "\\A";
    /** Path without the file. */
    private final File path;
    /** Path with the file. */
    private final File file;
    /** The stored Data of generic type T. */
    private ArrayList<T> stored;
    /** Flag to sync when elements added or removed. */
    private final boolean syncOnWrite;

    /**
     * Constructor for StoredList with a specified local path.
     * 
     * @param path        Path to folder the file is stored in.
     * @param file        The file stored at the path.
     * @param syncOnWrite Sync on write flag
     */
    public StoredList(String path, String file, boolean syncOnWrite) {
        this.path = new File(path);
        this.file = new File(path + file);
        this.syncOnWrite = syncOnWrite;
        this.load();
    }

    /**
     * Constructor for StoredList for an internal resource.
     * 
     * @param file        The internal resource.
     * @param syncOnWrite Sync on write flag
     */
    public StoredList(String file, boolean syncOnWrite) {
        final ClassLoader loader = getClass().getClassLoader();
        final URL input = loader.getResource(file);
        File internalFile = null;
        try {
            internalFile = new File(input.toURI());
        } catch (URISyntaxException e) {
            e.printStackTrace();
            Platform.exit();
        }

        this.path = internalFile;
        this.file = internalFile;
        this.syncOnWrite = syncOnWrite;
        this.load();
    }

    /**
     * Creates an empty file at the specified path if it does not exist.
     * 
     * @return A file object pointing to the file.
     */
    public File touch() {
        path.mkdirs();

        if (!this.file.exists()) {
            try {
                this.file.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
                System.err.println(IO_ACCESS_ERROR);
                Platform.exit();
            }
        }
        return this.file;
    }

    /**
     * Getter for an ObservableList on the stored data.
     * 
     * @return An observable list on the stored data.
     */
    public ObservableList<T> getObservableList() {
        return FXCollections.observableList(this.stored);
    }

    /**
     * Getter for the stored List.
     * 
     * @return The Stored List.
     */
    public ArrayList<T> getStored() {
        return this.stored;
    }

    /**
     * Get the element at the index from the stored data.
     * 
     * @param i The index.
     * @return The element if it exists.
     */
    public Optional<T> getAt(int i) {
        if (i < 0 && i < this.stored.size()) {
            return Optional.empty();
        } else {
            return Optional.of(this.stored.get(i));
        }
    }

    /**
     * Add new element to the stored data.
     * 
     * @param element The element to be added.
     */
    public void add(T element) {
        this.stored.add(element);
        if (syncOnWrite) {
            this.sync();
        }
    }

    /**
     * Remove the element from the stored data.
     * 
     * @param element The element to be removed.
     */
    public void remove(T element) {
        this.stored.remove(element);
        if (syncOnWrite) {
            this.sync();
        }
    }

    /**
     * Loads the data from the file by called deserialize on the
     * deriving class. Overwrites the data of the list in Memory.
     */
    public void load() {
        final File file = this.touch();
        Scanner scanner = null;
        try {
            scanner = new Scanner(file);
        } catch (FileNotFoundException e) {
            e.printStackTrace();
            System.err.println(IO_ACCESS_ERROR);
            Platform.exit();
        }

        scanner.useDelimiter(BEGINNING_REGEX);
        if (scanner.hasNext()) {
            this.stored = this.deserialize(scanner.next());
        } else {
            this.stored = new ArrayList<>();
        }
    }

    /**
     * Stores the data in memory to the file by calling serialize
     * on the deriving class. Overwrites the file.
     */
    public void sync() {
        if (!this.syncOnWrite) {
            System.out.println(FILE_SYNC_ERROR_MESSAGE);
            return;
        }
        this.preSync();
        final File file = this.touch();
        final String out = this.serialize();
        try (FileWriter fileWriter = new FileWriter(file)) {
            fileWriter.write(out);
        } catch (final IOException e) {
            e.printStackTrace();
            System.err.println(IO_ACCESS_ERROR);
            Platform.exit();
        }
    }

    /**
     * Called before the data is synced to the file. Can be used to
     * perform actions on the data prior to write.
     */
    protected void preSync() {
    }

    /**
     * Deserialize the input file into an ArrayList of T.
     * Implemented in the deriving class.
     * 
     * @param input The file as a string.
     * @return The List of data loaded from the file.
     */
    protected abstract ArrayList<T> deserialize(String input);

    /**
     * Serialize the stored data into into a string format.
     * Implemented in the deriving class.
     * 
     * @return The string to be written to the file.
     */
    protected abstract String serialize();
}
