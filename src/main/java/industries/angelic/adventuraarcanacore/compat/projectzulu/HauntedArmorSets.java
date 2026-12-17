package industries.angelic.adventuraarcanacore.compat.projectzulu;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import industries.angelic.adventuraarcanacore.AdventuraArcanaCore;
import industries.angelic.adventuraarcanacore.Config;

/**
 * The suits Project Zulu's haunted armor may wear, from hauntedArmorSets, by dimension. A suit names a weapon or a
 * few to choose from, then the helmet, chestplate, leggings and boots; a suit with an item no mod registered is left
 * out, so a suit from a missing mod never shows up.
 */
public final class HauntedArmorSets {

    private static Map<Integer, List<Suit>> byDimension;

    private HauntedArmorSets() {}

    /**
     * Equipment for a haunted armor in this dimension, as the held item then helmet to boots (the equipment slots 0 to
     * 4), or null to leave it Project Zulu's own iron or gold.
     */
    public static ItemStack[] pick(int dimension, Random random) {
        List<Suit> suits = suits().get(dimension);
        if (suits == null || suits.isEmpty()) return null;
        Suit suit = suits.get(random.nextInt(suits.size()));
        ItemStack[] equipment = new ItemStack[5];
        equipment[0] = new ItemStack(suit.weapons[random.nextInt(suit.weapons.length)]);
        for (int slot = 0; slot < 4; slot++) equipment[slot + 1] = new ItemStack(suit.armor[slot]);
        return equipment;
    }

    private static Map<Integer, List<Suit>> suits() {
        if (byDimension == null) {
            Map<Integer, List<Suit>> map = new HashMap<>();
            for (String line : Config.hauntedArmorSets) {
                Suit suit = parse(line);
                if (suit == null) continue;
                for (int dimension : suit.dimensions) map.computeIfAbsent(dimension, d -> new ArrayList<>())
                    .add(suit);
            }
            byDimension = map;
        }
        return byDimension;
    }

    /** DIMENSIONS;WEAPONS;HELMET,CHESTPLATE,LEGGINGS,BOOTS, with comma-separated dimension IDs and weapons. */
    private static Suit parse(String line) {
        String[] parts = line.split(";");
        if (parts.length != 3) {
            AdventuraArcanaCore.LOG.warn("Skipping haunted armor set '{}': expected DIMENSIONS;WEAPONS;ARMOR", line);
            return null;
        }
        String[] dimensionNames = parts[0].split(",");
        int[] dimensions = new int[dimensionNames.length];
        try {
            for (int i = 0; i < dimensions.length; i++) dimensions[i] = Integer.parseInt(dimensionNames[i].trim());
        } catch (NumberFormatException e) {
            AdventuraArcanaCore.LOG.warn("Skipping haunted armor set '{}': bad dimension ID", line);
            return null;
        }
        Item[] weapons = items(parts[1]);
        Item[] armor = items(parts[2]);
        if (weapons == null || armor == null) return null;
        if (armor.length != 4) {
            AdventuraArcanaCore.LOG.warn("Skipping haunted armor set '{}': it needs four armor pieces", line);
            return null;
        }
        return new Suit(dimensions, weapons, armor);
    }

    /** The items named, or null if any isn't registered (its mod is missing). */
    private static Item[] items(String names) {
        String[] split = names.split(",");
        Item[] items = new Item[split.length];
        for (int i = 0; i < split.length; i++) {
            items[i] = (Item) Item.itemRegistry.getObject(split[i].trim());
            if (items[i] == null) return null;
        }
        return items;
    }

    private static final class Suit {

        final int[] dimensions;
        final Item[] weapons, armor;

        Suit(int[] dimensions, Item[] weapons, Item[] armor) {
            this.dimensions = dimensions;
            this.weapons = weapons;
            this.armor = armor;
        }
    }
}
