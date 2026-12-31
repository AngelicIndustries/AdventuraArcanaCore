package industries.angelic.adventuraarcanacore.wood.slab;

import java.util.List;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockSlab;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import industries.angelic.adventuraarcanacore.wood.WoodCatalog;
import industries.angelic.adventuraarcanacore.wood.WoodTab;

final class WoodSlabBlock extends BlockSlab {

    @SideOnly(Side.CLIENT)
    private ItemStack[] planks;

    WoodSlabBlock(boolean full) {
        super(full, Material.wood);
        setBlockName("adventuraarcanacore.wood_slab");
        setHardness(2.0F);
        setResistance(5.0F);
        setStepSound(soundTypeWood);
        setHarvestLevel("axe", 0);
        if (!full) {
            setCreativeTab(CreativeTabs.tabBlock);
            WoodTab.assign(this);
        }
    }

    @Override
    public String func_150002_b(int metadata) {
        int wood = metadata & 7;
        return wood < WoodSlabs.KEYS.length ? getUnlocalizedName() + "." + WoodSlabs.KEYS[wood] : getUnlocalizedName();
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        planks = new ItemStack[WoodSlabs.WOODS.length];
        for (int i = 0; i < planks.length; i++) {
            WoodCatalog.Entry wood = WoodSlabs.WOODS[i];
            if (wood != null) planks[i] = wood.plank();
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int metadata) {
        int wood = metadata & 7;
        ItemStack plank = planks != null && wood < planks.length ? planks[wood] : null;
        if (plank == null) return Blocks.planks.getIcon(side, 0);
        return Block.getBlockFromItem(plank.getItem())
            .getIcon(side, plank.getItemDamage());
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> result) {
        if (field_150004_a) return;
        for (int i = 0; i < WoodSlabs.VISIBLE.length; i++) {
            if (WoodSlabs.VISIBLE[i]) result.add(new ItemStack(item, 1, i));
        }
    }

    @Override
    public Item getItemDropped(int metadata, Random random, int fortune) {
        return Item.getItemFromBlock(WoodSlabs.SINGLE);
    }

    @Override
    protected ItemStack createStackedBlock(int metadata) {
        return new ItemStack(WoodSlabs.SINGLE, field_150004_a ? 2 : 1, damageDropped(metadata));
    }

    @Override
    @SideOnly(Side.CLIENT)
    public Item getItem(World world, int x, int y, int z) {
        return Item.getItemFromBlock(WoodSlabs.SINGLE);
    }
}
