package industries.angelic.adventuraarcanacore.compat.realistictorches;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockTorch;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.world.World;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import industries.angelic.adventuraarcanacore.AdventuraArcanaCore;
import industries.angelic.adventuraarcanacore.util.PaintedSprite;

/** Pam supplies the lit candle with a normal flame. AAC supplies the other flames, embers and bare wick. */
final class BlockCandle extends BlockTorch {

    private final String name, texture;
    private final Candle candle;
    private final boolean smoldering;

    BlockCandle(String name, String texture, Candle candle, boolean smoldering, int light) {
        this.name = name;
        this.texture = texture;
        this.candle = candle;
        this.smoldering = smoldering;
        setBlockName(AdventuraArcanaCore.MODID + "." + name);
        setLightLevel(light * (smoldering ? 0.65F : 1F) / 15);
        setHardness(0);
        setTickRandomly(false);
        setCreativeTab(candle == null ? CreativeTabs.tabDecorations : null);
    }

    @Override
    public void onBlockAdded(World world, int x, int y, int z) {
        super.onBlockAdded(world, x, y, z);
        if (candle != null && world.getBlock(x, y, z) == this) TorchClock.placed(world, x, y, z, this);
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        return TorchLighting.light(world, x, y, z, player);
    }

    @Override
    public Item getItemDropped(int meta, Random random, int fortune) {
        return Item.getItemFromBlock(candle != null && (smoldering || candle.goesOut()) ? candle.unlit() : this);
    }

    @Override
    public Item getItem(World world, int x, int y, int z) {
        return smoldering ? Item.getItemFromBlock(candle.unlit()) : super.getItem(world, x, y, z);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        blockIcon = PaintedSprite.register(
            register,
            AdventuraArcanaCore.MODID + ":" + name,
            source -> TorchPaint.candle(source, texture, candle == null ? null : candle.torch, smoldering));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void randomDisplayTick(World world, int x, int y, int z, Random random) {
        if (candle == null) return;
        if (smoldering) BlockSmolderingTorch.smoke(world, x, y, z, random, candle.lit());
        else {
            Block torch = candle.torch.lit();
            if (torch != null) torch.randomDisplayTick(world, x, y, z, random);
            else super.randomDisplayTick(world, x, y, z, random);
        }
    }
}
