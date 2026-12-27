package industries.angelic.adventuraarcanacore.mixins.early.minecraft;

import net.minecraft.entity.passive.EntitySquid;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import industries.angelic.adventuraarcanacore.compat.projectzulu.RipperFinSpawning;

@Mixin(EntitySquid.class)
public abstract class MixinSquidSpawn {

    @Inject(method = "getCanSpawnHere", at = @At("HEAD"), cancellable = true, require = 1)
    private void adventuraarcanacore$waterDepth(CallbackInfoReturnable<Boolean> cir) {
        // RipperFins use vanilla squid's exact depth and entity collision checks.
        if (((Object) this).getClass() == EntitySquid.class)
            cir.setReturnValue(RipperFinSpawning.canSpawn((EntitySquid) (Object) this));
    }
}
