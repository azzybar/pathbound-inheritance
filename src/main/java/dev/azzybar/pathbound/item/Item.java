// Copyright 2026 Azrael Baram (azzybar)
// SPDX-License-Identifier: Apache-2.0

package dev.azzybar.pathbound.item;

// Supertype to both equippable (weapon, armor) and usable (consumables, etc)
// items
public sealed interface Item permits Equippable, Usable {
    String name();
    String[] getStats();  // change to getSummary
}
