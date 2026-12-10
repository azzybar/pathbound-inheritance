// Copyright 2026 Azrael Baram (azzybar)
// SPDX-License-Identifier: Apache-2.0

package dev.azzybar.pathbound.ui;

import dev.azzybar.pathbound.internal.Chest;
import dev.azzybar.pathbound.internal.Player;
import dev.azzybar.pathbound.item.Equippable;
import dev.azzybar.pathbound.item.Item;
import dev.azzybar.pathbound.item.Slot;
import dev.azzybar.pathbound.item.Usable;

// Connecting to and using chest-popup.fxml
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.Node;

import java.util.Arrays;

public final class ChestPopupController {
    // Gets passed the specific chest and player
    private Player player;
    private Chest chest;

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

        // Set up popup before displaying
        lines[0].setVisible(true);
        close.setVisible(true);
        if (chest.getItem().isEmpty()) {
            System.out.println("Chest was already opened");
            lines[0].setText("You already opened this chest");
            popup.setVisible(true);
            return;
        }

        // Finds which subclass the item is
        switch (chest.getItem().get()) {
            case Equippable eq -> {
                Slot slot = eq.slot();
                String article = (slot == Slot.ARMS || slot == Slot.LEGS) ? "" : "a ";

                // Display equppable's stats
                lines[0].setText("You found " + article + eq.name());
                lines[1].setText(String.join("\n", eq.getSummary()));
                lines[1].setVisible(true);

                // Checks what the player already has
                player.getEquipped(slot).stream().findFirst().ifPresentOrElse(
                    currentEq -> {
                        // Setup leftside popup
                        equippedName.setText("You have " + article + currentEq.name());
                        equippedStats.setText(String.join("\n", currentEq.getSummary()));

                        // Prints to the console
                        String label = switch (slot) {
                            case WEAPON -> "a weapon";
                            case HEAD -> "head armor";
                            case BODY -> "torso armor";
                            case ARMS -> "arm armor";
                            case LEGS -> "leg armor";
                        };
                        System.out.println("Already have/wearing " + label);

                        // Signal need to show swap button
                        equippedPopup.setVisible(true);
                        lines[2].setText("Do you wish to switch?");
                        lines[2].setVisible(true);
                        swap.setVisible(true);
                    },
                    () -> take.setVisible(true)
                );
            }
            case Usable u -> {}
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
        Arrays.stream(lines).forEach(l -> l.setVisible(false));
        take.setVisible(false);
        swap.setVisible(false);
        close.setVisible(false);
        popup.setVisible(false);
        equippedPopup.setVisible(false);
        chest = null;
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

        Arrays.stream(lines).forEach(l -> l.setVisible(false));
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
