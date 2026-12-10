// Copyright 2026 Azrael Baram (azzybar)
// SPDX-License-Identifier: Apache-2.0

package dev.azzybar.pathbound.item;

import dev.azzybar.pathbound.Assets;
import dev.azzybar.pathbound.Config;

// For handling and reading files
import java.io.IOException;
import java.util.function.Function;
import java.util.List;

final class ItemLoader {
    // Paths leading to each item config file
    private static final String WEAPONS_PATH =  Config.DATA_DIR + "weapons.txt";
    private static final String ARMOR_PATH =  Config.DATA_DIR + "armor.txt";
    private static final String USABLES_PATH = Config.DATA_DIR +"usables.txt";

    // Prevents other classes from instantiating this
    private ItemLoader() {}

    // Is called by the registry to populate it
    static void loadAll() throws IOException {
        load(WEAPONS_PATH, ItemLoader::parseWeapons);
        load(ARMOR_PATH, ItemLoader::parseArmor);
        load(USABLES_PATH, ItemLoader::parseUsables);
    }

    // Loads file and calls corresponding parser
    private static void load(String path, Function<String[], List<Item>> parser) throws IOException {
        // Figuring what type of item is being loaded
        String type = path.substring(path.lastIndexOf('/') + 1, path.indexOf(".txt"));
        System.out.println("Adding " + type + " from: \u001B[36m" + path + "\u001B[0m");

        // Configs and adds each item to the item registry
        Assets.readLines(path).stream()
                                .map(line -> line.split("-"))
                                .map(parser)
                                .flatMap(List::stream)
                                .forEach(ItemRegistry::register);
        System.out.println("\u001B[92mSuccessfully added " + type + "\u001B[0m");
    }

    // Parser specifically for weapons
    private static List<Item> parseWeapons(String[] data) {
        // Sorts data
        String type = data[0];
        String name = data[1];
        int dmg = Integer.parseInt(data[2]);
        int weight = Integer.parseInt(data[3]);

        // Creates and sorts weapon into list
        double spd = (weight < 4) ? 0.1 : 0.25;
        return List.of(new Weapon(name, dmg, spd));
    }

    // Parser specifically for armor
    private static List<Item> parseArmor(String[] data) {
        // Sorts data
        Armor.Attire attire = Armor.Attire.fromString(data[0]);
        double def = Double.parseDouble(data[1]);
        double spd = Double.parseDouble(data[2]);
        int eva = Integer.parseInt(data[3]);

        // Creates armor set
        return List.of(
            new Armor(attire, Slot.HEAD, def, spd, eva),
            new Armor(attire, Slot.BODY, def, spd, eva),
            new Armor(attire, Slot.ARMS, def, spd, eva),
            new Armor(attire, Slot.LEGS, def, spd, eva)
        );
    }

    // Parser specifically for usables
    private static List<Item> parseUsables(String[] data) {
        // Sorts data
        String name = data[0];
        boolean consumable = Boolean.parseBoolean(data[1]);
        double value = Double.parseDouble(data[2]);
        String description = data[3];

        // Create usable
        return List.of(new Usable(name, consumable, value, description));
    }
}
