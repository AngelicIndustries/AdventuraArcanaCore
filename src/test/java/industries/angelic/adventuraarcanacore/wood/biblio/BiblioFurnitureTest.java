package industries.angelic.adventuraarcanacore.wood.biblio;

import static org.junit.Assert.*;

import java.io.File;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import net.minecraft.init.Blocks;
import net.minecraft.init.Bootstrap;
import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.ShapedRecipes;
import net.minecraft.item.crafting.ShapelessRecipes;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.ShapedOreRecipe;

import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;

import cpw.mods.fml.common.Loader;
import industries.angelic.adventuraarcanacore.compartment.ForgeTestRunner;
import industries.angelic.adventuraarcanacore.wood.WoodCatalog;
import industries.angelic.adventuraarcanacore.worktable.WorktableRecipes;

@RunWith(ForgeTestRunner.class)
public class BiblioFurnitureTest {

    private static final String TEXTURE = "biomic:ru/baobab_planks";

    @BeforeClass
    public static void bootstrap() throws Exception {
        Loader.injectData("7", "99", "40", "1614", "1.7.10", "9.05", new File("."), Collections.emptyList());
        java.lang.reflect.Field side = cpw.mods.fml.relauncher.FMLRelaunchLog.class.getDeclaredField("side");
        side.setAccessible(true);
        side.set(null, cpw.mods.fml.relauncher.Side.SERVER);
        Bootstrap.func_151354_b();
    }

    @Test
    public void nativeWorkbenchAcceptsATableListWithoutChangingItsOtherIngredients() {
        ItemStack oak = new ItemStack(Blocks.crafting_table);
        ItemStack slab = new ItemStack(Blocks.wooden_slab);
        ItemStack[] inputs = { new ItemStack(Items.dye), oak, new ItemStack(Items.feather), slab,
            new ItemStack(Blocks.bookshelf), slab, slab, slab, slab };
        ShapedOreRecipe recipe = BiblioFurniture.convertWorkbench(new ShapedRecipes(3, 3, inputs, oak));
        assertArrayEquals(inputs, recipe.getInput());
        ItemStack other = new ItemStack(Blocks.planks);
        recipe.getInput()[1] = new java.util.ArrayList<>(Arrays.asList(oak, other));
        ItemStack[] grid = inputs.clone();
        grid[1] = other;
        assertTrue(recipe.matches(WorktableRecipes.matrix(grid), null));
        assertSame(oak, inputs[1]);
    }

    @Test
    public void exactBookcasePreservesOakAndRejectsMixedWoods() {
        ItemStack oak = new ItemStack(Blocks.planks);
        ItemStack slab = new ItemStack(Blocks.wooden_slab);
        ItemStack[] inputs = { oak, slab, oak, oak, slab, oak, oak, slab, oak };
        ItemStack original = new ItemStack(Items.book);
        IRecipe template = new ShapedRecipes(3, 3, inputs, original);
        Set<Item> products = Collections.singleton(Items.book);
        ItemStack p = new ItemStack(Blocks.planks, 1, 2);
        ItemStack s = new ItemStack(Blocks.wooden_slab, 1, 2);
        assertNull(BiblioFurniture.finish(template, p, null, TEXTURE, products));
        IRecipe recipe = BiblioFurniture.finish(template, p, s, TEXTURE, products);
        InventoryCrafting grid = WorktableRecipes.matrix(new ItemStack[] { p, s, p, p, s, p, p, s, p });
        assertTrue(recipe.matches(grid, null));
        ItemStack result = recipe.getCraftingResult(grid);
        assertEquals(6, result.getItemDamage());
        assertEquals(
            TEXTURE,
            result.getTagCompound()
                .getString("renderTexture"));
        grid.setInventorySlotContents(4, slab);
        assertFalse(recipe.matches(grid, null));
        assertTrue(template.matches(WorktableRecipes.matrix(inputs), null));
        assertFalse(original.hasTagCompound());
        assertEquals(0, original.getItemDamage());
    }

