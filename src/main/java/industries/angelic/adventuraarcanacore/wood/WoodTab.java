package industries.angelic.adventuraarcanacore.wood;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import industries.angelic.adventuraarcanacore.core.PatchSwitches;
import industries.angelic.adventuraarcanacore.wood.biblio.BiblioFurniture;

/** Keep the actual outputs until the tab opens. Drawer material IDs change when Forge loads a save. */
public final class WoodTab extends CreativeTabs {

    private static WoodTab tab;
    private final Map<WoodCatalog.Entry, Map<String, ItemStack>> groups = new HashMap<>();

    private WoodTab() {
        super("aacWood");
    }

    public static void init() {
        if (FMLCommonHandler.instance()
            .getSide()
            .isClient() && PatchSwitches.enabled("woodCreativeTab")) tab = new WoodTab();
    }

    public static void assign(Block block) {
        if (tab != null) block.setCreativeTab(tab);
    }

    public static CreativeTabs or(CreativeTabs fallback) {
        return tab == null ? fallback : tab;
    }

    public static void add(WoodCatalog.Entry wood, ItemStack stack) {
        if (tab == null || stack == null || stack.getItem() == null) return;
        String key = Item.itemRegistry.getNameForObject(stack.getItem()) + "@" + stack.getItemDamage();
        tab.groups.computeIfAbsent(wood, ignored -> new LinkedHashMap<>())
            .putIfAbsent(key, stack);
    }

    /** The addons each have their own metadata order. Use the native bookcase as the BiblioWoods index. */
    public static void collectNative() {
        if (tab == null) return;
        Map<String, WoodCatalog.Entry> families = new HashMap<>();
        List<String> bop = java.util.Arrays.asList(
            "sacred_oak",
            "cherry",
            "dark_wood",
            "fir",
            "ethereal",
            "magic",
            "mangrove",
            "palm",
            "redwood",
            "willow",
            "pine",
            "hellbark",
            "jacaranda",
            "mahogany");
        for (WoodCatalog.Entry wood : WoodCatalog.entries()) {
            ItemStack plank = wood.plank();
            if (plank == null) continue;
            ItemStack book = wood.bookcase();
            if (book != null && PatchSwitches.enabled("woodFurniture")) {
                String id = Item.itemRegistry.getNameForObject(book.getItem());
                families.put(id.substring(0, id.indexOf(':')) + book.getItemDamage(), wood);
            }
            if (plank.getItem() == Item.getItemFromBlock(Blocks.planks)) {
                families.put("vanilla" + plank.getItemDamage(), wood);
                if (plank.getItemDamage() == 0) add(wood, new ItemStack(Blocks.crafting_table));
            } else if (bop.contains(wood.key())) families.put("bop" + bop.indexOf(wood.key()), wood);
        }
        for (Object obj : CraftingManager.getInstance()
            .getRecipeList()) {
            ItemStack stack = ((IRecipe) obj).getRecipeOutput();
            if (stack == null || stack.getItem() == null || stack.hasTagCompound()) continue;
            String id = Item.itemRegistry.getNameForObject(stack.getItem());
            if (id == null) continue;
            String family;
            if (id.startsWith("BiblioWoodsBoP:") || id.startsWith("BiblioWoodsNatura:")
                || id.startsWith("BiblioCraft:")
                    && BiblioFurniture.isFurniture(id.substring("BiblioCraft:".length()))) {
                family = id.substring(0, id.indexOf(':'));
            } else if (id.startsWith("antiquities:") && PatchSwitches.enabled("antiquitiesWood")
                && id.matches("antiquities:(chair|table|jar|rack|shelf)(_bop)?(_[1-5])?")) {
                    family = id.contains("_bop") ? "bop" : "vanilla";
                } else continue;
            WoodCatalog.Entry wood = families.get(family + stack.getItemDamage());
            if (wood != null) add(wood, stack);
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public Item getTabIconItem() {
        return Item.getItemFromBlock(Blocks.crafting_table);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void displayAllReleventItems(List<ItemStack> result) {
        for (WoodCatalog.Entry wood : WoodCatalog.entries()) {
            Map<String, ItemStack> group = groups.get(wood);
            if (group == null) continue;
            for (ItemStack stack : group.values()) {
                ItemStack copy = stack.copy();
                copy.stackSize = 1;
                result.add(copy);
            }
        }
    }
}
