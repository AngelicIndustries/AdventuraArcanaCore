package industries.angelic.adventuraarcanacore.mixins.early.minecraft;

import net.minecraft.client.multiplayer.WorldClient;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.WrapWithCondition;

import industries.angelic.adventuraarcanacore.compat.fluxloading.LoadingPause;

@Mixin(WorldClient.class)
public abstract class MixinLoadingWorldClient {

    // Keep incoming server time packets authoritative while the terrain is being assembled.
    @WrapWithCondition(
        method = "tick",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/WorldClient;func_82738_a(J)V"),
        require = 1)
    private boolean adventuraarcanacore$advanceClock(WorldClient world, long time) {
        return !LoadingPause.holdingWorld();
    }

    @WrapWithCondition(
        method = "tick",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/WorldClient;setWorldTime(J)V"),
        require = 1)
    private boolean adventuraarcanacore$advanceDay(WorldClient world, long time) {
        return !LoadingPause.holdingWorld();
    }
}
