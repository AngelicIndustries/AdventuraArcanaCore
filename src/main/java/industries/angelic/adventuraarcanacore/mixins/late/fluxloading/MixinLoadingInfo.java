package industries.angelic.adventuraarcanacore.mixins.late.fluxloading;

import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RenderGameOverlayEvent;

import org.apache.commons.lang3.time.StopWatch;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import industries.angelic.adventuraarcanacore.compat.fluxloading.InitialTerrain;
import industries.angelic.adventuraarcanacore.compat.loading.LoadingView;
import industries.angelic.adventuraarcanacore.compat.loading.WorldProgress;
import industries.angelic.adventuraarcanacore.compat.loading.WorldProgress.Stage;

@Pseudo
@Mixin(targets = "com.tttsaurus.fluxloading.core.WorldLoadingScreenOverhaul", remap = false)
public abstract class MixinLoadingInfo {

    @Shadow
    private static StopWatch fadeOutStopWatch;
    @Shadow
    private static double extraWaitTime;

    @Inject(method = "setDrawOverlay", at = @At("HEAD"), require = 1)
    private static void adventuraarcanacore$clear(boolean enabled, CallbackInfo ci) {
        WorldProgress.stop();
    }

    // A long frame can skip the entire fade. Dispose always runs, even when the stopwatch was already reset.
    @Inject(
        method = "onRenderGameOverlay",
        at = @At(value = "INVOKE", target = "Lcom/tttsaurus/fluxloading/render/Texture2D;dispose()V"),
        require = 1)
    private void adventuraarcanacore$finished(RenderGameOverlayEvent.Post event, CallbackInfo ci) {
        WorldProgress.stop();
    }

    @Inject(method = "onRenderGameOverlay", at = @At("RETURN"), require = 1)
    private void adventuraarcanacore$drawInfo(RenderGameOverlayEvent.Post event, CallbackInfo ci) {
        if (event.type != RenderGameOverlayEvent.ElementType.ALL || !WorldProgress.active()) return;
        if (fadeOutStopWatch == null) {
            if (InitialTerrain.pending != null && InitialTerrain.pending.waitingForDistantTerrain()) {
                WorldProgress.task(Stage.TERRAIN, "Distant Horizons", "Waiting for distant terrain", 0);
            } else WorldProgress.stage(Stage.TERRAIN);
        } else if (fadeOutStopWatch.getNanoTime() / 1E9 < extraWaitTime) {
            WorldProgress.stage(Stage.DONE);
        } else {
            WorldProgress.stop();
            return;
        }
        LoadingView.render(Minecraft.getMinecraft());
    }
}
