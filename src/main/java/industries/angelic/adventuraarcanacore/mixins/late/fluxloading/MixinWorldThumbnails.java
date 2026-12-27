package industries.angelic.adventuraarcanacore.mixins.late.fluxloading;

import java.awt.image.BufferedImage;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

@Pseudo
@Mixin(targets = "com.tttsaurus.fluxloading.core.WorldLoadingScreenOverhaul", remap = false)
public abstract class MixinWorldThumbnails {

    // trySaveToLocal skips a null image. Leave the separate full-screen capture intact.
    @WrapOperation(
        method = "onRenderWorldLast",
        at = @At(
            value = "INVOKE",
            target = "Lcom/tttsaurus/fluxloading/util/ScreenshotHelper;scaleAndCropToResolution(Ljava/awt/image/BufferedImage;II)Ljava/awt/image/BufferedImage;"),
        require = 1)
    private BufferedImage adventuraarcanacore$thumbnail(BufferedImage image, int width, int height,
        Operation<BufferedImage> original) {
        return AccessorFluxLoadingConfig.adventuraarcanacore$thumbnailsEnabled() ? original.call(image, width, height)
            : null;
    }
}
