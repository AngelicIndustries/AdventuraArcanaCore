package industries.angelic.adventuraarcanacore.mixins.late.distanthorizons;

import java.util.Objects;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.seibel.distanthorizons.common.backports.FakeBlockState;
import com.seibel.distanthorizons.common.wrappers.block.BlockStateWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.block.IBlockStateWrapper;
import com.seibel.distanthorizons.core.wrapperInterfaces.world.ILevelWrapper;

@Mixin(value = BlockStateWrapper.class, remap = false)
public abstract class MixinBlockStateWrapper {

    /**
     * @author jack
     * @reason DH 3.4.1.1 builds two FakeBlockStates to compare neighbours, then a third before checking its cache.
     *         Compare the stored pair directly and leave creation, synchronization and overrides to DH on misses.
     */
    @Overwrite(remap = false)
    public static BlockStateWrapper fromBlockState(Block block, int meta, ILevelWrapper level,
        IBlockStateWrapper prev) {
        if (prev != null) {
            BlockStateWrapper last = (BlockStateWrapper) prev;
            if (last.isAir()) {
                if (block == Blocks.air) return last;
            } else if (block != Blocks.air) {
                Object[] pair = (Object[]) last.getWrappedMcObject();
                if ((Integer) pair[1] == meta && Objects.equals(pair[0], block)) return last;
            }
        }
        return BlockStateWrapper.fromBlockState(block, meta, level);
    }

    // Direct callers without a previous wrapper take this path too. Only misses need DH's creation logic.
    @WrapMethod(
        method = "fromBlockState(Lnet/minecraft/block/Block;ILcom/seibel/distanthorizons/core/wrapperInterfaces/world/ILevelWrapper;)Lcom/seibel/distanthorizons/common/wrappers/block/BlockStateWrapper;",
        remap = false,
        require = 1)
    private static BlockStateWrapper adventuraarcanacore$cached(Block block, int meta, ILevelWrapper level,
        Operation<BlockStateWrapper> original) {
        if (block == null || block == Blocks.air) return BlockStateWrapper.AIR;
        int key = FakeBlockState.packIdAndMeta(Block.getIdFromBlock(block), meta);
        BlockStateWrapper known = BlockStateWrapper.WRAPPER_BY_BLOCK_ID_AND_META.get(key);
        return known != null ? known : original.call(block, meta, level);
    }
}
