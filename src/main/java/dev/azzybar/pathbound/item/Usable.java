// Copyright 2026 Azrael Baram (azzybar)
// SPDX-License-Identifier: Apache-2.0

package dev.azzybar.pathbound.item;

// Handles traditional consumables with a consumable boolean as well as reusable items
public record Usable(String name, boolean consumable) implements Item {
    @Override
    public String[] getStats() { return null; }
}
