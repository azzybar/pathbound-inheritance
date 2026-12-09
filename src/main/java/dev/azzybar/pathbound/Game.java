// Copyright 2026 Azrael Baram (azzybar)
// SPDX-License-Identifier: Apache-2.0

package dev.azzybar.pathbound;

import dev.azzybar.pathbound.internal.BattleEncounter;
import dev.azzybar.pathbound.internal.Chest;
import dev.azzybar.pathbound.internal.Enemy;
import dev.azzybar.pathbound.internal.GameMap;
import dev.azzybar.pathbound.internal.Images;
import dev.azzybar.pathbound.internal.Player;
import dev.azzybar.pathbound.item.ItemRegistry;
import dev.azzybar.pathbound.ui.BattleViewController;
import dev.azzybar.pathbound.ui.ChestPopupController;
import dev.azzybar.pathbound.ui.GameOverController;
import dev.azzybar.pathbound.ui.Views;

import javafx.scene.Group;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;

import java.io.InputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

final class Game {
    private final Runnable onNewGame;
    private final Pane viewport;
    private final Pane overworldSet;
    private final Group world;
    private final GameMap map;
    private final Player player;
    private final ChestPopupController chestPopup;

    Game(Runnable onNewGame) throws IOException {
        // Add items
        ItemRegistry.loadAll();
        this.map = new GameMap();

        // Overarching for non-battle ui and sprites
        this.overworldSet = new StackPane();
        this.overworldSet.managedProperty().bind(this.overworldSet.visibleProperty());

        // Creates player
        Path playerPath = Config.APP_DIR.resolve("sprites", "player", "player" + Config.IMAGE_EXT);
        try (InputStream is = Files.newInputStream(playerPath)) {
            Objects.requireNonNull(is, "Image InputStream cannot be null");
            this.player = new Player(Images.load(is), 1, 14);
        }

        // Wrap player and map in group and add to overworld
        this.world = new Group(this.map.getView(), this.player.getSprite().getContainer());
        this.overworldSet.getChildren().add(this.world);

        // Adds enemies
        this.map.getEnemies().stream()
                             .map(e -> e.getSprite().getContainer())
                             .forEach(this.world.getChildren()::add);

        // Adds chests
        this.map.getChests().stream()
                            .map(Chest::getContainer)
                            .forEach(this.world.getChildren()::add);

        // Creates and adds the chest popup
        Views.View<ChestPopupController> view = Views.load(Views.CHEST_POPUP,
                                                           _ -> new ChestPopupController(player));
        this.chestPopup = view.controller();
        this.overworldSet.getChildren().add(view.root());


        // Wraps everything to be a fixed size
        this.viewport = new StackPane(this.overworldSet);
        this.viewport.setMouseTransparent(true);

        // Sets fixed viewport size
        this.viewport.setPrefSize(Config.NATIVE_WIDTH, Config.NATIVE_HEIGHT);
        this.viewport.setMinSize(Config.NATIVE_WIDTH, Config.NATIVE_HEIGHT);
        this.viewport.setMaxSize(Config.NATIVE_WIDTH, Config.NATIVE_HEIGHT);

        // Functionality for gameovers
        this.onNewGame = onNewGame;
    }

    // Handles player movement
    void handleKeyPress(KeyEvent event) {
        // Checks if player is moving or a popup is open
        if (!world.isVisible() || player.isMoving() || chestPopup.isShowing()) {
            return;
        }

        // Gets current player's position
        int x = player.getSprite().getX();
        int y = player.getSprite().getY();

        // Checks player doesn't go out of bounds
        switch(event.getCode()) {
            case UP:
            case W:
                if (y > 0) {
                    y--;
                }
                break;
            case DOWN:
            case S:
                if (y < Config.HEIGHT - 1) {
                    y++;
                }
                break;
            case LEFT:
            case A:
                if (x > 0) {
                    x--;
                }
                break;
            case RIGHT:
            case D:
                if (x < Config.WIDTH - 1) {
                    x++;
                }
                break;
            default:
                break;
        }

        // Checks if map tile blocks path
        int[][] mapData = map.getMapData();
        if (mapData[y][x] > 2) {
            return;
        }

        // Checks if space held an enemy or chest
        int targetX = x;
        int targetY = y;
        if (mapData[y][x] == 1) {
            // Goes through the enemy list and checks whether the enemy's position matches the current position. If so,
            // check if the enemy was defeated already
            map.getEnemies().stream()
                            .filter(e -> (e.getSprite().getX() == targetX && e.getSprite().getY() == targetY)
                                    && !e.wasKilled())
                            .findFirst()
                            .ifPresent(this::startBattle);
        } else if (mapData[y][x] == 2) {
            // Goes through the chests list
            map.getChests().stream()
                           .filter(c -> c.getX() == targetX && c.getY() == targetY)
                           .findFirst()
                           .ifPresent(chestPopup::show);
        } else {
            // Updates moving status and moves player
            player.setIsMoving(true);
            player.move(x, y);
        }
    }

    // Create a battle encounter and switch to it
    private void startBattle(Enemy enemy) {
        world.setVisible(false);
        try {
            // Creates the battle encounter
            BattleEncounter encounter = new BattleEncounter(player, enemy, () -> endBattle(enemy));
            viewport.getChildren()
                    .add(Views.load(Views.BATTLE_VIEW, _ -> new BattleViewController(encounter)).root());

            // Start battle
            encounter.start();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    // Automatically switches back to map only if battle won
    private void endBattle(Enemy enemy) {
        viewport.getChildren().retainAll(overworldSet);
        if (enemy.wasKilled()) {
            map.removeEnemy(enemy);
            world.setVisible(true);
            System.out.println("\u001B[36mSuccessfully switched to map\u001B[0m");
        } else {
            try {
                // Switches to the death screen animation
                Views.View<GameOverController> view = Views.load(Views.GAME_OVER, _ -> new GameOverController(player, onNewGame));
                viewport.getChildren().add(view.root());
                view.controller().play();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    // Getters
    Pane getViewport() { return viewport; }
}
