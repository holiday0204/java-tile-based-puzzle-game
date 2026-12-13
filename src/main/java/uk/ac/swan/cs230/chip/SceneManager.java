package uk.ac.swan.cs230.chip;

import java.util.Optional;

import javafx.stage.Stage;

/**
 * SceneManager holds a reference to the stage and allows manipulation
 * of the AppScene it is currently displaying.
 * 
 * @author Eris
 */
public class SceneManager {
    /** The Stage the SceneManager is controlling. */
    private Stage stage;

    /**
     * Constructor for the SceneManager Object.
     * 
     * @param stage The Stage the SceneManager will use.
     */
    public SceneManager(Stage stage) {
        this.stage = stage;
        this.stage.show();
    }

    /**
     * Loads a new Scene into the the SceneManager, calling the
     * appropriate methods.
     * 
     * @param scene The new Scene to be loaded.
     */
    public void loadScene(AppScene scene) {
        double width = Main.WINDOW_WIDTH;
        double height = Main.WINDOW_HEIGHT;

        // Get the current Scene, if it exists, call exit()
        final Optional<AppScene> currentScene = this.getScene();
        if (currentScene.isPresent()) {
            currentScene.get().exit();

            width = stage.getWidth();
            height = stage.getHeight();
        }

        // Load the new scene
        this.stage.setScene(scene);

        stage.setHeight(height);
        stage.setWidth(width);

        scene.setSceneManager(this);
        scene.start();
    }

    /**
     * Getter for an Optional Current Scene Reference.
     * 
     * @return An Optional Current Scene Reference.
     */
    public Optional<AppScene> getScene() {
        return Optional.ofNullable((AppScene) this.stage.getScene());
    }

    /**
     * Called every tick to update the Current Scene.
     */
    public void updateScene() {
        final Optional<AppScene> scene = this.getScene();
        if (scene.isPresent()) {
            scene.get().update();
        }
    }
}
