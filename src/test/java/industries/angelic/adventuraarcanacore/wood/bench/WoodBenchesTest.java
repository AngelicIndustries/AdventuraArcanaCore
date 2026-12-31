package industries.angelic.adventuraarcanacore.wood.bench;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.util.Collections;

import net.minecraft.init.Blocks;
import net.minecraft.init.Bootstrap;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.ShapedRecipes;
import net.minecraftforge.oredict.OreDictionary;

import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;

import cpw.mods.fml.common.Loader;
import industries.angelic.adventuraarcanacore.compartment.ForgeTestRunner;
import industries.angelic.adventuraarcanacore.worktable.WorktableRecipes;

@RunWith(ForgeTestRunner.class)
public class WoodBenchesTest {

    @BeforeClass
    public static void bootstrap() throws Exception {
        Loader.injectData("7", "99", "40", "1614", "1.7.10", "9.05", new File("."), Collections.emptyList());
        java.lang.reflect.Field side = cpw.mods.fml.relauncher.FMLRelaunchLog.class.getDeclaredField("side");
        side.setAccessible(true);
        side.set(null, cpw.mods.fml.relauncher.Side.SERVER);
        Bootstrap.func_151354_b();
    }

    @Test
    public void exactRecipeMatchesOffsetSquareAndLeavesMixedStacksToVanilla() {
        ItemStack spruce = new ItemStack(Blocks.planks, 1, 1);
        ShapedRecipes recipe = WoodBenches.recipe(spruce, new ItemStack(Blocks.crafting_table));
        ItemStack[] grid = new ItemStack[9];
        grid[4] = grid[5] = grid[7] = grid[8] = spruce;
        InventoryCrafting matrix = WorktableRecipes.matrix(grid);
        assertTrue(recipe.matches(matrix, null));
        matrix.setInventorySlotContents(8, new ItemStack(Blocks.planks, 1, 0));
        assertFalse(recipe.matches(matrix, null));
    }

    @Test
    public void onlyAetherRecipesSharingTheWrongFinishAreReplaced() {
        String table = "aether_legacy:skyroot_workbench";
        assertFalse(WoodBenches.replaceSkyroot("aether_legacy:skyroot_planks@0", table));
        for (String wood : new String[] { "greatroot", "wisproot", "golden_oak", "void" }) {
            assertTrue(WoodBenches.replaceSkyroot("aether_legacy:" + wood + "_planks@0", table));
        }
        assertFalse(WoodBenches.replaceSkyroot("BiomesOPlenty:planks@8", "Natura:Natura.workbench"));
        assertFalse(WoodBenches.replaceSkyroot("etfuturum:wood_planks@1", "netherlicious:NetherCraftingTable"));
    }

    @Test
    public void dedicatedBlocksCanUseNativeWildcardRecipes() {
        ItemStack wildcard = new ItemStack(Blocks.crafting_table, 1, OreDictionary.WILDCARD_VALUE);
        assertTrue(
            WoodBenches.matches(
                new Object[] { wildcard, wildcard, wildcard, wildcard },
                new ItemStack(Blocks.crafting_table)));
    }

    @Test
    public void onlySpecializedNativeRecipesClaimAPlankVariant() {
        ItemStack spruce = new ItemStack(Blocks.planks, 1, 1);
        ItemStack wildcard = new ItemStack(Blocks.planks, 1, OreDictionary.WILDCARD_VALUE);
        assertTrue(WoodBenches.matches(new Object[] { spruce, spruce, spruce, spruce }, spruce));
        assertFalse(WoodBenches.matches(new Object[] { wildcard, wildcard, wildcard, wildcard }, spruce));
        assertFalse(
            WoodBenches.matches(new Object[] { spruce, spruce, spruce, Collections.singletonList(spruce) }, spruce));
    }
}
