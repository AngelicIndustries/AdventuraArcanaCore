package industries.angelic.adventuraarcanacore.mixins.early.minecraft;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.world.WorldSettings;

import org.lwjgl.opengl.Display;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import industries.angelic.adventuraarcanacore.compat.fluxloading.PanoramaPreview;
import industries.angelic.adventuraarcanacore.mixins.early.panoramaxxing.AccessorLoadingPanorama;
import industries.angelic.adventuraarcanacore.mixins.early.panoramaxxing.AccessorPanoramaRenderer;

@Mixin(Minecraft.class)
public abstract class MixinPanoramaPreview {

    @Inject(
        method = "launchIntegratedServer",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/server/integrated/IntegratedServer;getUserMessage()Ljava/lang/String;"),
        require = 1)
    private void adventuraarcanacore$record(String folder, String name, WorldSettings settings, CallbackInfo ci) {
        if (AccessorLoadingPanorama.adventuraarcanacore$isActive()
            && !AccessorPanoramaRenderer.adventuraarcanacore$customCamera()) {
            Minecraft mc = Minecraft.getMinecraft();
            PanoramaPreview
                .prepare(mc.displayWidth, mc.displayHeight, mc.gameSettings.limitFramerate, Minecraft.getSystemTime());
        }
    }

    @Inject(
        method = "loadWorld(Lnet/minecraft/client/multiplayer/WorldClient;Ljava/lang/String;)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/audio/SoundHandler;stopSounds()V"),
        require = 1)
    private void adventuraarcanacore$present(WorldClient world, String message, CallbackInfo ci) {
        if (world != null) PanoramaPreview.play();
        else PanoramaPreview.close();
    }

    @Inject(
        method = "runGameLoop",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/shader/Framebuffer;framebufferRender(II)V"),
        require = 1)
    private void adventuraarcanacore$handBack(CallbackInfo ci) {
        PanoramaPreview.beforePresent();
    }

    // Keep resize and input events moving while the game renders to the hidden drawable.
    @WrapOperation(
        method = "func_147120_f",
        at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/Display;update()V", remap = false),
        require = 1)
    private void adventuraarcanacore$display(Operation<Void> original) {
        if (PanoramaPreview.presenting()) Display.processMessages();
        else original.call();
    }

    @WrapMethod(method = "runGameLoop")
    private void adventuraarcanacore$recoverDisplay(Operation<Void> original) {
        try {
            original.call();
        } catch (RuntimeException | Error failure) {
            PanoramaPreview.close();
            throw failure;
        }
    }
}
