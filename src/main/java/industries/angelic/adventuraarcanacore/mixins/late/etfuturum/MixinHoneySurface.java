package industries.angelic.adventuraarcanacore.mixins.late.etfuturum;

import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import ganymedes01.etfuturum.blocks.BlockHoney;

@Mixin(value = BlockHoney.class, remap = false)
public abstract class MixinHoneySurface {

    @Inject(
        method = { "getCollisionBoundingBoxFromPool", "func_149668_a" },
        at = @At("HEAD"),
        cancellable = true,
        require = 1)
    private void adventuraarcanacore$shape(World world, int x, int y, int z, CallbackInfoReturnable<AxisAlignedBB> ci) {
        ci.setReturnValue(AxisAlignedBB.getBoundingBox(x + .0625, y, z + .0625, x + .9375, y + .9375, z + .9375));
    }

    // In 1.7.10 posY is the local player's eye height. The slide starts
    // as soon as the feet clear the lip, as it does on the server.
    @Redirect(
        method = "isSlidingDown",
        at = @At(value = "FIELD", target = "Lnet/minecraft/entity/Entity;posY:D", remap = true),
        require = 1)
    private double adventuraarcanacore$feet(Entity entity) {
        return entity.boundingBox.minY;
    }
}
