// Copyright 2026 Azrael Baram (azzybar)
// SPDX-License-Identifier: Apache-2.0

package dev.azzybar.pathbound.item;

/*
Armor Guide:
    Piece:
    - Head = 10% DEF increasee
    - Torso = 15% DEF increase
    - Arms = 10% SPD decrease
    - Legs = 15% EVA decrease
    Weight:
    - Light = 10% initiative delay
    - Medium = 15% initiative delay
    - Heavy = 20% initiative delay

ARMOR
"padded" - 11 AC, 8lb, light
"scale" - 14 AC, 45lb, medium
"chainmail" - 16 AC, 55lb, heavy
"splinted" - 17 AC, 60lb, heavy
"plate" - 18 AC, 65lb, heavy

FORMULA
- DEF: AC
- SPD: Weight
- EVA: sqrt(Weight) / 100

0, (AC * 1.1), SPD, (Math.sqrt(EVA) / 100)),
1, (AC * 1.15), SPD, (Math.sqrt(EVA) / 100)),
2, AC, (SPD * 1.1), (Math.sqrt(EVA) / 100)),
3, AC, SPD, (Math.sqrt(EVA) / 100) * 1.15)
*/

/**
 * Stats regarding are immutable for simplicity
 * Represented as percentages
 *
 * DEF is positive, higher value = higher damage reduction
 * SPD is negative, higher value = lower initiative score
 * EVA is negative, higher value = lower dodge chance
 */

public record Armor(Attire attire, Slot slot, double def, double spd, double eva) implements Equippable {
    // Possible armor sets
    public enum Attire {
        PADDED, SCALE, CHAINMAIL, SPLINTED, PLATE;

        // Helper function when parsing file
        public static Attire fromString(String value) {
            return valueOf(value.trim().toUpperCase());
        }
    }

    // Canonical constructor
    public Armor(Attire attire, Slot slot, double def, double spd, double eva) {
        // Prevent non-armor slots from being assigned
        if (slot == Slot.WEAPON) {
            throw new RuntimeException();
        }

        this.attire = attire;
        this.slot = slot;

        this.def = switch (slot) {
            case HEAD -> def * 1.1;
            case BODY -> def * 1.15;
            case ARMS, LEGS -> def;
            default -> 0;
        };

        this.spd = switch (slot) {
            case ARMS -> spd * 1.1;
            case HEAD, BODY, LEGS -> spd;
            default -> 0;
        };

        this.eva = switch (slot) {
            case LEGS -> (Math.sqrt(eva) / 100) * 1.15;
            case HEAD, BODY, ARMS -> Math.sqrt(eva) / 100;
            default -> 0;
        };
    }

    // Returns the attire this piece if part of
    @Override
    public String name() {
        String piece = switch (slot) {
            case HEAD -> switch (attire) {
                case PADDED, SCALE -> "helmet";
                case CHAINMAIL -> "coif";
                case SPLINTED, PLATE -> "sallet";
            };
            case BODY -> switch (attire) {
                case PADDED -> "gambeson";
                case SCALE -> "brigandine";
                case CHAINMAIL -> "hauberk";
                case SPLINTED, PLATE -> "cuirass";
            };
            case ARMS -> switch (attire) {
                case PADDED -> "bracers";
                case SCALE -> "pauldrons";
                case CHAINMAIL, PLATE -> "gauntlets";
                case SPLINTED -> "vambraces";
            };
            case LEGS -> switch (attire) {
                case PADDED -> "trousers";
                case SCALE -> "sabatons";
                case CHAINMAIL -> "chausses";
                case SPLINTED, PLATE -> "greaves";
            };
            default -> "";
        };
        return attire.name().toLowerCase() + " " + piece;
    }

    // For printing stats in the chest popup
    @Override
    public String[] getSummary() {
        String[] stats = new String[3];
        stats[0] = String.format("DEF: +%.1f%%", (def * 100));
        stats[1] = String.format("SPD: -%.1f%%", (spd * 100));
        stats[2] = String.format("EVA: -%.1f%%", (eva * 100));
        return stats;
    }

    // For printing to the console
    @Override
    public String toString() {
        return name();
    }
}
