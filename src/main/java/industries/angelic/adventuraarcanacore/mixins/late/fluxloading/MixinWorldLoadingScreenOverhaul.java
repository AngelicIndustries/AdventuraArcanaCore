package industries.angelic.adventuraarcanacore.mixins.late.fluxloading;

import java.awt.image.BufferedImage;
import java.nio.IntBuffer;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;

import industries.angelic.adventuraarcanacore.compat.fluxloading.ScreenshotFit;

@Pseudo
@Mixin(targets = "com.tttsaurus.fluxloading.core.WorldLoadingScreenOverhaul", remap = false)
public abstract class MixinWorldLoadingScreenOverhaul {

    @Unique
    private static final IntBuffer adventuraarcanacore$viewport = BufferUtils.createIntBuffer(16);
    @Unique
    private static ScreenshotFit adventuraarcanacore$screenshot;

    // FluxLoading reuses the two crop dimensions for the pixel buffer, row stride and texture upload.
    @WrapOperation(
        method = "tryReadFromLocalLast",
        at = @At(
            value = "INVOKE",
            target = "Lcom/tttsaurus/fluxloading/util/ScreenshotHelper;scaleAndCropToResolution(Ljava/awt/image/BufferedImage;II)Ljava/awt/image/BufferedImage;"),
        require = 1)
    private static BufferedImage adventuraarcanacore$keepFrame(BufferedImage image, int width, int height,
        Operation<BufferedImage> original, @Local(ordinal = 0) LocalIntRef targetWidth,
        @Local(ordinal = 1) LocalIntRef targetHeight) {
        targetWidth.set(image.getWidth());
        targetHeight.set(image.getHeight());
        adventuraarcanacore$screenshot = new ScreenshotFit(image.getWidth(), image.getHeight());
        return image;
    }

    // Only the fullscreen triangle uses the expanded viewport. Leave the loading title and HUD alone.
    @WrapOperation(
        method = "drawOverlay(D)V",
        at = @At(
            value = "INVOKE",
            target = "Lcom/tttsaurus/fluxloading/core/WorldLoadingScreenOverhaul;triggerShader()V"),
        require = 1)
    private static void adventuraarcanacore$fitFrame(Operation<Void> original) {
        ScreenshotFit fit = adventuraarcanacore$screenshot;
        if (fit == null) {
            original.call();
            return;
        }
        IntBuffer viewport = adventuraarcanacore$viewport;
        viewport.clear();
        GL11.glGetInteger(GL11.GL_VIEWPORT, viewport);
        int x = viewport.get(0);
        int y = viewport.get(1);
        int width = viewport.get(2);
        int height = viewport.get(3);
        fit.cover(width, height);
        if (fit.width == width && fit.height == height) {
            original.call();
            return;
        }
        GL11.glViewport(x + (width - fit.width) / 2, y + (height - fit.height) / 2, fit.width, fit.height);
        try {
            original.call();
        } finally {
            GL11.glViewport(x, y, width, height);
        }
    }
}
