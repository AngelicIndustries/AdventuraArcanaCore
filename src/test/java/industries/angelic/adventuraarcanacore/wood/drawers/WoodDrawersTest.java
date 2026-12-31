package industries.angelic.adventuraarcanacore.wood.drawers;

import static org.junit.Assert.*;

import java.io.File;
import java.util.Collections;

import net.minecraft.init.Blocks;
import net.minecraft.init.Bootstrap;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.oredict.OreDictionary;

import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;

import cpw.mods.fml.common.Loader;
import industries.angelic.adventuraarcanacore.compartment.ForgeTestRunner;
import industries.angelic.adventuraarcanacore.wood.drawers.WoodDrawers.Form;
import industries.angelic.adventuraarcanacore.worktable.WorktableRecipes;

@RunWith(ForgeTestRunner.class)
public class WoodDrawersTest {

    @BeforeClass
    public static void bootstrap() throws Exception {
        Loader.injectData("7", "99", "40", "1614", "1.7.10", "9.05", new File("."), Collections.emptyList());
        java.lang.reflect.Field side = cpw.mods.fml.relauncher.FMLRelaunchLog.class.getDeclaredField("side");
        side.setAccessible(true);
        side.set(null, cpw.mods.fml.relauncher.Side.SERVER);
        Bootstrap.func_151354_b();
        OreDictionary.registerOre("chestWood", Blocks.chest);
    }

    @Test
    public void slabDrawerUsesExactSlabButRendersWithPlanks() {
        ItemStack p = new ItemStack(Blocks.planks, 1, 3);
        ItemStack s = new ItemStack(Blocks.wooden_slab, 1, 3);
        ItemStack c = new ItemStack(Blocks.chest);
        IRecipe recipe = Form.HALF_FOUR.recipe(new ItemStack(Blocks.chest, 4), s);
        recipe.getRecipeOutput()
            .setTagCompound(WoodDrawers.finish(p.writeToNBT(new NBTTagCompound()), Form.HALF_FOUR));
        InventoryCrafting grid = WorktableRecipes.matrix(new ItemStack[] { c, s, c, s, s, s, c, s, c });
        assertTrue(recipe.matches(grid, null));
        ItemStack output = recipe.getCraftingResult(grid);
        assertEquals(4, output.stackSize);
        NBTTagCompound material = WoodDrawers.uniformMaterial(output.getTagCompound(), Form.HALF_FOUR);
        assertTrue(p.isItemEqual(ItemStack.loadItemStackFromNBT(material)));
        grid.setInventorySlotContents(4, new ItemStack(Blocks.wooden_slab));
        assertFalse(recipe.matches(grid, null));
    }

    @Test
    public void trimHasNoFrontAndMixedFramesKeepTheirOwnName() {
        NBTTagCompound plank = new ItemStack(Blocks.planks).writeToNBT(new NBTTagCompound());
        NBTTagCompound trim = WoodDrawers.finish(plank, Form.TRIM);
        assertFalse(trim.hasKey("MatF"));
        assertEquals(plank, WoodDrawers.uniformMaterial(trim, Form.TRIM));
        assertNull(WoodDrawers.uniformMaterial(trim, Form.ONE));
        NBTTagCompound drawer = WoodDrawers.finish(plank, Form.ONE);
        drawer.getCompoundTag("MatF")
            .setShort("Damage", (short) 1);
        assertNull(WoodDrawers.uniformMaterial(drawer, Form.ONE));
        assertEquals(plank, drawer.getCompoundTag("MatS"));
        assertNull(WoodDrawers.uniformMaterial(new NBTTagCompound(), Form.TRIM));
    }
}
