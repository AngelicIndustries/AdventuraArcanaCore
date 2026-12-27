package industries.angelic.adventuraarcanacore.mixins.late.etfuturum;

import net.minecraft.client.Minecraft;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import ganymedes01.etfuturum.client.loading.LoadingScreenBackgroundRenderer;
import ganymedes01.etfuturum.client.loading.LoadingScreenRenderer;
import industries.angelic.adventuraarcanacore.compat.fluxloading.FluxBackground;
import industries.angelic.adventuraarcanacore.compat.loading.LoadingView;
import industries.angelic.adventuraarcanacore.compat.loading.WorldProgress;
import industries.angelic.adventuraarcanacore.mixins.late.fluxloading.AccessorWorldLoadingScreen;

@Mixin(value = LoadingScreenRenderer.class, remap = false)
public abstract class MixinLoadingScreenRenderer {

    @Inject(method = "render", at = @At("HEAD"), cancellable = true, require = 1)
    private void adventuraarcanacore$info(CallbackInfo ci) {
        if (WorldProgress.active() && FluxBackground.available()) {
            AccessorWorldLoadingScreen.adventuraarcanacore$drawBackground();
            LoadingView.render(Minecraft.getMinecraft());
            ci.cancel();
        }
    }

    @WrapOperation(
        method = "render",
        at = @At(
            value = "INVOKE",
            target = "Lganymedes01/etfuturum/client/loading/LoadingScreenBackgroundRenderer;render(Lnet/minecraft/client/Minecraft;II)V"),
        require = 1)
    private void adventuraarcanacore$background(LoadingScreenBackgroundRenderer renderer, Minecraft mc, int width,
        int height, Operation<Void> original) {
        if (FluxBackground.available()) {
            AccessorWorldLoadingScreen.adventuraarcanacore$drawBackground();
        } else {
            original.call(renderer, mc, width, height);
        }
    }

    // Both the grid and the subtitle position depend on this check.
    @ModifyExpressionValue(
        method = "render",
        at = @At(
            value = "INVOKE",
            target = "Lganymedes01/etfuturum/client/loading/LoadingScreenSnapshot;hasChunkSnapshot()Z"),
        require = 2)
    private boolean adventuraarcanacore$showGrid(boolean hasGrid) {
        return hasGrid && !FluxBackground.available();
    }
}
