package industries.angelic.adventuraarcanacore.mixins.early.minecraft;

import net.minecraft.client.entity.EntityClientPlayerMP;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import industries.angelic.adventuraarcanacore.compat.fluxloading.LoadingPause;

@Mixin(EntityClientPlayerMP.class)
public abstract class MixinLoadingPlayer {

    // Movement packets also simulate the player on the integrated server. The initial position
    // acknowledgement is sent separately by NetHandlerPlayClient and still goes through.
    @Inject(method = "onUpdate", at = @At("HEAD"), cancellable = true, require = 1)
    private void adventuraarcanacore$holdPlayer(CallbackInfo ci) {
        if (LoadingPause.holdingWorld()) ci.cancel();
    }
}
