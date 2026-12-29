package industries.angelic.adventuraarcanacore.mixins.early.panoramaxxing;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.shader.Framebuffer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

import industries.angelic.adventuraarcanacore.compat.fluxloading.PanoramaPreview;

@Pseudo
@Mixin(targets = "industries.angelic.panoramaxxing.client.LoadingPanorama", remap = false)
public abstract class MixinLoadingPreview {

    @Shadow
    private static GuiScreen menu;
    @Shadow
    private static Framebuffer scene;
    @Shadow
    private static long lastFrame;

    // Panoramaxxing added a fade parameter. Use the same arguments for the preview and the real frame.
    @WrapMethod(method = "draw(Z)V", require = 0, remap = false)
    private static void aac$draw(boolean fadeOut, Operation<Void> draw) {
        aac$sample(draw, fadeOut);
        draw.call(fadeOut);
    }

    @WrapMethod(method = "draw()V", require = 0, remap = false)
    private static void aac$drawLegacy(Operation<Void> draw) {
        aac$sample(draw);
        draw.call();
    }

    // Only vanilla's skybox uses lastFrame. Leave menus with their own animation clocks alone.
    @Unique
    private static void aac$sample(Operation<Void> draw, Object... args) {
        if (scene == null || !(menu instanceof GuiMainMenu)) return;
        long offset = PanoramaPreview.nextSample(Minecraft.getSystemTime());
        if (offset < 0) return;
        lastFrame -= offset;
        try {
            draw.call(args);
            PanoramaPreview.capture(scene.framebufferObject, scene.framebufferWidth, scene.framebufferHeight);
        } finally {
            lastFrame += offset;
        }
    }

    @Inject(method = "releaseBuffers", at = @At("HEAD"), require = 1)
    private static void adventuraarcanacore$release(CallbackInfo ci) {
        PanoramaPreview.close();
    }
}
