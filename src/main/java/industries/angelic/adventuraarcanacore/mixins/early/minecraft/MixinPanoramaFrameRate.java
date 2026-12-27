package industries.angelic.adventuraarcanacore.mixins.early.minecraft;

import net.minecraft.client.Minecraft;
import net.minecraft.world.WorldSettings;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import industries.angelic.adventuraarcanacore.mixins.early.panoramaxxing.AccessorLoadingPanorama;

// Apply after Hodgepodge's fixed 34 ms delay. Minecraft already renders on every loop iteration.
@Mixin(value = Minecraft.class, priority = 1100)
public abstract class MixinPanoramaFrameRate {

    @Unique
    private long adventuraarcanacore$frameStart;

    @Inject(
        method = "launchIntegratedServer",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/server/integrated/IntegratedServer;getUserMessage()Ljava/lang/String;"),
        require = 1)
    private void adventuraarcanacore$beginFrame(String folder, String name, WorldSettings settings, CallbackInfo ci) {
        adventuraarcanacore$frameStart = System.nanoTime();
    }

    @ModifyArg(
        method = "launchIntegratedServer",
        at = @At(value = "INVOKE", target = "Ljava/lang/Thread;sleep(J)V", remap = false),
        require = 1)
    private long adventuraarcanacore$pacePanorama(long delay) {
        if (!AccessorLoadingPanorama.adventuraarcanacore$isActive()) return delay;
        int limit = Minecraft.getMinecraft().gameSettings.limitFramerate;
        int fps = limit > 0 ? Math.min(limit, 60) : 60;
        long remaining = 1_000_000_000L / fps - (System.nanoTime() - adventuraarcanacore$frameStart);
        return Math.max(0, remaining / 1_000_000L);
    }
}
