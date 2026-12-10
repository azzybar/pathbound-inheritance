// Copyright 2026 Azrael Baram (azzybar)
// SPDX-License-Identifier: Apache-2.0

package dev.azzybar.pathbound.internal;

// This should technically be an abstract class as it's
// meant to be a blueprint for Player and Enemy and both
// need to override the takeTurn() method.
import javafx.scene.image.Image;

public abstract class Entity {
    // Sprite + identity
    protected final String name;
    protected Sprite sprite;
    
    // Health
    private final int maxHp;
    private int hp;
    
    // Each armor piece's own values accumulates to the player's
    // Represented as percentages
    private double DEF;
    private double SPD;
    private double EVA;

    // Possible battle states
    private boolean guarding;
    
    // Constructor
    protected Entity(String name, Image image, int x, int y) {
        this.name = name;
        this.sprite = new Sprite(image, x, y);
        
        // Health
        this.maxHp = 20;
        this.hp = maxHp;
        
        // Base defense is 0 (no reduction)
        // Base speed is 1 (attacks first)
        // Base evasion is 0.15 (15% chance)
        this.DEF = 0;
        this.SPD = 1;
        this.EVA = 0.15;

        this.guarding = false;
    }

    // Possible actions when in battle
    public abstract void fight(Entity target);
    public void guard() {
        guarding = true;
        System.out.println(name + " guards themself (+20% defense)");
    }
    protected void heal(String item, int value) {
        this.hp += value;
        System.out.println(name + " used a " + item + " and restored " + value + " health");
    }

    // In response to battle attacks
    protected void takeDmg(int dmg) {
        if (dmg > 0) {
            // Determines when entity dodges
            double chance = Math.random();
            if (EVA > chance) {
                System.out.println(name + " dodged attack.");
            } else {
                int totalDmg = (int) (dmg * (1.0 - DEF));

                // If entity is guarding, reduce by 40%
                if (guarding) {
                    totalDmg = (int) (totalDmg * (1.0 - 0.4));
                }

                // Sets a minimum of 1 dmg
                totalDmg = Math.max(totalDmg, 1);
                hp -= totalDmg;

                // Checks to make sure health isn't negative
                hp = Math.max(hp, 0);

                String reducedDmgLog = "Reduced damage to " + totalDmg;
                if (guarding) {
                    reducedDmgLog += " (+20% guard defense)";
                }

                System.out.println(name + " received " + dmg + " damage");
                if (DEF != 0 || guarding) {
                    System.out.println(reducedDmgLog);
                }
                System.out.println(name + " new health: " + hp + " (-" + totalDmg + ")");
            }
            guarding = false;
        }
    }
    
    // Getters
    public String getName() { return name; }
    public Sprite getSprite() { return sprite; }
    public int getMaxHp() { return maxHp; }
    public int getHp() { return hp; }
    protected double getDEF() { return DEF; }
    protected double getSPD() { return SPD; }
    protected double getEVA() { return EVA; }
    
    // Setters
    public void resetHp() { this.hp = maxHp; }
    protected void setDEF(double DEF) { this.DEF = DEF; }
    protected void setSPD(double SPD) { this.SPD = SPD; }
    protected void setEVA(double EVA) { this.EVA = EVA; }
}
