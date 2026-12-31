package industries.angelic.adventuraarcanacore.wood.antiquities;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import net.pufferlab.antiquities.blocks.BlockMetaContainer;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public final class FurnitureItem extends ItemBlock {

    final int page;
    final boolean[] visible = new boolean[16];
    private final String key;

    public FurnitureItem(Block block, Integer page) {
        super(block);
        this.page = page;
        key = "tile.adventuraarcanacore.antiquities." + ((BlockMetaContainer) block).getElementName() + ".name";
        setHasSubtypes(true);
        setMaxDamage(0);
    }

    @Override
    public int getMetadata(int damage) {
        return damage & 15;
    }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        int slot = page * 16 + getMetadata(stack.getItemDamage());
        String name = slot < FurnitureWoods.WOODS.size() ? FurnitureWoods.WOODS.get(slot)
            .localizedName() : "?";
        return StatCollector.translateToLocalFormatted(key, name);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void getSubItems(Item item, CreativeTabs tab, List<ItemStack> result) {
        for (int i = 0; i < visible.length; i++) if (visible[i]) result.add(new ItemStack(item, 1, i));
    }
}
