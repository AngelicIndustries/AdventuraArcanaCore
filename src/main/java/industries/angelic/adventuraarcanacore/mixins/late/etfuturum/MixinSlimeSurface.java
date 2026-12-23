package industries.angelic.adventuraarcanacore.mixins.late.etfuturum;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import ganymedes01.etfuturum.blocks.BlockSlime;
import industries.angelic.adventuraarcanacore.compat.etfuturum.StickySurface;

@Mixin(value = BlockSlime.class, remap = false)
public abstract class MixinSlimeSurface implements StickySurface.Slime {

    @Inject(method = "<init>", at = @At("RETURN"), require = 1)
    private void adventuraarcanacore$friction(CallbackInfo ci) {
        ((Block) (Object) this).slipperiness = .8F;
    }

    @Inject(
        method = { "getCollisionBoundingBoxFromPool", "func_149668_a" },
        at = @At("HEAD"),
        cancellable = true,
        require = 1)
    private void adventuraarcanacore$fullBlock(World world, int x, int y, int z,
        CallbackInfoReturnable<AxisAlignedBB> ci) {
        ci.setReturnValue(AxisAlignedBB.getBoundingBox(x, y, z, x + 1, y + 1, z + 1));
    }

    @Inject(method = { "onFallenUpon", "func_149746_a" }, at = @At("HEAD"), cancellable = true, require = 1)
    private void adventuraarcanacore$land(World world, int x, int y, int z, Entity entity, float distance,
        CallbackInfo ci) {
        if (!entity.isSneaking()) entity.fallDistance = 0;
        ci.cancel();
    }
}
