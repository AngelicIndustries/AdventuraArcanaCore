package industries.angelic.adventuraarcanacore.mixins.late.fluxloading;

import net.minecraftforge.client.event.RenderGameOverlayEvent;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import industries.angelic.adventuraarcanacore.compat.fluxloading.LoadingAudio;
import industries.angelic.adventuraarcanacore.compat.fluxloading.LoadingPause;

@Pseudo
@Mixin(targets = "com.tttsaurus.fluxloading.core.WorldLoadingScreenOverhaul", remap = false)
public abstract class MixinLoadingPause {

    @Shadow
    public static void setDrawOverlay(boolean visible) {
        throw new AssertionError();
    }

    @Shadow
    public static void resetFadeOutTimer() {
        throw new AssertionError();
    }

    @Inject(method = "setDrawOverlay", at = @At("HEAD"), require = 1)
    private static void adventuraarcanacore$reset(boolean visible, CallbackInfo ci) {
        LoadingPause.finish();
    }

    // A first visit without a screenshot or panorama never draws a fade.
    @Inject(method = "updateTexture", at = @At("RETURN"), require = 1)
    private static void adventuraarcanacore$begin(CallbackInfo ci) {
        LoadingPause.begin(() -> {
            resetFadeOutTimer();
            setDrawOverlay(false);
        });
    }

    @Inject(method = "startFadeOutTimer", at = @At("RETURN"), require = 1)
    private static void adventuraarcanacore$fade(CallbackInfo ci) {
        if (LoadingPause.holdingWorld()) LoadingAudio.volume(0);
        LoadingPause.fade();
    }

    @Inject(method = "onRenderGameOverlay", at = @At("HEAD"), require = 1)
    private void adventuraarcanacore$frame(RenderGameOverlayEvent.Post event, CallbackInfo ci) {
        if (event.type == RenderGameOverlayEvent.ElementType.ALL && LoadingPause.active()) LoadingPause.overlayDrawn();
    }

    @ModifyExpressionValue(
        method = "drawOverlay(D)V",
        at = @At(value = "INVOKE", target = "Lcom/tttsaurus/fluxloading/animation/SmoothDamp;evaluate(F)F"),
        require = 1)
    private static float adventuraarcanacore$fadeAudio(float percentage) {
        if (LoadingPause.holdingWorld()) LoadingAudio.volume(percentage);
        return percentage;
    }

    // Both FluxLoading and Panoramaxxing reset the stopwatch immediately after installing a texture.
    // Only disposal inside the HUD draw marks the end of an actual fade.
    @Inject(
        method = "onRenderGameOverlay",
        at = @At(value = "INVOKE", target = "Lcom/tttsaurus/fluxloading/render/Texture2D;dispose()V"),
        require = 1)
    private void adventuraarcanacore$release(RenderGameOverlayEvent.Post event, CallbackInfo ci) {
        LoadingPause.finish();
    }
}
