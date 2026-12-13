package uk.ac.swan.cs230.chip;

import java.util.Optional;

import javafx.scene.Parent;
import javafx.scene.Scene;

/**
 * AppScene is used to add Enter, Update and Exit logic to the Scene class.
 * Subclasses can implement the Abstract methods to build their components
 * and update them every tick.
 * 
 * @author Eris
 */
public abstract class AppScene extends Scene {
    /**
     * The Scene Manager if available.
     */
    private Optional<SceneManager> sceneManager;

    /**
     * Constructor for an Abstract AppScene Object.
     * 
     * @param root The main pane for the scene.
     */
    public AppScene(Parent root) {
        super(root, Main.WINDOW_WIDTH, Main.WINDOW_HEIGHT);
    }

    /**
     * Getter for Scene Manager.
     * 
     * @return The Optional Scene Manager Reference.
     */
    public Optional<SceneManager> getSceneManager() {
        return this.sceneManager;
    }

    /**
     * Sets the Scene Manager on the Scene.
     * This should never be called outside of SceneManager.
     * 
     * @param sceneManager The New Scene Manager
     * @throws NullPointerException if sceneManager is Null
     */
    public void setSceneManager(SceneManager sceneManager) {
        this.sceneManager = Optional.of(sceneManager);
    }

    /**
     * Called upon entry to the scene.
     * Implemented in the deriving Subclass.
     */
    public abstract void start();

    /**
     * Called every tick, used to update neccesary elements.
     * Implemented in the deriving Subclass.
     */
    public abstract void update();

    /**
     * Called upon exiting the scene.
     * Implemented in the deriving Subclass.
     */
    public abstract void exit();
}
