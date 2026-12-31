package industries.angelic.adventuraarcanacore.wood.slab;

import static org.junit.Assert.*;

import java.io.File;
import java.util.Collections;
import java.util.Random;

import net.minecraft.init.Blocks;
import net.minecraft.init.Bootstrap;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;

import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;

import cpw.mods.fml.common.Loader;
import industries.angelic.adventuraarcanacore.compartment.ForgeTestRunner;
import industries.angelic.adventuraarcanacore.worktable.WorktableRecipes;

@RunWith(ForgeTestRunner.class)
public class WoodSlabsTest {

    @BeforeClass
    public static void bootstrap() throws Exception {
        Loader.injectData("7", "99", "40", "1614", "1.7.10", "9.05", new File("."), Collections.emptyList());
        java.lang.reflect.Field side = cpw.mods.fml.relauncher.FMLRelaunchLog.class.getDeclaredField("side");
        side.setAccessible(true);
        side.set(null, cpw.mods.fml.relauncher.Side.SERVER);
        Bootstrap.func_151354_b();
    }

    @Test
    public void upperAndLowerHalvesKeepTheSameSpecies() {
        String[] keys = { "wyvern_lair", "towerwood", "encased_towerwood" };
        for (int i = 0; i < keys.length; i++) {
            int upper = WoodSlabs.SINGLE.onBlockPlaced(null, 0, 0, 0, 0, 0, 0, 0, i);
            int lower = WoodSlabs.SINGLE.onBlockPlaced(null, 0, 0, 0, 1, 0, 0, 0, i);
            assertEquals(i | 8, upper);
            assertEquals(i, lower);
            assertEquals(i, WoodSlabs.SINGLE.damageDropped(upper));
            assertEquals(i, WoodSlabs.DOUBLE.damageDropped(lower));
            assertEquals("tile.adventuraarcanacore.wood_slab." + keys[i], WoodSlabs.SINGLE.func_150002_b(upper));
        }
        assertEquals(1, WoodSlabs.SINGLE.quantityDropped(new Random()));
        assertEquals(2, WoodSlabs.DOUBLE.quantityDropped(new Random()));
    }

    @Test
    public void recipeChecksAllThreePlankVariants() {
        ItemStack plank = new ItemStack(Blocks.planks, 1, 1);
        ItemStack different = new ItemStack(Blocks.planks, 1, 0);
        IRecipe recipe = WoodSlabs.recipe(plank, new ItemStack(Blocks.wooden_slab, 6, 1));
        ItemStack[] inputs = { null, null, null, plank, plank, plank, null, null, null };
        assertTrue(recipe.matches(WorktableRecipes.matrix(inputs), null));
        inputs[4] = different;
        assertFalse(recipe.matches(WorktableRecipes.matrix(inputs), null));
    }
}
