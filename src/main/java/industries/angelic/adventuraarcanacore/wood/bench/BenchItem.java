package industries.angelic.adventuraarcanacore.wood.bench;

import net.minecraft.block.Block;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;

import industries.angelic.adventuraarcanacore.wood.WoodCatalog;

public final class BenchItem extends ItemBlock {

    public BenchItem(Block block) {
        super(block);
        setHasSubtypes(true);
        setMaxDamage(0);
    }

    @Override
    public int getMetadata(int damage) {
        return damage & 15;
    }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        WoodCatalog.Entry wood = ((BenchBlock) field_150939_a).woods[getMetadata(stack.getItemDamage())];
        return wood == null ? StatCollector.translateToLocal("tile.workbench.name")
            : StatCollector
                .translateToLocalFormatted("tile.adventuraarcanacore.wood_crafting_table.name", wood.localizedName());
    }
}
