// Copyright 2026 Azrael Baram (azzybar)
// SPDX-License-Identifier: Apache-2.0

package dev.azzybar.pathbound.internal;

import dev.azzybar.pathbound.item.Usable;
import dev.azzybar.pathbound.item.Weapon;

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
    // # of times player must use PRAY in a row for it to work
    private static final int REQUIRED_PIETY = 3;
    private int piety;

    // Functions to call on end and update
    private final Runnable onBattleEnd;
    private BiConsumer<String, Boolean> onUIUpdate;

    // Combatants for current encounter
    private final Player player;
    private final Enemy enemy;
    
    // 0 = Player's turn, 1 = Enemy's turn
    private int turnOrder;

    // For displaying action results
    private String actionResult;
    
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
        this.piety = 0;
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
        
        double waitTime;
        switch (action) {
            case "fight" -> {
                // Reset piety
                if (piety > 0) {
                    piety = 0;
                System.out.println("Player's piety has been reset");
                }

                // Player takes turn
                player.fight(enemy);

                // Checks entities' health again
                if (player.getHp() <= 0 || enemy.getHp() <= 0) {
                    end();
                    return;
                }

                // Sets things for transitioning
                waitTime = 1.5;
                actionResult = "You attack the "
                    + enemy.getName() + " with your "
                    + player.getWeapon().map(Weapon::name).orElse("fists")
                    + '.';
            }
            case "item" -> {
                int value = player.useItem(item);

                // Sets things for transitioning
                waitTime = 1.5;
                actionResult = "You used a " + item.name() + " and restored " + value + " of your health.";
            }
            case "guard" -> {
                player.guard();

                // Sets things for transitioning
                waitTime = 3;
                actionResult = "You prepare yourself for incoming damange.";
            }
            case "pray" -> {
                // UI text changes depending on amount of piety
                piety++;
                System.out.println("Player's current piety: " + piety);

                // Sets things for transitioning
                waitTime = 3.5;
                actionResult = switch (piety) {
                    case 1 -> "You trace the sign of the cross against your body and silently plea for mercy. But no one answers.";
                    case 2 -> "You lips quiver as you recite an Ave Maria, hoping to receive some grace. Yet you still stand, mortal and weak.";
                    case REQUIRED_PIETY -> "Loudly, you say a Pater Noster\u2014your cry for salvation has been answered!";
                    default -> "";
                };
            }
            default -> throw new RuntimeException();
        }
        onUIUpdate.accept(actionResult, true);
        
        PauseTransition pause = new PauseTransition(Duration.seconds(waitTime));
        pause.setOnFinished(_ -> {
            // Check if the enemy was defeated through prayers
            if (piety == REQUIRED_PIETY) {
                end();
                return;
            } else {
                // Switches control to enemy
                System.out.println("\u001B[36mSwitching to enemy\u001B[0m");
                onUIUpdate.accept("Enemy's turn.", true);
                handleEnemyTurn();
            }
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
            actionResult = "The " + enemy.getName() + " lunges at you with their " + enemy.getWeapon().name() + '.';
        } else {
            enemy.guard();
            actionResult = "The " + enemy.getName() + " steels itself and waits for your attack.";
        }
        onUIUpdate.accept(actionResult, true);
        
        // Checks entities' health again
        if (player.getHp() <= 0 || enemy.getHp() <= 0) {
            end();
            return;
        }
        
        // Adds a pause
        PauseTransition pause = new PauseTransition(Duration.seconds(1.5));
        pause.setOnFinished(_ -> {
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
        if (enemy.getHp() == 0 || piety == REQUIRED_PIETY) {
            // Visual for the player (changes depending on how the player defeated the enemy)
            boolean hasItem = player.getInventory().contains(enemy.getItemDrop());
            String enemyItemDrop = enemy.getItemDrop().name();
            String enemyDefeatText;
            if (piety == 3) {
                enemyDefeatText = "The " + enemy.getName()
                    + " flees into the darkness. Dropping to the ground, you spot a " + enemyItemDrop
                    + ". " + (hasItem ? "However you already possess one." : "You pick it up.");
            } else {
                enemyDefeatText = "You have killed the "
                    + enemy.getName() + ". Within its corpse holds a " + enemyItemDrop + ". "
                    + (hasItem ? "However you already possess one." : "You pull it out of fresh blood.");
            }
            onUIUpdate.accept(enemyDefeatText, false);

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
        pause.setOnFinished(_ -> onBattleEnd.run());
        pause.play();
    }

    public void setOnUIUpdate(BiConsumer<String, Boolean> onUIUpdate) { this.onUIUpdate = onUIUpdate; }

    // Getters
    public Player getPlayer() { return player; }
    public Enemy getEnemy() { return enemy; }
}
