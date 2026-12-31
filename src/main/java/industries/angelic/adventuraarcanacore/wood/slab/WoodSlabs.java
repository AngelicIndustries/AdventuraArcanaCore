package industries.angelic.adventuraarcanacore.wood.slab;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.item.ItemSlab;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.ShapedRecipes;
import net.minecraftforge.oredict.OreDictionary;

import cpw.mods.fml.common.registry.GameRegistry;
import industries.angelic.adventuraarcanacore.wood.WoodCatalog;

public final class WoodSlabs {

    // Saved metadata. Keep these positions even when a wood is absent. Bit 3 is vanilla's upper half.
    static final String[] KEYS = { "wyvern_lair", "towerwood", "encased_towerwood" };
    static final WoodCatalog.Entry[] WOODS = new WoodCatalog.Entry[KEYS.length];
    static final boolean[] VISIBLE = new boolean[KEYS.length];
    static final WoodSlabBlock SINGLE = new WoodSlabBlock(false);
    static final WoodSlabBlock DOUBLE = new WoodSlabBlock(true);

    private WoodSlabs() {}

    public static void register() {
        for (WoodCatalog.Entry wood : WoodCatalog.entries()) {
            for (int i = 0; i < KEYS.length; i++) if (wood.key()
                .equals(KEYS[i])) WOODS[i] = wood;
        }
        GameRegistry.registerBlock(SINGLE, SlabItem.class, "wood_slab");
        GameRegistry.registerBlock(DOUBLE, SlabItem.class, "double_wood_slab");
    }

    @SuppressWarnings("unchecked")
    public static void install() {
        List<IRecipe> recipes = CraftingManager.getInstance()
            .getRecipeList();
        for (int i = 0; i < WOODS.length; i++) {
            WoodCatalog.Entry wood = WOODS[i];
            if (wood == null) continue;
            ItemStack plank = wood.plank();
            if (plank == null || WoodCatalog.slab(wood) != null) continue;
            VISIBLE[i] = true;
            OreDictionary.registerOre("slabWood", new ItemStack(SINGLE, 1, i));
            recipes.add(0, recipe(plank, new ItemStack(SINGLE, 6, i)));
        }
    }

    static ShapedRecipes recipe(ItemStack plank, ItemStack slabs) {
        return new ShapedRecipes(3, 1, new ItemStack[] { plank.copy(), plank.copy(), plank.copy() }, slabs);
    }

    /** ItemSlab combines only halves with the same three metadata bits. FML calls this constructor by reflection. */
    public static final class SlabItem extends ItemSlab {

        public SlabItem(Block block) {
            super(block, SINGLE, DOUBLE, block == DOUBLE);
        }
    }
}
