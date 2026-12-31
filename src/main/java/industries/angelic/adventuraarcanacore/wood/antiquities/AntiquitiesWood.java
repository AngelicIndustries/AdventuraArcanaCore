package industries.angelic.adventuraarcanacore.wood.antiquities;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.pufferlab.antiquities.Config;
import net.pufferlab.antiquities.blocks.BlockChair;
import net.pufferlab.antiquities.blocks.BlockJar;
import net.pufferlab.antiquities.blocks.BlockMetaContainer;
import net.pufferlab.antiquities.blocks.BlockRack;
import net.pufferlab.antiquities.blocks.BlockShelf;
import net.pufferlab.antiquities.blocks.BlockTable;

import cpw.mods.fml.common.registry.GameRegistry;
import industries.angelic.adventuraarcanacore.wood.WoodCatalog;
import industries.angelic.adventuraarcanacore.wood.WoodTab;

/** Use native blocks so seats, connected tables, inventories and renderers work across wood families. */
public final class AntiquitiesWood {

    private static final List<BlockMetaContainer> blocks = new ArrayList<>();

    private AntiquitiesWood() {}

    public static void register() {
        List<WoodCatalog.Entry> woods = FurnitureWoods.WOODS;
        for (int start = 0; start < woods.size(); start += 16) {
            String[] names = woods.subList(start, Math.min(start + 16, woods.size()))
                .stream()
                .map(FurnitureWoods::name)
                .toArray(String[]::new);
            int page = start / 16;
            register(new BlockChair(names), page);
            register(new BlockTable(names), page);
            for (int type = 0; type < 6; type++) register(new BlockShelf(type, names), page);
            register(new BlockJar(names), page);
            register(new BlockRack(names), page);
        }
    }

    private static void register(BlockMetaContainer block, int page) {
        if (!block.canRegister()) return;
        String id = "antiquities_" + block.getElementName() + "_" + page;
        block.setBlockName("adventuraarcanacore." + id);
        GameRegistry.registerBlock(block, FurnitureItem.class, id, Integer.valueOf(page));
        WoodTab.assign(block);
        blocks.add(block);
    }

    public static void install() {
        if (!Config.enableRecipes) return;
        for (int slot = 0; slot < FurnitureWoods.WOODS.size(); slot++) {
            WoodCatalog.Entry wood = FurnitureWoods.WOODS.get(slot);
            ItemStack plank = wood.plank();
            ItemStack slab = WoodCatalog.slab(wood);
            if (plank == null || slab == null) continue;
            for (BlockMetaContainer block : blocks) {
                FurnitureItem item = (FurnitureItem) net.minecraft.item.Item.getItemFromBlock(block);
                if (item.page != slot / 16) continue;
                int meta = slot & 15;
                item.visible[meta] = true;
                ItemStack out = new ItemStack(block, 1, meta);
                WoodTab.add(wood, out);
                String type = block.getElementName();
                if ("jar".equals(type)) {
                    GameRegistry
                        .addRecipe(new ShapedOreRecipe(out, "S", "G", 'S', slab, 'G', new ItemStack(Blocks.glass)));
                } else if ("rack".equals(type)) {
                    GameRegistry.addRecipe(
                        new ShapedOreRecipe(out, "SIS", "PPP", "S S", 'S', slab, 'P', plank, 'I', "ingotIron"));
                } else {
                    GameRegistry.addRecipe(new ShapedOreRecipe(out, (Object) pattern(type), 'S', slab, 'P', plank));
                }
            }
        }
    }

    private static String[] pattern(String type) {
        return switch (type) {
            case "chair" -> new String[] { "S  ", "SSS", "P P" };
            case "table" -> new String[] { "SSS", "P P", "P P" };
            case "shelf_0" -> new String[] { "PPP", "SSS", "PPP" };
            case "shelf_1" -> new String[] { "PSP", "SSS", "PSP" };
            case "shelf_2" -> new String[] { "P P", "SSS", "P P" };
            case "shelf_3" -> new String[] { "SSS", "PSP", "SSS" };
            case "shelf_4" -> new String[] { "SPS", "SSS", "SPS" };
            case "shelf_5" -> new String[] { "SSS", "SPS", "SSS" };
            default -> throw new IllegalArgumentException(type);
        };
    }
}
