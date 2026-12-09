// Copyright 2026 Azrael Baram (azzybar)
// SPDX-License-Identifier: Apache-2.0

package dev.azzybar.pathbound.ui;

import dev.azzybar.pathbound.Assets;
import dev.azzybar.pathbound.Config;

// Needed for loading fxml files
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.util.Callback;

// For checking the resource path
import java.io.IOException;

public final class Views {
    // Holds all fxml file paths
    public static final String CHEST_POPUP = Config.FXML_DIR + "chest-popup.fxml";
    public static final String BATTLE_VIEW = Config.FXML_DIR + "battle-view.fxml";
    public static final String GAME_OVER = Config.FXML_DIR + "game-over.fxml";

    // Stores both the loaded parent and controller
    public record View<T>(Parent root, T controller) {}

    // Prevents instances being created
    private Views() {}

    // Simplified for no-arg constructors
    public static <T> View<T> load(String path) throws IOException {
        return load(path, null);
    }

    // Main method for loading fxml files
    public static <T> View<T> load(String path, Callback<Class<?>, Object> factory) throws IOException {
        // Create a FXMLLoader
        FXMLLoader loader = new FXMLLoader(Assets.url(path));

        // Check if custom constructor is called
        if (factory != null) {
            loader.setControllerFactory(factory);
        }

        // Create a record and return it
        return new View<T>(loader.load(), loader.getController());
    }
}
