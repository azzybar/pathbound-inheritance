// Copyright 2026 Azrael Baram (azzybar)
// SPDX-License-Identifier: Apache-2.0

package dev.azzybar.pathbound.ui;
import dev.azzybar.pathbound.internal.Player;
import dev.azzybar.pathbound.internal.Chest;
import dev.azzybar.pathbound.item.Item;
import dev.azzybar.pathbound.item.Armor;
import dev.azzybar.pathbound.item.Weapon;
import dev.azzybar.pathbound.item.Slot;

// Connecting to and using chest-popup.fxml
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.layout.Pane;
import javafx.scene.layout.TilePane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.event.ActionEvent;

import java.util.Optional;

public final class ChestPopupController {
    // Gets passed the specific chest and player
    private Player player;
    private Chest chest;
    private Item item;

    // JavaFX nodes declared in the FXML file
    @FXML private HBox popup;
    @FXML private VBox foundPopup;
    @FXML private Button take, swap, close;
    private Label[] lines;

    // Only used if a player swaps
    @FXML private VBox equippedPopup;
    @FXML private Label equippedName, equippedStats;

    // Constructor to just set player
    public ChestPopupController(Player player) {
        this.player = player;
    }

    // Configures popup for specific chest
    public void show(Chest chest) {
        this.chest = chest;
        this.item = chest.getItem();

        // Keeps tracking for swapping equiment
        boolean itemConflict = false;

        // Set up popup before displaying
        lines[0].setVisible(true);
        close.setVisible(true);
        if (chest.wasOpened()) {
            System.out.println("Chest was already opened");
            lines[0].setText("You already opened this chest");
        } else {
            // Finds which subclass the item is
            if (item instanceof Armor) {
                Armor chestArmor = (Armor) item;
                Slot slot = chestArmor.slot();
                boolean isHeadOrBody = slot == Slot.HEAD || slot == Slot.BODY;

                // Displays armor's stats
                lines[0].setText((isHeadOrBody ? "You found a " : "You found ") + chestArmor.name());
                lines[1].setText(String.join("\n", chestArmor.getStats()));
                lines[1].setVisible(true);

                // Checks what the player already has
                Optional<Armor> armorOpt = player.getArmor(slot);
                if (armorOpt.isPresent()) {
                    // Setup the left popup
                    Armor currentArmor = armorOpt.get();
                    equippedName.setText((isHeadOrBody ? "You have a " : "You have ") + currentArmor.name());
                    equippedStats.setText(String.join("\n", currentArmor.getStats()));

                    // Prints to the console
                    String piece = switch (slot) {
                        case Slot.HEAD -> "head";
                        case Slot.BODY -> "torso";
                        case Slot.ARMS -> "arm";
                        case Slot.LEGS -> "leg";
                        default -> "";
                    };
                    System.out.println("Already wearing " + piece + " armor");
                    itemConflict = true;
                }
            } else {
                // Displays weapon's stats
                Weapon chestWeapon = (Weapon) item;
                lines[0].setText("You found a " + chestWeapon.name());
                lines[1].setText(String.join("\n", chestWeapon.getStats()));
                lines[1].setVisible(true);

                // Checks what the player already has
                Optional<Weapon> weaponOpt = player.getWeapon();
                if (weaponOpt.isPresent()) {
                    // Setup leftside popup
                    Weapon currentWeapon = weaponOpt.get();
                    equippedName.setText("You have a " + currentWeapon.name());
                    equippedStats.setText(String.join("\n", currentWeapon.getStats()));
                    System.out.println("Already have a weapon");
                    itemConflict = true;
                }
            }

            // Adds the appropriate button
            if (itemConflict) {
                equippedPopup.setVisible(true);
                lines[2].setText("Do you wish to switch?");
                lines[2].setVisible(true);
                swap.setVisible(true);
            } else if (!chest.wasOpened()) {
                take.setVisible(true);
            }
        }
        popup.setVisible(true);
    }

    @FXML
    private void onButtonAction(ActionEvent event) {
        // Determine which button was pressed
        Button source = (Button) event.getSource();
        if (chest != null && (source == take || source == swap)) {
            chest.open(player);
        }

        // Resets visibility and hides popup
        for (Label line : lines) {
            line.setVisible(false);
        }
        take.setVisible(false);
        swap.setVisible(false);
        close.setVisible(false);
        popup.setVisible(false);
        equippedPopup.setVisible(false);
        chest = null;
        item = null;
    }

    @FXML
    public void initialize() {
        // Bind managed property to visibility
        bindProperties(popup);

        // Gets all labels and hides them
        lines = foundPopup.getChildren().stream()
                     .filter(Label.class::isInstance)
                     .map(Label.class::cast)
                     .toArray(Label[]::new);

        for (Label line : lines) {
            line.setVisible(false);
        }
    }

    // Simple recursive helper function to binding properties
    private void bindProperties(Node node) {
        node.managedProperty().bind(node.visibleProperty());

        // If this node is specifically a pane, cast and recurse
        if (node instanceof Pane) {
            Pane pane = (Pane) node;
            pane.getChildren().forEach(this::bindProperties);
        }
    }

    // Prevents player movement when visible
    public boolean isShowing() { return popup.isVisible(); }
}
