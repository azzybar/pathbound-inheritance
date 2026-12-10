// Copyright 2026 Azrael Baram (azzybar)
// SPDX-License-Identifier: Apache-2.0

package dev.azzybar.pathbound.internal;

import dev.azzybar.pathbound.item.Usable;
import dev.azzybar.pathbound.item.Weapon;

import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.Image;
public class Enemy extends Entity {
    // Holds name (type), weapon, drop item, and defeat status
    private final String name;
    private Weapon weapon;
    private Usable itemDrop;
    private boolean wasKilled;
    
    // Constructor
    public Enemy(Image image, String name, Weapon weapon, Usable itemDrop, int x, int y) {
        super(image, x, y);
        this.name = name;
        this.weapon = weapon;
        this.itemDrop = itemDrop;
        
        // Randomizes stats (with upper and lower limits)
        double DEF = Math.max(Math.random() * 0.55, 0.1);
        double SPD = Math.max(Math.random() * 0.85, 0.2);
        double EVA = Math.max(Math.random() * 0.35, 0.1);
        
        // Overrides default stats
        setDEF(DEF);
        setSPD(SPD);
        setEVA(EVA);

        this.wasKilled = false;
    }
    
    // For battle encounters
    public int takeTurn() {
        // Damage is a number from 1 to DMG
        int maxDMG = weapon.dmg();
        int dmg = (int) (Math.random() * maxDMG) + 1;
        return dmg;
    }
    
    // Grays image and sets wasKilled to true
    public void kill() {
        ColorAdjust grayscale = new ColorAdjust();
        grayscale.setSaturation(-1.0);
        getSprite().getView().setEffect(grayscale);
        wasKilled = true;
    }
    
    // To the console during battles
    public void printStats() {
        System.out.println("Weapon: " + weapon);
        System.out.printf("DEF: %.1f%%\n", (getDEF() * 100));
        System.out.printf("SPD: %.1f%%\n", (getSPD() * 100));
        System.out.printf("EVA: %.1f%%\n", (getEVA() * 100));
    }
    
    // Getters
    public String getName() { return name; }
    public Usable getItemDrop() { return itemDrop; }
    public boolean wasKilled() { return wasKilled; }
}
