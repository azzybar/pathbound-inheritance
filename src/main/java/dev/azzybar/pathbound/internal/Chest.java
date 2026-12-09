// Copyright 2026 Azrael Baram (azzybar)
// SPDX-License-Identifier: Apache-2.0

package dev.azzybar.pathbound.internal;

import dev.azzybar.pathbound.item.Armor;
import dev.azzybar.pathbound.item.Item;
import dev.azzybar.pathbound.item.Weapon;
import dev.azzybar.pathbound.Config;

// For the chest image and container
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;

// Loading the image to the chest
import java.io.IOException;
import java.util.Optional;

public class Chest {
    private static final String CHEST_PATH = Config.IMAGES_DIR + "tiles/chest.png";
    
    // Container holding chest image
    private final ImageView view;
    private final Pane container;
    
    // Information regarding contents and location
    private Item item;
    private final int x;
    private final int y;
    
    // Constructor
    public Chest(Item item, int x, int y) throws IOException {
        this.item = item;

        // Load chest image
        Image image = Images.load(CHEST_PATH);
        this.view = Images.createView(image, Config.TILE_SIZE);
        this.container = new Pane(this.view);

        // Sets position of chest on map
        this.x = x;
        this.y = y;
        this.container.setTranslateX(this.x * Config.TILE_SIZE);
        this.container.setTranslateY(this.y * Config.TILE_SIZE);
    }
    
    // Returns the item to player
    public void open(Player player) {
        // Decides item's subclass
        if (item instanceof Armor) {
            // Checks if the specific piece is null
            Armor chestArmor = (Armor) item;
            Optional<Armor> currentArmor = player.getArmor(chestArmor.slot());
            if (currentArmor.isEmpty()) {
                System.out.println("Found " + chestArmor);
            } else {
                System.out.println("Replaced " + currentArmor.get() + " with " + chestArmor);
            }
            
            player.take(chestArmor);
        } else {
            // Checks if player has a sword or not
            Weapon chestWeapon = (Weapon) item;
            Optional<Weapon> currentWeapon = player.getWeapon();
            if (currentWeapon.isEmpty()) {
                System.out.println("Found " + chestWeapon);
            } else {
                System.out.println("Replaced " + currentWeapon.get() + " with " + chestWeapon);
            }
            
            player.take(chestWeapon);
        }
        
        close();
    }
    
    // Signals chest has been looted
    private void close() {
        ColorAdjust grayscale = new ColorAdjust();
        grayscale.setSaturation(-1.0);
        view.setEffect(grayscale);
        item = null;
    }
    
    // Getters
    public Pane getContainer() { return container; }
    public Optional<Item> getItem() { return Optional.ofNullable(item); }
    public int getX() { return x; }
    public int getY() { return y; }
}
