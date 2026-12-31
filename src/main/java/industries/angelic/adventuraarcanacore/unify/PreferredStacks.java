package industries.angelic.adventuraarcanacore.unify;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.block.BlockSlab;
import net.minecraft.block.BlockStairs;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.oredict.OreDictionary;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import industries.angelic.adventuraarcanacore.AdventuraArcanaCore;
import industries.angelic.adventuraarcanacore.compat.biomic.GeneratedBlocks;
import industries.angelic.adventuraarcanacore.core.PatchSwitches;

/** Resolve the pack's choices once. Never remap registry IDs, inventory contents or stacks carrying data. */
public final class PreferredStacks {

    private static final Map<Item, Map<Integer, ItemStack>> aliases = new IdentityHashMap<>();
    private static final List<ItemStack> hidden = new ArrayList<>();
    private static final List<ItemStack> onions = new ArrayList<>();
    private static Item sapling;

    private PreferredStacks() {}

    public static boolean enabled() {
        return PatchSwitches.enabled("preferredFood") || PatchSwitches.enabled("preferredHarvests")
            || PatchSwitches.enabled("preferredPlants")
            || PatchSwitches.enabled("preferredMaterials");
    }

    public static List<ItemStack> hidden() {
        return Collections.unmodifiableList(hidden);
    }

    static ItemStack parse(String spec) {
        int at = spec.lastIndexOf('@');
        Item item = (Item) Item.itemRegistry.getObject(spec.substring(0, at));
        return item == null ? null : new ItemStack(item, 1, Integer.parseInt(spec.substring(at + 1)));
    }

    public static void register() {
        if (!enabled()) return;
        try (BufferedReader in = new BufferedReader(
            new InputStreamReader(
                PreferredStacks.class.getResourceAsStream("/assets/adventuraarcanacore/preferred_stacks.txt"),
                StandardCharsets.UTF_8))) {
            for (String line; (line = in.readLine()) != null;) {
                if (line.isEmpty() || line.startsWith("#")) continue;
                String[] fields = line.split(" ");
                if (!PatchSwitches
                    .enabled("preferred" + Character.toUpperCase(fields[0].charAt(0)) + fields[0].substring(1)))
                    continue;
                ItemStack target = parse(fields[1]);
                if (target == null) continue;
                for (int n = 2; n < fields.length; n++) {
                    ItemStack old = parse(fields[n]);
                    if (old == null) continue;
                    aliases.computeIfAbsent(old.getItem(), ignored -> new HashMap<>())
                        .put(old.getItemDamage(), target);
                    hidden.add(old);
                    shareTags(old, target);
                    if (fields[0].equals("materials") && Loader.isModLoaded("biomic")) {
                        Block from = Block.getBlockFromItem(old.getItem());
                        Block to = Block.getBlockFromItem(target.getItem());
                        if (from == null || to == null || from == Blocks.air || to == Blocks.air) continue;
                        // Slab halves and stair facing are not encoded in their inventory stacks.
                        int mask = from instanceof BlockStairs ? 7 : from instanceof BlockSlab ? 8 : 0;
                        for (int state = 0; state <= mask; state++) {
                            if ((state & mask) == state) GeneratedBlocks
                                .register(from, old.getItemDamage() | state, to, target.getItemDamage() | state);
                        }
                    }
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read preferred stacks", e);
        }
        if (PatchSwitches.enabled("preferredHarvests")) {
            ItemStack wild = parse("saltymod:onion@0"), pam = parse("harvestcraft:onionItem@0");
            if (wild != null && pam != null) {
                onions.add(wild);
                onions.add(pam);
                shareTags(pam, wild);
                shareTags(wild, pam);
            }
            if (parse("plantmegapack:berrybushGoose@0") != null) {
                sapling = hide("harvestcraft:pamgooseberrySapling@0");
                hide("harvestcraft:pamGooseberry@0");
            }
            if (parse("plantmegapack:cropTomato@0") != null) hide("harvestcraft:pamtomatoCrop@0");
        }
        if (!aliases.isEmpty()) MinecraftForge.EVENT_BUS.register(new PreferredStacks());
    }

    private static Item hide(String spec) {
        ItemStack stack = parse(spec);
        if (stack == null) return null;
        hidden.add(stack);
        return stack.getItem();
    }

    private static void shareTags(ItemStack old, ItemStack target) {
        for (int id : OreDictionary.getOreIDs(old)) {
            String tag = OreDictionary.getOreName(id);
            if (OreDictionary.getOres(tag)
                .stream()
                .noneMatch(s -> OreDictionary.itemMatches(s, target, false)))
                OreDictionary.registerOre(tag, target.copy());
        }
    }

    @SuppressWarnings("unchecked")
    public static void finish() {
        if (hidden.isEmpty() && onions.isEmpty()) return;
        PreferredRecipes recipes = new PreferredRecipes(onions, sapling);
        recipes.crafting(
            CraftingManager.getInstance()
                .getRecipeList());
        recipes.cooking(
            FurnaceRecipes.smelting()
                .getSmeltingList());
        if (Loader.isModLoaded("harvestcraft")) recipes.harvestCraft();
        AdventuraArcanaCore.LOG
            .info("Preferred stacks: {} hidden items, {} recipe redirects", hidden.size(), recipes.changes);
    }

    public static ItemStack preferred(ItemStack stack) {
        if (stack == null || stack.hasTagCompound()) return stack;
        Map<Integer, ItemStack> byMeta = aliases.get(stack.getItem());
        if (byMeta == null) return stack;
        int meta = stack.getItemDamage();
        if (meta == OreDictionary.WILDCARD_VALUE && !stack.getItem()
            .getHasSubtypes()) meta = 0;
        ItemStack target = byMeta.get(meta);
        if (target == null) return stack;
        ItemStack result = target.copy();
        result.stackSize = stack.stackSize;
        return result;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void harvest(BlockEvent.HarvestDropsEvent event) {
        if (!event.world.isRemote) event.drops.replaceAll(PreferredStacks::preferred);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void drops(LivingDropsEvent event) {
        if (!event.entity.worldObj.isRemote) for (EntityItem drop : event.drops) replace(drop);
    }

    // Right-click harvests, fishing and mobs adding loot outside LivingDropsEvent.
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void spawned(EntityJoinWorldEvent event) {
        if (event.entity instanceof EntityItem item && !event.world.isRemote
            && item.age == 0
            && item.func_145800_j() == null) replace(item);
    }

    private static void replace(EntityItem drop) {
        ItemStack stack = drop.getEntityItem();
        ItemStack result = preferred(stack);
        if (result != stack) drop.setEntityItemStack(result);
    }
}
