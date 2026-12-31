package industries.angelic.adventuraarcanacore.wood.biblio;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraft.init.Blocks;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.ShapedRecipes;
import net.minecraft.item.crafting.ShapelessRecipes;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.ShapedOreRecipe;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import industries.angelic.adventuraarcanacore.AdventuraArcanaCore;
import industries.angelic.adventuraarcanacore.wood.WoodCatalog;
import industries.angelic.adventuraarcanacore.wood.WoodTab;

/** Use the same finish as the Furniture Paneler. No extra block IDs, model sheets or saved display names. */
public final class BiblioFurniture {

    private static final String TEXTURE = "renderTexture";
    private static final int FRAMED = 6;
    private final Set<Item> furniture = new HashSet<>();
    private final Map<String, WoodCatalog.Entry> finishes = new HashMap<>();

    private BiblioFurniture() {}

    @SuppressWarnings("unchecked")
    public static void install() {
        Item paneler = GameRegistry.findItem("BiblioCraft", "BiblioPaneler");
        if (paneler == null) return;
        BiblioFurniture biblio = new BiblioFurniture();
        List<IRecipe> recipes = CraftingManager.getInstance()
            .getRecipeList();
        List<IRecipe> templates = new ArrayList<>();
        // Only products with an enabled framed recipe. Metadata 6 also means e.g. a yellow typewriter.
        for (IRecipe recipe : recipes) {
            ItemStack out = recipe.getRecipeOutput();
            if (out == null || out.getItem() == null || out.hasTagCompound()) continue;
            String id = Item.itemRegistry.getNameForObject(out.getItem());
            if (id == null || !id.startsWith("BiblioCraft:") || !isFurniture(id.substring("BiblioCraft:".length())))
                continue;
            if (out.getItemDamage() == FRAMED) biblio.furniture.add(out.getItem());
            if (out.getItemDamage() == 0 && ingredients(recipe) != null) templates.add(recipe);
        }

        List<IRecipe> additions = new ArrayList<>();
        for (WoodCatalog.Entry wood : WoodCatalog.entries()) {
            ItemStack plank = wood.plank();
            if (plank == null) continue;
            ItemStack bookcase = wood.bookcase();
            if (bookcase != null && plank.getItem() == Item.getItemFromBlock(Blocks.planks)) continue;
            biblio.finishes.put(wood.texture(), wood);
            ItemStack slab = WoodCatalog.slab(wood);
            for (IRecipe template : templates) {
                // BiblioWoods supplies all the pieces except the paneler.
                if (bookcase != null && template.getRecipeOutput()
                    .getItem() != paneler) continue;
                IRecipe recipe = finish(template, plank, slab, wood.texture(), biblio.furniture);
                if (recipe != null) {
                    additions.add(recipe);
                    WoodTab.add(wood, recipe.getRecipeOutput());
                }
            }
        }
        recipes.addAll(0, additions);
        shareCraftingTables(recipes);
        MinecraftForge.EVENT_BUS.register(biblio);
        AdventuraArcanaCore.LOG.info("Added {} BiblioCraft recipes for missing woods", additions.size());
    }

    /** BiblioCraft and both BiblioWoods packs hard-code vanilla tables in their workbench recipes. */
    private static void shareCraftingTables(List<IRecipe> recipes) {
        Item oak = Item.getItemFromBlock(Blocks.crafting_table);
        List<ItemStack> tables = OreDictionary.getOres("craftingTableWood");
        if (tables.isEmpty()) return;
        for (int i = 0; i < recipes.size(); i++) {
            IRecipe recipe = recipes.get(i);
            ItemStack out = recipe.getRecipeOutput();
            if (out == null || out.getItem() == null) continue;
            String id = Item.itemRegistry.getNameForObject(out.getItem());
            if (!"BiblioCraft:BiblioWorkbench".equals(id) && !"BiblioWoodsBoP:BiblioWoodFancyWorkbench".equals(id)
                && !"BiblioWoodsNatura:BiblioWoodFancyWorkbench".equals(id)) continue;
            Object[] input = ingredients(recipe);
            if (input == null || input.length != 9 || !(input[1] instanceof ItemStack table) || table.getItem() != oak)
                continue;
            if (recipe instanceof ShapedRecipes shaped) {
                ShapedOreRecipe converted = convertWorkbench(shaped);
                recipes.set(i, converted);
                input = converted.getInput();
            }
            input[1] = tables;
        }
    }

    static ShapedOreRecipe convertWorkbench(ShapedRecipes original) {
        // Forge expects a single shape array when the ingredient map is empty.
        ShapedOreRecipe recipe = new ShapedOreRecipe(
            original.getRecipeOutput(),
            (Object) new String[] { "   ", "   ", "   " });
        System.arraycopy(original.recipeItems, 0, recipe.getInput(), 0, 9);
        return recipe;
    }

