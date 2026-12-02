// Copyright 2026 Azrael Baram (azzybar)
// SPDX-License-Identifier: Apache-2.0

package dev.azzybar.pathbound.ui;

// Needed for loading fxml files
import javafx.fxml.FXMLLoader;
import javafx.util.Callback;
import javafx.scene.Parent;

// For checking the resource path
import java.io.IOException;
import java.net.URL;
import java.util.Objects;

public final class Views {
    // Holds all fxml file paths
    public static final String CHEST_POPUP = "/fxml/chest-popup.fxml";
    public static final String BATTLE_VIEW = "/fxml/battle-view.fxml";
    public static final String GAME_OVER = "/fxml/game-over.fxml";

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
        // Create the URL
        URL fxml = Views.class.getResource(path);
        Objects.requireNonNull(fxml, "FXML file url cannot be null");

        // Create a FXMLLoader
        FXMLLoader loader = new FXMLLoader(fxml);

        // Check if custom constructor is called
        if (factory != null) {
            loader.setControllerFactory(factory);
        }

        // Create a record and return it
        return new View<T>(loader.load(), loader.getController());
    }
}
