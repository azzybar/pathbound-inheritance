// Copyright 2026 Azrael Baram (azzybar)
// SPDX-License-Identifier: Apache-2.0

package dev.azzybar.pathbound;

// For getting paths and module version
import java.lang.module.ModuleDescriptor;
import java.util.Optional;

public final class Config {
    // App name and version for setting stage title
    public static final String NAME = "Pathbound: Inheritance";
    public static final String TITLE = resolveVersion().map(v -> NAME + " (v" + v + ")")
                                                       .orElse(NAME + " (dev)");

    // Fixed paths for bundled resources
    public static final String DATA_DIR = "/data/";
    public static final String FONTS_DIR = "/fonts/";
    public static final String FXML_DIR = "/fxml/";
    public static final String ICONS_DIR = "/icons/";
    public static final String IMAGES_DIR = "/images/";
    public static final String CSS_PATH = Assets.url("/css/stylesheet.css").toExternalForm();

    // Information about tile size and map dimensions
    public static final int TILE_SIZE = 32;
    public static final int WIDTH = 20;
    public static final int HEIGHT = 15;

    // Native screen resolution (640x480)
    public static final double NATIVE_WIDTH = TILE_SIZE * WIDTH;
    public static final double NATIVE_HEIGHT = TILE_SIZE * HEIGHT;

    // Default resolution at window launch (960x720)
    public static final double DEFAULT_SCALE = 1.5;
    public static final double DEFAULT_WIDTH = NATIVE_WIDTH * DEFAULT_SCALE;
    public static final double DEFAULT_HEIGHT = NATIVE_HEIGHT * DEFAULT_SCALE;

    // Prevents outside instantiation
    private Config() {}

    // Retrieves module version
    private static Optional<String> resolveVersion() {
        return Optional.ofNullable(Config.class.getModule().getDescriptor())
                       .flatMap(ModuleDescriptor::version)
                       .map(Object::toString);
    }
}
