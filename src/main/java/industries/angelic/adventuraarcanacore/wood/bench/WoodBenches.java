package industries.angelic.adventuraarcanacore.wood.bench;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.client.gui.inventory.GuiCrafting;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ContainerWorkbench;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.ShapedRecipes;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.stats.AchievementList;
import net.minecraft.stats.StatBase;
import net.minecraft.stats.StatList;
import net.minecraft.world.World;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.ShapedOreRecipe;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLInterModComms;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import industries.angelic.adventuraarcanacore.core.PatchSwitches;
import industries.angelic.adventuraarcanacore.wood.WoodCatalog;
import industries.angelic.adventuraarcanacore.wood.WoodTab;

public final class WoodBenches {

    public static final int GUI_ID = 5;
    private static final String SKYROOT_TABLE = "aether_legacy:skyroot_workbench";
    private static final Map<Integer, BenchBlock> pages = new HashMap<>();

    private WoodBenches() {}

    /** Keep the page and metadata of every existing table even when a source mod or the recipe switch changes. */
    public static void register() {
        for (WoodCatalog.Entry wood : WoodCatalog.entries()) {
            int page = wood.index() >> 4;
            BenchBlock block = pages.get(page);
            if (block == null) {
                block = new BenchBlock();
                WoodTab.assign(block);
                String id = "wood_crafting_table_" + page;
                GameRegistry.registerBlock(block, BenchItem.class, id);
                if (PatchSwitches.enabled("visualWoodBenches")) {
                    NBTTagCompound tag = new NBTTagCompound();
                    tag.setString("block", id);
                    tag.setString("menu", BenchContainer.class.getName());
                    FMLInterModComms.sendMessage("visualworkbenchlegacy", "woodenWorkbench", tag);
                }
                pages.put(page, block);
            }
            block.woods[wood.index() & 15] = wood;
        }
    }

    /** Run after wood unification so e.g. the existing Natura redwood table still uses the chosen redwood planks. */
    @SuppressWarnings("unchecked")
    public static void install() {
        if (!PatchSwitches.enabled("woodCraftingTables")) return;
        List<IRecipe> recipes = CraftingManager.getInstance()
            .getRecipeList();
        List<IRecipe> exact = new ArrayList<>();
        for (WoodCatalog.Entry wood : WoodCatalog.entries()) {
            ItemStack plank = wood.plank();
            if (plank == null || "minecraft:planks@0".equals(wood.plankId())) continue;
            IRecipe existing = takeNativeRecipe(recipes, plank);
            ItemStack table = existing == null ? null : existing.getRecipeOutput();
            // Aether's shared Skyroot recipe covers four other species without giving them their own textures.
            boolean replaceSkyroot = table != null
                && replaceSkyroot(wood.plankId(), Item.itemRegistry.getNameForObject(table.getItem()));
            if (existing == null || replaceSkyroot) {
                BenchBlock block = pages.get(wood.index() >> 4);
                int meta = wood.index() & 15;
                table = new ItemStack(block, 1, meta);
                block.visible[meta] = true;
                block.grantsSkyrootAchievement[meta] = replaceSkyroot;
                exact.add(recipe(plank, table));
            } else {
                exact.add(existing);
            }
            // Aether and Netherlicious do not tag their tables. Keep them usable in recipes like AAC's worktable.
            WoodTab.add(wood, table);
            OreDictionary.registerOre("craftingTableWood", table);
            OreDictionary.registerOre("crafterWood", table);
        }
        // Exact 2x2 inputs win over the generic recipe. Mixed planks still produce the usual vanilla table.
        recipes.addAll(0, exact);
        FMLCommonHandler.instance()
            .bus()
            .register(new WoodBenches());
    }

    static ShapedRecipes recipe(ItemStack plank, ItemStack table) {
        return new ShapedRecipes(
            2,
            2,
            new ItemStack[] { plank.copy(), plank.copy(), plank.copy(), plank.copy() },
            table);
    }

    static boolean replaceSkyroot(String plank, String table) {
        return SKYROOT_TABLE.equals(table) && plank.startsWith("aether_legacy:")
            && !"aether_legacy:skyroot_planks@0".equals(plank);
    }

    /** Remove matching native recipes and put back only one. Never claim a generic ore list. */
    private static IRecipe takeNativeRecipe(List<IRecipe> recipes, ItemStack plank) {
        IRecipe first = null;
        for (Iterator<IRecipe> it = recipes.iterator(); it.hasNext();) {
            IRecipe recipe = it.next();
            Object[] inputs;
            if (recipe instanceof ShapedRecipes shaped) inputs = shaped.recipeItems;
            else if (recipe instanceof ShapedOreRecipe ore) inputs = ore.getInput();
            else continue;
            if (inputs == null || inputs.length != 4 || !matches(inputs, plank)) continue;
            ItemStack output = recipe.getRecipeOutput();
            if (output == null || !nativeTable(output)) continue;
            it.remove();
            if (first == null) first = recipe;
        }
        return first;
    }

    static boolean matches(Object[] inputs, ItemStack plank) {
        for (Object input : inputs) {
            if (!(input instanceof ItemStack item) || item.getItem() != plank.getItem()) return false;
            if (item.getItemDamage() != plank.getItemDamage()
                && (item.getHasSubtypes() || item.getItemDamage() != OreDictionary.WILDCARD_VALUE)) return false;
        }
        return true;
    }

    private static boolean nativeTable(ItemStack stack) {
        String id = Item.itemRegistry.getNameForObject(stack.getItem());
        return "Natura:Natura.workbench".equals(id) || "netherlicious:NetherCraftingTable".equals(id)
            || SKYROOT_TABLE.equals(id);
    }

    @SubscribeEvent
    public void crafted(PlayerEvent.ItemCraftedEvent event) {
        if (event.player.worldObj.isRemote) return;
        Block table = Block.getBlockFromItem(event.crafting.getItem());
        if (table instanceof BenchBlock || nativeTable(event.crafting))
            event.player.triggerAchievement(AchievementList.buildWorkBench);
        if (table instanceof BenchBlock block && block.grantsSkyrootAchievement[event.crafting.getItemDamage() & 15]) {
            // Aether's event handler checks the original output item. Preserve its normal prerequisite chain.
            StatBase achievement = StatList.func_151177_a("advancement.aether_legacy.skyroot_crafting");
            if (achievement != null) event.player.triggerAchievement(achievement);
        }
    }

    public static ContainerWorkbench container(EntityPlayer player, World world, int x, int y, int z) {
        Block table = world.getBlock(x, y, z);
        if (!(table instanceof BenchBlock)) return null;
        return new BenchContainer(player, world, x, y, z, table);
    }

    // Visual Workbench Legacy binds persistent inputs only to this menu.
    private static final class BenchContainer extends ContainerWorkbench {

        private final World world;
        private final Block table;
        private final int x, y, z;

        BenchContainer(EntityPlayer player, World world, int x, int y, int z, Block table) {
            super(player.inventory, world, x, y, z);
            this.world = world;
            this.table = table;
            this.x = x;
            this.y = y;
            this.z = z;
        }

        @Override
        public boolean canInteractWith(EntityPlayer user) {
            return user.worldObj == world && world.getBlock(x, y, z) == table
                && user.getDistanceSq(x + 0.5D, y + 0.5D, z + 0.5D) <= 64.0D;
        }
    }

    @SideOnly(Side.CLIENT)
    public static Object gui(EntityPlayer player, World world, int x, int y, int z) {
        return new GuiCrafting(player.inventory, world, x, y, z);
    }
}
