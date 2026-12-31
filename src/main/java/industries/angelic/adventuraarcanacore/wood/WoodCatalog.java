package industries.angelic.adventuraarcanacore.wood;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.BlockSlab;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.ShapedRecipes;
import net.minecraft.util.StatCollector;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.ShapedOreRecipe;

import industries.angelic.adventuraarcanacore.core.PatchSwitches;

/** Shared recipe and finish descriptors. Never assign save IDs by enumerating the loaded mods. */
public final class WoodCatalog {

    private static final List<Entry> ENTRIES = load();

    private WoodCatalog() {}

    public static List<Entry> entries() {
        return ENTRIES;
    }

    private static List<Entry> load() {
        List<Entry> entries = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(
            new InputStreamReader(
                WoodCatalog.class.getResourceAsStream("/assets/adventuraarcanacore/wood_catalog.txt"),
                StandardCharsets.UTF_8))) {
            for (String line; (line = reader.readLine()) != null;) {
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] fields = line.split(" ");
                if (fields.length != 6 || Integer.parseInt(fields[0]) != entries.size())
                    throw new IllegalStateException("Invalid wood catalog entry " + line);
                entries.add(new Entry(fields));
            }
        } catch (IOException e) {
            throw new IllegalStateException("Cannot load wood catalog", e);
        }
        return Collections.unmodifiableList(entries);
    }

    /** Resolve after recipe rewriting. The generic slab recipe only identifies oak. */
    public static ItemStack slab(WoodCatalog.Entry wood) {
        ItemStack plank = wood.plank();
        if (plank == null) return null;
        if ("minecraft:planks@0".equals(wood.plankId())) return new ItemStack(Blocks.wooden_slab);
        for (Object entry : CraftingManager.getInstance()
            .getRecipeList()) {
            IRecipe recipe = (IRecipe) entry;
            Object[] input;
            if (recipe instanceof ShapedRecipes shaped) input = shaped.recipeItems;
            else if (recipe instanceof ShapedOreRecipe shaped) input = shaped.getInput();
            else continue;
            if (input == null || input.length != 3 || !samePlanks(input, plank)) continue;
            ItemStack out = recipe.getRecipeOutput();
            if (out == null || out.getItem() == null || !(Block.getBlockFromItem(out.getItem()) instanceof BlockSlab))
                continue;
            ItemStack slab = out.copy();
            slab.stackSize = 1;
            return slab;
        }
        return null;
    }

    public static boolean samePlanks(Object[] input, ItemStack plank) {
        for (Object value : input) {
            if (!(value instanceof ItemStack stack) || stack.getItem() != plank.getItem() || stack.hasTagCompound())
                return false;
            if (stack.getItemDamage() != plank.getItemDamage()
                && (stack.getItemDamage() != OreDictionary.WILDCARD_VALUE || stack.getItem()
                    .getHasSubtypes()))
                return false;
        }
        return true;
    }

    public static final class Entry {

        private final int index;
        private final String key, plank, bookcase, drawer, texture;

        private Entry(String[] fields) {
            index = Integer.parseInt(fields[0]);
            key = fields[1];
            plank = fields[2];
            bookcase = fields[3];
            drawer = fields[4];
            texture = fields[5];
        }

        public int index() {
            return index;
        }

        public String key() {
            return key;
        }

        public String plankId() {
            return plank;
        }

        public String texture() {
            return texture;
        }

        public String localizedName() {
            return StatCollector.translateToLocal("adventuraarcanacore.wood." + key);
        }

        // Resolve after preInit. The item registry may still be empty when bench pages are registered.
        public ItemStack plank() {
            return stack(plank);
        }

        public ItemStack bookcase() {
            return stack(bookcase);
        }

        public ItemStack drawer() {
            return stack(drawer);
        }

        private static ItemStack stack(String id) {
            if ("-".equals(id)) return null;
            // A transferred native recipe follows the preferred wood only when WoodFamilies rewrites it.
            if (id.startsWith("~")) {
                if (!PatchSwitches.enabled("woodFamilies")) return null;
                id = id.substring(1);
            }
            int at = id.lastIndexOf('@');
            Item item = (Item) Item.itemRegistry.getObject(id.substring(0, at));
            return item == null ? null : new ItemStack(item, 1, Integer.parseInt(id.substring(at + 1)));
        }
    }
}
