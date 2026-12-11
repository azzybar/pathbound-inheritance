// Copyright 2026 Azrael Baram (azzybar)
// SPDX-License-Identifier: Apache-2.0

package dev.azzybar.pathbound.internal;

import dev.azzybar.pathbound.item.Armor;
import dev.azzybar.pathbound.item.Equippable;
import dev.azzybar.pathbound.item.Item;
import dev.azzybar.pathbound.item.ItemRegistry;
import dev.azzybar.pathbound.item.Slot;
import dev.azzybar.pathbound.item.Usable;
import dev.azzybar.pathbound.item.Weapon;

import javafx.animation.Interpolator;
import javafx.animation.TranslateTransition;
import javafx.scene.image.Image;
import javafx.util.Duration;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.HashSet;

public class Player extends Entity {
    // Player's moving status
    private boolean moving;

    // Sets the layout for the corresponding equipment array
    private static final Slot[] EQUIP_SLOTS = {
        Slot.WEAPON,    // index 0
        Slot.HEAD,      // index 1
        Slot.BODY,      // index 2
        Slot.ARMS,      // index 3
        Slot.LEGS       // index 4
    };
    private final Equippable[] equipment = new Equippable[EQUIP_SLOTS.length];
    private final Set<Usable> inventory = new HashSet<Usable>();
    
    // Constructor
    public Player(Image image, int x, int y) {
        super("player", image, x, y);
        this.moving = false;

        // Player starts with a bandage
        this.inventory.add(ItemRegistry.get("bandage", Usable.class));
    }
    
    // For battle encounters
    @Override
    public void fight(Entity target) {
        // Get weapon's dmg or base dmg
        int dmg = getWeapon().map(w -> (int) (Math.random() * w.dmg()) + 1)
                             .orElse(5);
        System.out.println(getName() + " attacks the "
            + target.getName() + " with their "
            + getWeapon().map(Weapon::name).orElse("fists"));
        target.takeDmg(dmg);
    }
    public int useItem(Usable item) {
        // Get the restored value and remove from invetory
        int restored = (int) (Math.ceil(getMaxHp() * item.value()));
        heal(item.name(), restored);
        inventory.remove(item);
        return restored;
    }
    
    // Takes an item from a chest and assigns its type
    public void take(Item item) {
        // Null check
        if (item == null) {
            System.out.println("No item taken from chest");
            return;
        }

        // Casts item to its subclass
        switch (item) {
            case Equippable eq -> {
                equipment[findOpenSlot(eq.slot())] = eq;
                updateStats();
            }
            case Usable u -> {
                if (inventory.add(u)) {
                    System.out.println("You picked up a " + u.name());
                } else {
                    System.out.println("You're already carrying a " + u.name());
                }
            }
        }
    }
    
    // Moves player's sprite
    public void move(int x, int y) {
        // Updates new visual position for player
        sprite.updatePosition(x, y);
        
        // Creates a linear transition to move player
        TranslateTransition translate = new TranslateTransition(Duration.millis(100), sprite.getContainer());
        translate.setToX(sprite.getPixelX());
        translate.setToY(sprite.getPixelY());
        translate.setInterpolator(Interpolator.LINEAR);
        
        // Updates grid position and sets moving to false
        translate.setOnFinished(_ -> {
            sprite.setX(x);
            sprite.setY(y);
            moving = false;
        });
        translate.play();
    }

