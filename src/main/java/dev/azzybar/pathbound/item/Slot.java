// Copyright 2026 Azrael Baram (azzybar)
// SPDX-License-Identifier: Apache-2.0

package dev.azzybar.pathbound.item;

import java.util.List;

// Potential slot types (not the actual layout for the player's inventory
public enum Slot {
    WEAPON,
    HEAD,
    BODY,
    ARMS,
    LEGS;

    // When distributing equippables, first need to guarantee a full set which requires having only enums
    // related to the armor class
    private static final List<Slot> ARMOR_SLOTS = List.of(HEAD, BODY, ARMS, LEGS);

    public static List<Slot> armorSlots() {
        return ARMOR_SLOTS;
    }
}
