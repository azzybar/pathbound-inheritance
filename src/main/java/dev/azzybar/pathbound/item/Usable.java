// Copyright 2026 Azrael Baram (azzybar)
// SPDX-License-Identifier: Apache-2.0

package dev.azzybar.pathbound.item;

/*
Healing items follow Vampire's Fall conventions:
- Restores 30% of max HP: Bandages (dropped by Bandits & Skeletons)
- Restores 60% of max HP: Salve (dropped by Goblins & Ogres)
- Restores 100% of max HP: Tonic (dropped by Knights & Shades)

Healing takes up a turn during battle
Players are able to use them even when at full health
Can only hold 1 of each item
*/

// Handles traditional consumables with a consumable boolean as well as reusable items
public record Usable(String name, boolean consumable, double value, String description) implements Item {
    // value must be between 0-1.0, inclusive
    public Usable {
        if (value <= 0 || value > 1.0) {
            throw new RuntimeException();
        }
    }

    // For printing stats in the chest popup
    @Override
    public String[] getSummary() {
        String[] data = { description };
        return data;
    }

    // For printing to the console
    @Override
    public String toString() {
        return String.format("%s (consumable: %b): %s", name, consumable, description);
    }
}
