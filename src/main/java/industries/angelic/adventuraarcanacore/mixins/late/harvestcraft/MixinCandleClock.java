package industries.angelic.adventuraarcanacore.mixins.late.harvestcraft;

import net.minecraft.block.BlockTorch;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

import industries.angelic.adventuraarcanacore.compat.realistictorches.TorchClock;
import industries.angelic.adventuraarcanacore.compat.realistictorches.TorchLighting;

/** Pam's original candles are the normal flame of each wax colour. */
@Pseudo
@Mixin(targets = "com.pam.harvestcraft.BlockPamCandleDeco", remap = false)
public abstract class MixinCandleClock extends BlockTorch {

    @Override
    public void onBlockAdded(World world, int x, int y, int z) {
        super.onBlockAdded(world, x, y, z);
        if (world.getBlock(x, y, z) == this) TorchClock.placed(world, x, y, z, this);
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        return TorchLighting.light(world, x, y, z, player);
    }
}