    @Test
    public void sharedPlankIdCannotIdentifySlabFromWildcard() {
        ItemStack planks = new ItemStack(Blocks.planks, 1, 4);
        ItemStack any = new ItemStack(Blocks.planks, 1, OreDictionary.WILDCARD_VALUE);
        assertTrue(WoodCatalog.samePlanks(new Object[] { planks, planks, planks }, planks));
        assertFalse(WoodCatalog.samePlanks(new Object[] { any, any, any }, planks));
    }

    @Test
    public void upgradeRequiresMatchingFinishAndKeepsTheOutputCount() {
        ItemStack oak = new ItemStack(Blocks.planks);
        ItemStack book = new ItemStack(Items.book);
        Set<Item> products = new HashSet<>(Arrays.asList(Items.book, Items.paper));
        IRecipe template = new ShapedOreRecipe(new ItemStack(Items.paper, 3), "PPP", "PBP", "PPP", 'P', oak, 'B', book);
        ItemStack p = new ItemStack(Blocks.planks, 1, 1);
        IRecipe recipe = BiblioFurniture.finish(template, p, null, TEXTURE, products);
        ItemStack wrong = BiblioFurniture.framed(book, "biomic:ru/larch_planks");
        InventoryCrafting grid = WorktableRecipes.matrix(new ItemStack[] { p, p, p, p, wrong, p, p, p, p });
        assertFalse(recipe.matches(grid, null));
        grid.setInventorySlotContents(4, BiblioFurniture.framed(book, TEXTURE));
        assertTrue(recipe.matches(grid, null));
        assertEquals(3, recipe.getCraftingResult(grid).stackSize);
    }

    @Test
    public void shapelessUpgradeUsesTheFinishOfTheLabel() {
        ItemStack label = new ItemStack(Items.book);
        Set<Item> products = new HashSet<>(Arrays.asList(Items.book, Items.sign));
        IRecipe template = new ShapelessRecipes(
            new ItemStack(Items.sign),
            Arrays.asList(label, new ItemStack(Items.paper)));
        IRecipe recipe = BiblioFurniture.finish(template, new ItemStack(Blocks.planks), null, TEXTURE, products);
        InventoryCrafting grid = WorktableRecipes
            .matrix(new ItemStack[] { new ItemStack(Items.paper), null, null, null, label, null, null, null, null });
        assertTrue(template.matches(grid, null));
        assertFalse(recipe.matches(grid, null));
        grid.setInventorySlotContents(4, BiblioFurniture.framed(label, "other:planks"));
        assertFalse(recipe.matches(grid, null));
        grid.setInventorySlotContents(4, BiblioFurniture.framed(label, TEXTURE));
        assertTrue(recipe.matches(grid, null));
        assertEquals(
            TEXTURE,
            recipe.getCraftingResult(grid)
                .getTagCompound()
                .getString("renderTexture"));
    }

    @Test
    public void paintedFrameNeedsNoExtraPlanks() {
        ItemStack painting = new ItemStack(Items.painting);
        ItemStack stick = new ItemStack(Items.stick);
        IRecipe template = new ShapedOreRecipe(
            new ItemStack(Items.item_frame),
            "SSS",
            "SPS",
            "SSS",
            'S',
            stick,
            'P',
            painting);
        IRecipe recipe = BiblioFurniture.finish(
            template,
            new ItemStack(Blocks.planks),
            null,
            TEXTURE,
            new HashSet<>(Arrays.asList(Items.painting, Items.item_frame)));
        InventoryCrafting grid = WorktableRecipes.matrix(
            new ItemStack[] { stick, stick, stick, stick, BiblioFurniture.framed(painting, TEXTURE), stick, stick,
                stick, stick });
        assertTrue(recipe.matches(grid, null));
        grid.setInventorySlotContents(4, new ItemStack(Items.painting, 1, 6));
        assertFalse(recipe.matches(grid, null));
    }
}
