// Copyright 2026 Azrael Baram (azzybar)
// SPDX-License-Identifier: Apache-2.0

package dev.azzybar.pathbound.internal;

import dev.azzybar.pathbound.item.Usable;

import javafx.animation.PauseTransition;
import javafx.util.Duration;
import java.util.function.BiConsumer;
/**
 * This is mean to be an associaton class, a regular class
 * that holds information regarding the relationship between
 * two or more classes. Here it is meant to hold information
 * specific to the player and current enemy. It also acts as
 * the battle manager for handling turn order.
 */
public class BattleEncounter {
    // Functions to call on end and update
    private final Runnable onBattleEnd;
    private BiConsumer<String, Boolean> onUIUpdate;

    // Combatants for current encounter
    private final Player player;
    private final Enemy enemy;
    
    // 0 = Player's turn, 1 = Enemy's turn
    private int turnOrder;
    
    // Constructor
    public BattleEncounter(Player player, Enemy enemy, Runnable onBattleEnd) {
        this.onBattleEnd = onBattleEnd;

        // For testing and developing purposes
        System.out.println("Starting battle encounter with " + enemy.getName() + "...");
        enemy.printStats();
        
        // Determines who goes first
        this.turnOrder = (player.getSPD() >= enemy.getSPD()) ? 0 : 1;

        this.player = player;
        this.enemy = enemy;
    }
    
    public void start() {
        // Starts battle
        PauseTransition pause = new PauseTransition(Duration.seconds(1.5));
        pause.setOnFinished(_ -> {
            if (turnOrder == 0) {
                onUIUpdate.accept("Your turn.", false);
            } else {
                onUIUpdate.accept("Enemy's turn.", true);
                handleEnemyTurn();
            } 
        });
        pause.play();
    }
    
    // Handles battle action
    public void handleAction(String action, Usable item) {
        // Changes turn order
        turnOrder = 1;
        
        if (action.equals("fight")) {
            // Player takes turn
            player.fight(enemy);
            
            // Checks entities' health again
            if (player.getHp() <= 0 || enemy.getHp() <= 0) {
                end();
                return;
            }
            onUIUpdate.accept("You attack the " + enemy.getName()
                + " with your " + player.getWeapon().map(weapon -> weapon.name()).orElse("fists"), true);
        } else if (action.equals("item")) {
            int value = player.useItem(item);
            onUIUpdate.accept("You used a " + item.name() + " and restored " + value + " of your health", true);
        } else if (action.equals("guard")) {
            player.guard();
            onUIUpdate.accept("You prepare yourself for incoming damange", true);
        }
        
        double waitTime = (action.equals("fight") || action.equals("guard")) ? 1.5 : 3;
        PauseTransition pause = new PauseTransition(Duration.seconds(waitTime));
        pause.setOnFinished(e -> {
            // Switches control to enemy
            System.out.println("\u001B[36mSwitching to enemy\u001B[0m");
            onUIUpdate.accept("Enemy's turn.", true);
            handleEnemyTurn();
        });
        pause.play();
    }
    
    private void handleEnemyTurn() {
        // Checks entities' health
        if (player.getHp() <= 0 || enemy.getHp() <= 0) {
            end();
            return;
        }
        
        // Enemy takes turn (can either fight or guard)
        String enemyTurn = (enemy.getHp() < enemy.getMaxHp() / 2)
            ? (((int) (Math.random() * 10 + 1)) < 5 ? "guard" : "fight")
            : "fight";
        if (enemyTurn.equals("fight")) {
            enemy.fight(player);
            onUIUpdate.accept("The " + enemy.getName() + " lunges at you with their " + enemy.getWeapon().name(), true);
        } else {
            enemy.guard();
            onUIUpdate.accept("The " + enemy.getName() + " steels itself and waits for your attack", true);
        }
        
        // Checks entities' health again
        if (player.getHp() <= 0 || enemy.getHp() <= 0) {
            end();
            return;
        }
        
        // Adds a pause
        PauseTransition pause = new PauseTransition(Duration.seconds(1.5));
        pause.setOnFinished(event -> {
            // Switches control to player
            System.out.println("\u001B[36mSwitching to player\u001B[0m");
            turnOrder = 0;
            onUIUpdate.accept("Your turn.", false);
        });
        pause.play();
    }
    
    // Ends battle (regardless of who lost)
    private void end() {
        // Checks who died
        if (enemy.getHp() == 0) {
            // Visual for the player
            String enemyItemDrop = "You have killed the "
                + enemy.getName() + ". Within its corpse holds a "
                + enemy.getItemDrop().name() + ". "
                + ((player.getInventory().contains(enemy.getItemDrop())
                    ? "However you already possess one."
                    : "You pull it out of fresh blood."));
            onUIUpdate.accept(enemyItemDrop, false);

            // Prints to console and updates enemy
            System.out.println("Player has defeated " + enemy.getName());
            enemy.kill();
            System.out.println(enemy.getName() + " dropped: " + enemy.getItemDrop());
            player.take(enemy.getItemDrop());
            
            // Resets player's and removes enemy from map
            player.resetHp();
            
            // Switches back to map
            System.out.println("Switching back to map");
        } else {
            // Visual for the player
            onUIUpdate.accept("...", false);
        }

        // Waits a bit
        double waitTime = enemy.wasKilled() ? 3 : 2;
        PauseTransition pause = new PauseTransition(Duration.seconds(waitTime));
        pause.setOnFinished(_ -> {
            onBattleEnd.run();
        });
        pause.play();
    }

    public void setOnUIUpdate(BiConsumer<String, Boolean> onUIUpdate) {
        this.onUIUpdate = onUIUpdate;
    }

    // Getters
    // public StackPane getView() { return view; }
    public Player getPlayer() { return player; }
    public Enemy getEnemy() { return enemy; }
}
