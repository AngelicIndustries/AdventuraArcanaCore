package industries.angelic.adventuraarcanacore.mixins.late.projectzulu;

import net.minecraft.entity.Entity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import industries.angelic.adventuraarcanacore.compat.projectzulu.RipperFinSpawning;

@Pseudo
@Mixin(targets = "com.stek101.projectzulu.common.mobs.entity.EntityRipperFin", remap = false)
public abstract class MixinRipperFinSpawn {

    @Inject(method = { "getCanSpawnHere", "func_70601_bi" }, at = @At("HEAD"), cancellable = true, require = 1)
    private void adventuraarcanacore$waterDepth(CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(RipperFinSpawning.canSpawn((Entity) (Object) this));
    }
}