    // General method for updating player stats regardless of what actually changed
    private void updateStats() {
        // Defense Formula
        // 1 - [(1 - DR1) * (1 - DR2) * (1 - DR3) * (1 - DR4)]
        int padded = 0;
        int scale = 0;
        int chainmail = 0;
        int splinted = 0;
        int plate = 0;

        // Counts how many pieces of armor player is wearing
        int pieces = 0;

        // Creates a new defense stat
        double newDEF = 1;
        for (Armor piece : getArmor()) {
            if (piece != null) {
                // Multiples the damage modifiers passing through
                newDEF *= (1 - piece.def());
                pieces++;

                // Tracks type of armor
                switch (piece.attire().name().toLowerCase()) {
                    case "padded":
                        padded++;
                        break;
                    case "scale":
                        scale++;
                        break;
                    case "chainmail":
                        chainmail++;
                        break;
                    case "splinted":
                        splinted++;
                        break;
                    default:
                        plate++;
                        break;
                }
            }
        }

        // Checks whether full set or not
        if (pieces == 4) {
            // Gives a 2.5% defense bonus for a full set
            newDEF *= (1 - 0.025);
            System.out.println("+2.5% defense from wearing full armor");

            // Checks if user has a specific set
            if (padded == 4) {
                // 5% boost
                newDEF *= (1 - 0.05);
                System.out.println("+5% defense from wearing padded set");
            } else if (scale == 4) {
                // 10% boost
                newDEF *= (1 - 0.1);
                System.out.println("+10% defense from wearing scale set");
            } else if (chainmail == 4) {
                // 15% boost
                newDEF *= (1 - 0.15);
                System.out.println("+15% defense from wearing chainmail set");
            } else if (splinted == 4) {
                // 20% boost
                newDEF *= (1 - 0.2);
                System.out.println("+20% defense from wearing splinted set");
            } else if (plate == 4) {
                // 25% boost
                newDEF *= (1 - 0.25);
                System.out.println("+25% defense from wearing plate set");
            }
        }

        // Subtracts total damage to get total reduction
        newDEF = 1 - newDEF;

        // Speed Formula
        // 1 * (1 - SP1) * (1 - SP2) * (1 - SP3) * (1 - SP4)
        double newSPD = Arrays.stream(equipment)
                            .filter(Objects::nonNull)
                            .mapToDouble(eq -> 1.0 - eq.spd())
                            .reduce(1.0, (a,b) -> a * b);

        // Evasion Formula
        // 0.1 * (1 - EP1) * (1 - EP2) * (1 - EP3) * (1 - EP4)
        double newEVA = getArmor().stream()
                                  .mapToDouble(a -> 1.0 - a.eva())
                                  .reduce(1.0, (a, b) -> a * b);

        // Set all the stats at once
        setDEF(newDEF);
        setSPD(newSPD);
        setEVA(0.1 * newEVA);
    }

    // Helper method for finding open slots when equipping items
    private int findOpenSlot(Slot target) {
        int firstSlot = -1;
        for (int i = 0; i < EQUIP_SLOTS.length; i++) {
            if (EQUIP_SLOTS[i] == target) {
                if (equipment[i] == null) { return i; }
                if (firstSlot == -1) { firstSlot = i; }
            }
        }

        // In case no available slots were found, return the first one for overwriting
        return firstSlot;
    }
    
    // Getters
    public boolean isMoving() { return moving; }
    public Set<Usable> getInventory() { return Set.copyOf(inventory); }
    public List<Equippable> getEquipped(Slot target) {
        return Arrays.stream(equipment)
                     .filter(eq -> eq != null && eq.slot() == target)
                     .toList();
    }
    public Optional<Weapon> getWeapon() {
        return getEquipped(Slot.WEAPON).stream()
                                       .filter(Weapon.class::isInstance)
                                       .map(Weapon.class::cast)
                                       .findFirst();
    }
    public Optional<Armor> getArmor(Slot slot) {
        return getEquipped(slot).stream()
                                .filter(Armor.class::isInstance)
                                .map(Armor.class::cast)
                                .findFirst();
    }
    public List<Armor> getArmor() {
        return Arrays.stream(equipment)
                     .filter(Armor.class::isInstance)
                     .map(Armor.class::cast)
                     .toList();
    }
    
    // Setters
    public void setMoving(boolean moving) { this.moving = moving; }
}
