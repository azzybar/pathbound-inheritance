// Copyright 2026 Azrael Baram (azzybar)
// SPDX-License-Identifier: Apache-2.0

package dev.azzybar.pathbound.item;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public final class ItemRegistry {
    private static List<Item> items = new ArrayList<Item>();

    // Prevents other classes from instantiating this
    private ItemRegistry() {}

    // Searches and returns an item matching name and class type
    public static <T extends Item> T get(String name, Class<T> type) {
        return items.stream()
                    .filter(type::isInstance)
                    .map(type::cast)
                    .filter(item -> item.name().equalsIgnoreCase(name))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException());
    }

    // Returns all the list of items
    public static List<Item> getAll() { return List.copyOf(items); }

    // Returns all equippables (weapons, armor)
    public static List<Equippable> getAllEquippable() {
        return items.stream()
                    .filter(Equippable.class::isInstance)
                    .map(Equippable.class::cast)
                    .toList();
    }

    // Returns all items of a specfic subtype
    public static <T extends Item> List<T> getAllOfType(Class<T> type) {
        return items.stream()
                    .filter(type::isInstance)
                    .map(type::cast)
                    .toList();
    }

    // Calls the same method in ItemLoader
    public static void loadAll() throws IOException {
        ItemLoader.loadAll();
    }

    // Adds item to list if not already added
    static void register(Item item) {
        if (!items.contains(item)) {
            items.add(item);
        }
    }
}
