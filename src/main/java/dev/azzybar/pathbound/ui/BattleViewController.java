// Copyright 2026 Azrael Baram (azzybar)
// SPDX-License-Identifier: Apache-2.0

package dev.azzybar.pathbound.ui;

import dev.azzybar.pathbound.internal.BattleEncounter;
import dev.azzybar.pathbound.internal.Enemy;
import dev.azzybar.pathbound.internal.Images;
import dev.azzybar.pathbound.internal.Player;
import dev.azzybar.pathbound.item.Usable;
import dev.azzybar.pathbound.Config;

// To use battle-view.fxml
import javafx.beans.binding.Bindings;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public final class BattleViewController {
    // Information specific to current encounter
    private BattleEncounter encounter;

    // Battle view that goes on top of overworld
    @FXML private StackPane view;

    // Nodes that make up the view
    @FXML private ImageView enemyView;
    @FXML private Label battleText;
    @FXML private HBox itemMenu;
    @FXML private HBox actionMenu;
    @FXML private Button fight, guard, item, pray;

    // Player's health bar
    @FXML private HealthBar healthBar;

    public BattleViewController(BattleEncounter encounter) {
        this.encounter = encounter;
        encounter.setOnUIUpdate(this::updateGUI);
    }

    // Switch the usability of buttons and change the battle text
    private void updateGUI(String message, boolean disableButton) {
        // Set buttons' usability
        fight.setDisable(disableButton);
        guard.setDisable(disableButton);
        item.setDisable(disableButton);
        pray.setDisable(disableButton);

        // Update battle text
        battleText.setText(message);

        // Update player health bar
        Player player = encounter.getPlayer();
        healthBar.update(player.getHp());
    }

    // Populate item menu dynamically
    private void showItemMenu() {
        itemMenu.getChildren().clear();
        Player player = encounter.getPlayer();

        // Keeps item menu in sync with player's inventory
        for (Usable u : player.getInventory()) {
            Button btn = new Button(u.name());
            btn.getStyleClass().add("item-menu-option");
            btn.setOnAction(_ -> onUseAction(u));
            itemMenu.getChildren().add(btn);
        }
        itemMenu.setVisible(true);
        battleText.setVisible(false);
    }

    private void hideItemMenu() {
        battleText.setVisible(true);
        itemMenu.setVisible(false);
    }

    private void onUseAction(Usable item) {
        hideItemMenu();
        encounter.handleAction("item", item);
    }

    @FXML
    private void onFightAction() {
        hideItemMenu();
        encounter.handleAction("fight", null);
    }

    @FXML
    private void onGuardAction() {
        hideItemMenu();
        encounter.handleAction("guard", null);
    }

    @FXML
    private void onItemAction() {
        if (itemMenu.isVisible()) {
            hideItemMenu();
        } else {
            showItemMenu();
        }
    }

    @FXML
    private void onPrayAction() {
        hideItemMenu();
        encounter.handleAction("pray", null);
    }

    @FXML
    public void initialize() {
        System.out.println("Switching to battle scene");

        // Sets size to fit screen
        view.setPrefSize(Config.NATIVE_WIDTH, Config.NATIVE_HEIGHT);
        view.setMinSize(Config.NATIVE_WIDTH, Config.NATIVE_HEIGHT);
        view.setMaxSize(Config.NATIVE_WIDTH, Config.NATIVE_HEIGHT);

        // Adds enemy image scaled up
        Enemy enemy = encounter.getEnemy();
        Image scaledEnemy = Images.scale(enemy.getSprite().getImage(), 5);
        enemyView.setImage(scaledEnemy);
        enemyView.setFitWidth(scaledEnemy.getWidth());
        enemyView.setFitHeight(scaledEnemy.getHeight());

        // Setup player health bar
        Player player = encounter.getPlayer();
        healthBar.setMaxHp(player.getMaxHp());

        // Adjust margins/padding for some nodes
        StackPane.setMargin(enemyView, new Insets(0, 0, (Config.TILE_SIZE * 3), 0));
        VBox.setMargin(healthBar, new Insets(Config.TILE_SIZE / 2.0, 0, 0, 50));
        actionMenu.setPadding(new Insets(0, 0, Config.TILE_SIZE, 0));

        // Bind managed property to visibility property
        battleText.managedProperty().bind(battleText.visibleProperty());
        itemMenu.managedProperty().bind(itemMenu.visibleProperty());

        // Offset enemy view to keep pixels sharp
        enemyView.translateXProperty().bind(
            Bindings.createDoubleBinding(
                () -> Math.ceil(enemyView.getLayoutX()) - enemyView.getLayoutX(),
                enemyView.layoutXProperty()
            )
        );
        enemyView.translateYProperty().bind(
            Bindings.createDoubleBinding(
                () -> Math.ceil(enemyView.getLayoutY()) - enemyView.getLayoutY(),
                enemyView.layoutYProperty()
            )
        );

        battleText.setText("");
        System.out.println("\u001B[92mSuccessfully switched to battle scene\u001B[0m");
    }
}
