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

    @Shadow
    public static void draw() {
        throw new AssertionError();
    }

    @Unique
    private static boolean adventuraarcanacore$sampling;

    // Only vanilla's skybox uses lastFrame. Leave menus with their own animation clocks alone.
    @Inject(method = "draw", at = @At("HEAD"), require = 1)
    private static void adventuraarcanacore$sample(CallbackInfo ci) {
        if (adventuraarcanacore$sampling || scene == null || !(menu instanceof GuiMainMenu)) return;
        long offset = PanoramaPreview.nextSample(Minecraft.getSystemTime());
        if (offset < 0) return;
        adventuraarcanacore$sampling = true;
        lastFrame -= offset;
        try {
            draw();
            PanoramaPreview.capture(scene.framebufferObject, scene.framebufferWidth, scene.framebufferHeight);
        } finally {
            lastFrame += offset;
            adventuraarcanacore$sampling = false;
        }
    }

    @Inject(method = "releaseBuffers", at = @At("HEAD"), require = 1)
    private static void adventuraarcanacore$release(CallbackInfo ci) {
        PanoramaPreview.close();
    }
}
