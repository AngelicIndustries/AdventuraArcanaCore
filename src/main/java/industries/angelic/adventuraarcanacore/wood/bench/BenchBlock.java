package industries.angelic.adventuraarcanacore.wood.bench;

import java.util.List;

import net.minecraft.block.BlockWorkbench;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import industries.angelic.adventuraarcanacore.AdventuraArcanaCore;
import industries.angelic.adventuraarcanacore.util.PaintedSprite;
import industries.angelic.adventuraarcanacore.wood.WoodCatalog;

final class BenchBlock extends BlockWorkbench {

    final WoodCatalog.Entry[] woods = new WoodCatalog.Entry[16];
    final boolean[] visible = new boolean[16];
    final boolean[] grantsSkyrootAchievement = new boolean[16];

    @SideOnly(Side.CLIENT)
    private IIcon[][] faces;

    BenchBlock() {
        setBlockName("adventuraarcanacore.wood_crafting_table");
        setHardness(2.5F);
        setStepSound(soundTypeWood);
    }

    @Override
    public int damageDropped(int metadata) {
        return metadata;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void getSubBlocks(Item item, CreativeTabs tab, List<ItemStack> result) {
        for (int i = 0; i < visible.length; i++) if (visible[i]) result.add(new ItemStack(item, 1, i));
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        if (!world.isRemote) player.openGui(AdventuraArcanaCore.instance, WoodBenches.GUI_ID, world, x, y, z);
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        faces = new IIcon[woods.length][];
        for (int i = 0; i < woods.length; i++) {
            WoodCatalog.Entry wood = woods[i];
            if (wood == null || wood.plank() == null) continue;
            IIcon[] icons = faces[i] = new IIcon[4];
            String path = "adventuraarcanacore:bench/" + wood.key() + "_";
            for (BenchPaint.Face face : BenchPaint.Face.values()) {
                icons[face.ordinal()] = PaintedSprite
                    .register(register, path + face.suffix, source -> BenchPaint.paint(source, wood.texture(), face));
            }
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int metadata) {
        IIcon[] icons = faces == null ? null : faces[metadata & 15];
        if (icons == null) return Blocks.crafting_table.getIcon(side, 0);
        return icons[side >= 0 && side < 2 ? side : side == 2 || side == 4 ? 2 : 3];
    }
}
