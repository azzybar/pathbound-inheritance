// Copyright 2026 Azrael Baram (azzybar)
// SPDX-License-Identifier: Apache-2.0

package dev.azzybar.pathbound.ui;

// JavaFX components that make up the health bar
import javafx.scene.layout.StackPane;
import javafx.scene.layout.HBox;
import javafx.scene.control.Label;
import javafx.scene.shape.Rectangle;
import javafx.geometry.Insets;
import javafx.geometry.Pos;

// Extends VBox so it can be declared in fxml files
public final class HealthBar extends HBox {
    // Determines width of health bar
    private static final double BAR_WIDTH = 7.5;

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
        this.hpDisplay.getStyleClass().add("hp-display");
        this.maxHp.setId("max-hp");
        this.currentHp.setId("current-hp");

        // Health bar
        StackPane bar = new StackPane(this.maxHp, this.currentHp, this.hpDisplay);
        StackPane.setMargin(this.hpDisplay, new Insets(0, 5, 0, 0));
        StackPane.setAlignment(this.hpDisplay, Pos.CENTER_RIGHT);
        bar.setId("health-bar");

        // Binds the height of the bar to font size
        this.maxHp.heightProperty().bind(this.hpDisplay.heightProperty());
        this.currentHp.heightProperty().bind(this.maxHp.heightProperty());

        // Additional "HP" in the front
        Label barName = new Label("HP");
        barName.getStyleClass().add("hp-display");
        barName.setId("hp-bar-name");

        // Initially set max hp value to 0
        this.maxHpValue = 0;

        // Adds all to the HBox + css tag
        getChildren().addAll(barName, bar);
        setId("hp-box");
    }

    // Initially sets up the health bar
    public void setMaxHp(int hp) {
        maxHpValue = hp;
        maxHp.setWidth(maxHpValue * BAR_WIDTH);
        update(hp);
    }

    // Called by controller to update
    public void update(int hp) {
        hpDisplay.setText(hp + "/" + maxHpValue);
        currentHp.setWidth(hp * BAR_WIDTH);
    }
}
