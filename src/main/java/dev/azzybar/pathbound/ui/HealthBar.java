// Copyright 2026 Azrael Baram (azzybar)
// SPDX-License-Identifier: Apache-2.0

package dev.azzybar.pathbound.ui;

// JavaFX components that make up the health bar
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.control.Label;
import javafx.scene.shape.Rectangle;

// Extends VBox so it can be declared in fxml files
public final class HealthBar extends VBox {
    // Get updated by the BattleViewController
    private final Label hpDisplay;
    private final Rectangle maxHp;
    private final Rectangle currentHp;

    // Helps when updating after setup
    private int maxHpValue;

    // No-arg constructor
    public HealthBar() {
        // Create the referenced components
        this.hpDisplay = new Label();
        this.maxHp = new Rectangle();
        this.currentHp = new Rectangle();

        // Set css tags
        this.hpDisplay.setId("hp-display");
        this.maxHp.setId("max-hp");
        this.currentHp.setId("current-hp");

        // Health bar
        StackPane bar = new StackPane(this.maxHp, this.currentHp);
        bar.setId("health-bar");

        // Binds the height of the bar to font size
        this.maxHp.heightProperty().bind(this.hpDisplay.heightProperty());
        this.currentHp.heightProperty().bind(this.maxHp.heightProperty());

        // Initially set max hp value to 0
        this.maxHpValue = 0;

        // Adds all to the VBox
        getChildren().addAll(this.hpDisplay, bar);
    }

    // Initially sets up the health bar
    public void setMaxHp(int hp) {
        maxHpValue = hp;
        hpDisplay.setText("HP (" + maxHpValue + "/" + maxHpValue + ")");
        maxHp.setWidth(maxHpValue * 5);
        currentHp.setWidth(maxHp.getWidth());
    }

    // Called by controller to update
    public void update(int hp) {
        hpDisplay.setText("HP (" + hp + "/" + maxHpValue + ")");
        currentHp.setWidth(hp * 5);
    }
}
