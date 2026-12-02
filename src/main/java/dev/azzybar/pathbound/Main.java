// Copyright 2026 Azrael Baram (azzybar)
// SPDX-License-Identifier: Apache-2.0

package dev.azzybar.pathbound;
import dev.azzybar.pathbound.internal.Images;

// Required for setting up the application
import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.Group;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.Cursor;

// For dynamic window scaling via integer scaling
import javafx.beans.binding.Bindings;
import javafx.beans.binding.NumberBinding;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;

// Used for initial loading of embedded resources
import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;

public final class Main extends Application {
    // Allows for starting new games
    private Scene scene;
    private Group scaledView;
    private Pane viewport;

    @Override
    public void start(Stage stage) throws IOException {
        // Will hold the game viewport to enable scaling
        this.scaledView = new Group();
        Pane root = new StackPane(scaledView);

        // Creates scene starting at x1.5 scale (960x720)
        this.scene = new Scene(
            root,
            Config.DEFAULT_WIDTH,
            Config.DEFAULT_HEIGHT,
            Color.BLACK);
        this.scene.getStylesheets().add(Config.CSS_PATH);

        // Sets stage and title
        stage.setTitle(Config.TITLE);
        stage.setScene(this.scene);
        String iconPath = "/styles/icons/icon.png";
        try (InputStream is = Main.class.getResourceAsStream(iconPath)) {
            Objects.requireNonNull(is, "Image InputStream cannot be null");
            stage.getIcons().add(Images.load(is));
        }

        // Creates and starts game
        startNewGame();
        stage.show();

        // Run whenever stage or scene changes
        ChangeListener<Number> borderListener = getBorderListener(stage);
        stage.heightProperty().addListener(borderListener);
        this.scene.heightProperty().addListener(borderListener);
    }

    public static void main(String[] args) {
        launch(args);
    }

    // Creates a new game and switches scenes
    public void startNewGame() {
        try {
            // Creates a game instance
            Game game = new Game(this::startNewGame);
            this.viewport = game.getViewport();

            // Replaces any existing game with new one
            scaledView.getChildren().setAll(this.viewport);

            // Set event handler and hide mouse
            scene.setCursor(Cursor.NONE);
            scene.setOnKeyPressed(game::handleKeyPress);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    // Returns a change listener for the window size
    private ChangeListener<Number> getBorderListener(Stage stage) {
        // Waits to set constraints on stage size and adds bindings
        return new ChangeListener<Number>() {
            private boolean initialized = false;
            private double borderWidth;
            private double borderHeight;

            private void finalizeWindow() {
                // Ensures changes only run once
                if (initialized) { return; }
                initialized = true;

                // Prevents window from being smaller than game
                stage.setMinWidth(Config.NATIVE_WIDTH + borderWidth);
                stage.setMinHeight(Config.NATIVE_HEIGHT + borderHeight);

                // Allows window to be scaled while keeping ratio
                NumberBinding windowScale = Bindings.createDoubleBinding(() -> {
                    double scaleX = scene.getWidth() / Config.NATIVE_WIDTH;
                    double scaleY = scene.getHeight() / Config.NATIVE_HEIGHT;
                    return Math.max(1.0, Math.min(scaleX, scaleY));
                }, scene.widthProperty(), scene.heightProperty());
                viewport.scaleXProperty().bind(windowScale);
                viewport.scaleYProperty().bind(windowScale);

                // Removes the listener
                stage.heightProperty().removeListener(this);
                scene.heightProperty().removeListener(this);
            }

            @Override
            public void changed(ObservableValue<? extends Number> obs,
                                Number oldVal,
                                Number newVal) {
                // Gets difference after window decoration added
                borderWidth = stage.getWidth() - scene.getWidth();
                borderHeight = stage.getHeight() - scene.getHeight();

                // Ensure scene was actually created
                if (scene.getHeight() <= 0 || borderWidth < 0 || Double.isNaN(borderWidth)) { return; }

                if (borderHeight > 0) {
                    // Border has been loaded
                    finalizeWindow();
                } else if (borderHeight == 0) {
                    // In case of borderless windows
                    Platform.runLater(() -> {
                        if (initialized) { return; }  // If border did load
                        borderWidth = stage.getWidth() - scene.getWidth();
                        borderHeight = stage.getHeight() - scene.getHeight();
                        finalizeWindow();
                    });
                }
            }
        };
    }
}
