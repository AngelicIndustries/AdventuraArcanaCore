package industries.angelic.adventuraarcanacore.mixins.early.minecraft;

import net.minecraft.client.renderer.EntityRenderer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import industries.angelic.adventuraarcanacore.compat.fluxloading.LoadingPause;

@Mixin(EntityRenderer.class)
public abstract class MixinLoadingCamera {

    // Skip both normal and smooth camera movement. Leave actual window focus alone.
    @ModifyExpressionValue(
        method = "updateCameraAndRender",
        at = @At(value = "FIELD", target = "Lnet/minecraft/client/Minecraft;inGameHasFocus:Z"),
        require = 1)
    private boolean adventuraarcanacore$holdCamera(boolean focused) {
        return focused && !LoadingPause.active();
    }

    // F1 otherwise suppresses the HUD event that advances and finishes FluxLoading.
    @ModifyExpressionValue(
        method = "updateCameraAndRender",
        at = @At(value = "FIELD", target = "Lnet/minecraft/client/settings/GameSettings;hideGUI:Z"),
        require = 1)
    private boolean adventuraarcanacore$drawOverlay(boolean hidden) {
        return hidden && !LoadingPause.active();
    }
}
