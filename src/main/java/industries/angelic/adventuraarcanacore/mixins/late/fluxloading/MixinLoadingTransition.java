package industries.angelic.adventuraarcanacore.mixins.late.fluxloading;

import net.minecraftforge.client.event.RenderGameOverlayEvent;

import org.apache.commons.lang3.time.StopWatch;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

@Pseudo
@Mixin(targets = "com.tttsaurus.fluxloading.core.WorldLoadingScreenOverhaul", remap = false)
public abstract class MixinLoadingTransition {

    @Shadow
    private static StopWatch fadeOutStopWatch;
    @Shadow
    private static double extraWaitTime;
    @Shadow
    private static boolean finishedLoadingChunks;

    @Shadow
    public static void resetFadeOutTimer() {
        throw new AssertionError();
    }

    // FluxLoading keeps the disposed texture reference when the next world has no screenshot.
    @Unique
    private static boolean adventuraarcanacore$currentScreenshot;

    @Inject(method = "setDrawOverlay", at = @At("HEAD"), require = 1)
    private static void adventuraarcanacore$reset(boolean enabled, CallbackInfo ci) {
        adventuraarcanacore$currentScreenshot = false;
        if (!enabled) resetFadeOutTimer();
    }

    @Inject(method = "updateTexture", at = @At("RETURN"), require = 1)
    private static void adventuraarcanacore$loaded(CallbackInfo ci) {
        adventuraarcanacore$currentScreenshot = true;
    }

    @Inject(method = "isTextureAvailable", at = @At("HEAD"), cancellable = true, require = 1)
    private static void adventuraarcanacore$checkTexture(CallbackInfoReturnable<Boolean> cir) {
        if (!adventuraarcanacore$currentScreenshot) cir.setReturnValue(false);
    }

    // Only drawing the fade releases the mouse. A missing screenshot never reaches that code.
    @Inject(method = "startFadeOutTimer", at = @At("HEAD"), cancellable = true, require = 1)
    private static void adventuraarcanacore$skipEmptyFade(CallbackInfo ci) {
        if (!adventuraarcanacore$currentScreenshot) ci.cancel();
    }

    @Unique
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void adventuraarcanacore$hideLoadingHotbar(RenderGameOverlayEvent.Pre event) {
        if (event.type != RenderGameOverlayEvent.ElementType.HOTBAR || !adventuraarcanacore$currentScreenshot) return;
        if (!finishedLoadingChunks
            || (fadeOutStopWatch != null && fadeOutStopWatch.getNanoTime() / 1E9 < extraWaitTime)) {
            event.setCanceled(true);
        }
    }
}
