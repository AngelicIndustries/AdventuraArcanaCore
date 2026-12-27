package industries.angelic.adventuraarcanacore.mixins.late.etfuturum;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import ganymedes01.etfuturum.client.loading.LoadingScreenHooks;
import ganymedes01.etfuturum.client.loading.LoadingScreenStateTracker;
import industries.angelic.adventuraarcanacore.compat.fluxloading.FluxBackground;
import industries.angelic.adventuraarcanacore.compat.loading.WorldProgress;
import industries.angelic.adventuraarcanacore.core.PatchSwitches;

@Mixin(value = LoadingScreenHooks.class, remap = false)
public abstract class MixinLoadingScreenHooks {

    @Inject(method = "resetForNewLaunch", at = @At("RETURN"), require = 1)
    private static void adventuraarcanacore$startProgress(CallbackInfo ci) {
        WorldProgress.stop();
        if (FluxBackground.available()) {
            LoadingScreenStateTracker.begin();
            if (PatchSwitches.enabled("worldLoadingInfo")) WorldProgress.start();
        }
    }

    // The server has just finished preparing spawn. Keep the same progress through the login handoff.
    @WrapOperation(
        method = "beginIntegratedLaunch",
        at = @At(value = "INVOKE", target = "Lganymedes01/etfuturum/client/loading/LoadingScreenStateTracker;begin()V"),
        require = 1)
    private static void adventuraarcanacore$keepProgress(Operation<Void> original) {
        if (FluxBackground.available()) {
            LoadingScreenStateTracker.markDone();
            WorldProgress.stage(WorldProgress.Stage.LOGIN);
        } else {
            original.call();
        }
    }
}
