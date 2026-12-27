package industries.angelic.adventuraarcanacore.mixins.late.fluxloading;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import net.minecraftforge.client.event.RenderGameOverlayEvent;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.gtnewhorizons.angelica.rendering.celeritas.BlockRenderLayer;
import com.gtnewhorizons.angelica.rendering.celeritas.CeleritasWorldRenderer;

import industries.angelic.adventuraarcanacore.compat.fluxloading.InitialTerrain;

@Pseudo
@Mixin(targets = "com.tttsaurus.fluxloading.core.WorldLoadingScreenOverhaul", remap = false)
public abstract class MixinInitialTerrain {

    @Shadow
    private static boolean finishedLoadingChunks;
    @Shadow
    private static boolean countingChunkLoaded;

    @Shadow
    public static void startFadeOutTimer() {
        throw new AssertionError();
    }

    @Inject(method = "setDrawOverlay", at = @At("HEAD"), require = 1)
    private static void adventuraarcanacore$clearWait(boolean enabled, CallbackInfo ci) {
        InitialTerrain.pending = null;
    }

    @Inject(method = "updateTexture", at = @At("RETURN"), require = 1)
    private static void adventuraarcanacore$waitForTerrain(CallbackInfo ci) {
        InitialTerrain.pending = new InitialTerrain();
    }

    // Angelica posts RenderChunkEvent even for empty and shadow passes. Let FluxLoading finish
    // counting normally, but keep drawing the opaque screenshot until the main view is ready.
    @Inject(method = "startFadeOutTimer", at = @At("HEAD"), cancellable = true, require = 1)
    private static void adventuraarcanacore$deferFade(CallbackInfo ci) {
        if (InitialTerrain.pending != null) {
            finishedLoadingChunks = false;
            ci.cancel();
        }
    }

    @Inject(method = "onRenderGameOverlay", at = @At("HEAD"), require = 1)
    private void adventuraarcanacore$afterWorldDraw(RenderGameOverlayEvent.Post event, CallbackInfo ci) {
        InitialTerrain wait = InitialTerrain.pending;
        if (wait == null || event.type != RenderGameOverlayEvent.ElementType.ALL) return;
        if (!wait.ready(System.nanoTime(), !countingChunkLoaded, adventuraarcanacore$hasTerrain())) return;
        InitialTerrain.pending = null;
        countingChunkLoaded = false;
        finishedLoadingChunks = true;
        startFadeOutTimer();
    }

    @Unique
    private static boolean adventuraarcanacore$hasTerrain() {
        Minecraft mc = Minecraft.getMinecraft();
        Entity camera = mc.renderViewEntity;
        CeleritasWorldRenderer renderer = CeleritasWorldRenderer.getInstanceOrNull();
        if (camera == null || renderer == null
            || renderer.getWorld() != mc.theWorld
            || renderer.getRenderSectionManager() == null
            || renderer.isInShadowPass()) return false;

        int x = MathHelper.floor_double(camera.posX) >> 4;
        int y = MathHelper.floor_double(camera.posY) >> 4;
        int z = MathHelper.floor_double(camera.posZ) >> 4;
        return renderer.isSectionReady(x, y, z) && (renderer.hasVisibleLayer(BlockRenderLayer.SOLID)
            || renderer.hasVisibleLayer(BlockRenderLayer.CUTOUT_MIPPED)
            || renderer.hasVisibleLayer(BlockRenderLayer.TRANSLUCENT));
    }
}
