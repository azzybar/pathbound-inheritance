// Copyright 2026 Azrael Baram (azzybar)
// SPDX-License-Identifier: Apache-2.0

package dev.azzybar.pathbound.item;

// Supertype to Armor and Weapon records meant to create separation from all
// other types of items that are not equippable
public sealed interface Equippable extends Item permits Weapon, Armor {
    Slot slot();
    double spd();
}
