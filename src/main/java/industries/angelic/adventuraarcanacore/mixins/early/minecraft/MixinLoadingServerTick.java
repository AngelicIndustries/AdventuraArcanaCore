package industries.angelic.adventuraarcanacore.mixins.early.minecraft;

import net.minecraft.server.integrated.IntegratedServer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import industries.angelic.adventuraarcanacore.compat.fluxloading.LoadingPause;
import industries.angelic.adventuraarcanacore.compat.fluxloading.LoadingServer;

@Mixin(IntegratedServer.class)
public abstract class MixinLoadingServerTick {

    // Once terrain is drawn, stop the entire tick without triggering the pause menu's save.
    @Inject(method = "tick", at = @At("HEAD"), cancellable = true, require = 1)
    private void adventuraarcanacore$pauseDuringFade(CallbackInfo ci) {
        if (LoadingPause.fading() && LoadingServer.host((IntegratedServer) (Object) this) != null) ci.cancel();
    }
}
