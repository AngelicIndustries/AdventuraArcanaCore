package industries.angelic.adventuraarcanacore.wood;

import java.util.Random;

import net.minecraft.block.BlockDoor;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemDoor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

final class WoodDoor extends BlockDoor {

    final Item item = new DoorItem();

    WoodDoor(String id) {
        super(Material.wood);
        setBlockName("adventuraarcanacore." + id);
        setBlockTextureName("adventuraarcanacore:" + id);
        setHardness(3F);
        setStepSound(soundTypeWood);
        setHarvestLevel("axe", 0);
        disableStats();
        GameRegistry.registerBlock(this, null, id);
        item.setTextureName("adventuraarcanacore:" + id);
        GameRegistry.registerItem(item, id);
    }

    @Override
    public Item getItemDropped(int meta, Random random, int fortune) {
        return (meta & 8) == 0 ? item : null;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public Item getItem(World world, int x, int y, int z) {
        return item;
    }

    private final class DoorItem extends Item {

        @Override
        public String getUnlocalizedName() {
            return WoodDoor.this.getUnlocalizedName();
        }

        @Override
        public String getUnlocalizedName(ItemStack stack) {
            return getUnlocalizedName();
        }

        @Override
        public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
            float hitX, float hitY, float hitZ) {
            if (side != 1) return false;
            y++;
            if (!player.canPlayerEdit(x, y, z, side, stack) || !player.canPlayerEdit(x, y + 1, z, side, stack)
                || !canPlaceBlockAt(world, x, y, z)) return false;
            int facing = MathHelper.floor_double((player.rotationYaw + 180F) * 4F / 360F - 0.5D) & 3;
            ItemDoor.placeDoorBlock(world, x, y, z, facing, WoodDoor.this);
            stack.stackSize--;
            return true;
        }
    }
}