    public static boolean isFurniture(String name) {
        return switch (name) {
            case "Bibliotheca", "BiblioPotionShelf", "BiblioShelf", "BiblioRack", "BiblioCase", "BiblioLabel", "BiblioDesk", "BiblioTable", "BiblioMapFrames", "BiblioSeats", "BiblioClock", "BiblioPaneler", "BiblioFancySign", "BiblioWorkbench", "BiblioFlatPainting", "BiblioSimplePainting", "BiblioMiddlePainting", "BiblioFancyPainting", "BiblioBorderlessPainting", "item.seatBack", "item.seatBack2", "item.seatBack3", "item.seatBack4", "item.seatBack5" -> true;
            default -> false;
        };
    }

    private static Object[] ingredients(IRecipe recipe) {
        if (recipe instanceof ShapedRecipes shaped) return shaped.recipeItems;
        if (recipe instanceof ShapelessRecipes shapeless) return shapeless.recipeItems.toArray();
        if (recipe instanceof ShapedOreRecipe ore) return ore.getInput();
        return null;
    }

    /** Preserve the original ingredient quantities and output count, including multi-label recipes. */
    static IRecipe finish(IRecipe template, ItemStack plank, ItemStack slab, String texture, Set<Item> furniture) {
        ItemStack output = template.getRecipeOutput();
        if (!furniture.contains(output.getItem())) return null;
        Object[] original = ingredients(template);
        if (original == null) return null;
        Object[] inputs = Arrays.copyOf(original, original.length, Object[].class);
        boolean wood = false;
        boolean requiresFinish = false;
        for (int i = 0; i < inputs.length; i++) {
            if (!(inputs[i] instanceof ItemStack stack) || stack.getItemDamage() != 0) continue;
            if (stack.getItem() == Item.getItemFromBlock(Blocks.planks)) {
                inputs[i] = plank.copy();
                wood = true;
            } else if (stack.getItem() == Item.getItemFromBlock(Blocks.wooden_slab)) {
                if (slab == null) return null;
                inputs[i] = slab.copy();
                wood = true;
            } else if (furniture.contains(stack.getItem())) {
                inputs[i] = framed(stack, texture);
                requiresFinish = true;
            }
        }
        if (!wood && !requiresFinish) return null;
        if (template instanceof ShapelessRecipes) {
            List<ItemStack> pieces = new ArrayList<>();
            for (Object input : inputs) pieces.add((ItemStack) input);
            return new ShapelessRecipes(framed(output, texture), pieces) {

                @Override
                public boolean matches(InventoryCrafting grid, World world) {
                    return super.matches(grid, world) && sameFinish(grid, inputs, texture);
                }
            };
        }
        // BiblioCraft's ore recipes for furniture use a 3x3 grid. Vanilla recipes carry their own dimensions.
        int width = template instanceof ShapedRecipes shaped ? shaped.recipeWidth : 3;
        if (width != 3 || (inputs.length != 9 && inputs.length != 6)) return null;
        ItemStack result = framed(output, texture);
        String[] shape = inputs.length == 9 ? new String[] { "   ", "   ", "   " } : new String[] { "   ", "   " };
        ShapedOreRecipe recipe = requiresFinish ? new FinishedRecipe(result, shape, texture)
            : new ShapedOreRecipe(result, (Object) shape);
        // Copy into our new recipe. Shared ore lists and the oak recipe stay untouched.
        System.arraycopy(inputs, 0, recipe.getInput(), 0, inputs.length);
        return recipe;
    }

    static ItemStack framed(ItemStack base, String texture) {
        ItemStack result = new ItemStack(base.getItem(), base.stackSize, FRAMED);
        result.setTagCompound(new NBTTagCompound());
        result.getTagCompound()
            .setString(TEXTURE, texture);
        return result;
    }

    @SubscribeEvent
    public void tooltip(ItemTooltipEvent event) {
        ItemStack stack = event.itemStack;
        if (stack.getItemDamage() != FRAMED || !furniture.contains(stack.getItem())
            || !stack.hasTagCompound()
            || stack.hasDisplayName()
            || event.toolTip.isEmpty()) return;
        WoodCatalog.Entry wood = finishes.get(
            stack.getTagCompound()
                .getString(TEXTURE));
        if (wood != null) event.toolTip.set(0, event.toolTip.get(0) + " (" + wood.localizedName() + ")");
    }

    /** Forge ignores NBT when matching an ingredient. A workbench must use the same finish on its bookcase. */
    private static final class FinishedRecipe extends ShapedOreRecipe {

        private final String texture;

        FinishedRecipe(ItemStack output, String[] shape, String texture) {
            super(output, (Object) shape);
            this.texture = texture;
        }

        @Override
        public boolean matches(InventoryCrafting grid, World world) {
            return super.matches(grid, world) && sameFinish(grid, getInput(), texture);
        }
    }

    private static boolean sameFinish(InventoryCrafting grid, Object[] inputs, String texture) {
        for (Object input : inputs) {
            if (!(input instanceof ItemStack required) || !required.hasTagCompound()) continue;
            for (int i = 0; i < grid.getSizeInventory(); i++) {
                ItemStack actual = grid.getStackInSlot(i);
                if (actual != null && actual.isItemEqual(required)
                    && (!actual.hasTagCompound() || !texture.equals(
                        actual.getTagCompound()
                            .getString(TEXTURE))))
                    return false;
            }
        }
        return true;
    }
}
