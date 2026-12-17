package industries.angelic.adventuraarcanacore.compat.realistictorches;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockTorch;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;

import industries.angelic.adventuraarcanacore.AdventuraArcanaCore;

/** Structures can place these directly. They have no clock entry and yield only the ordinary unlit candle. */
final class BlockCreativeCandle extends BlockTorch {

    private final Block unlit;

    BlockCreativeCandle(String name, String texture, int light, Block unlit) {
        this.unlit = unlit;
        setBlockName(AdventuraArcanaCore.MODID + "." + name);
        setBlockTextureName(texture);
        setLightLevel(light / 15F);
        setHardness(0);
        setTickRandomly(false);
        setCreativeTab(CreativeTabs.tabDecorations);
    }

    @Override
    public Item getItemDropped(int meta, Random random, int fortune) {
        return Item.getItemFromBlock(unlit);
    }

    @Override
    protected boolean canSilkHarvest() {
        return false;
    }
}
