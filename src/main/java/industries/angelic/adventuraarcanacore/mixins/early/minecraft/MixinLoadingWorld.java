package industries.angelic.adventuraarcanacore.mixins.early.minecraft;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.WorldServer;
import net.minecraft.world.storage.WorldInfo;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import industries.angelic.adventuraarcanacore.compat.fluxloading.LoadingServer;

@Mixin(WorldServer.class)
public abstract class MixinLoadingWorld {

    @Shadow
    @Final
    private MinecraftServer mcServer;

    // Leave WorldServer.tick running for PlayerManager, Hodgepodge and Supernova's lighting pass.
    @WrapWithCondition(
        method = "tick",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/storage/WorldInfo;incrementTotalWorldTime(J)V"),
        require = 1)
    private boolean adventuraarcanacore$advanceClock(WorldInfo info, long time) {
        return LoadingServer.host(mcServer) == null;
    }

    // Vanilla consults doDaylightCycle and doMobSpawning here. Never write to the world's rules.
    @ModifyExpressionValue(
        method = "tick",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/GameRules;getGameRuleBooleanValue(Ljava/lang/String;)Z"),
        require = 1)
    private boolean adventuraarcanacore$daylightAndSpawning(boolean enabled) {
        return enabled && LoadingServer.host(mcServer) == null;
    }

    @WrapOperation(
        method = "tick",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/WorldServer;tickUpdates(Z)Z"),
        require = 1)
    private boolean adventuraarcanacore$scheduledBlocks(WorldServer world, boolean all, Operation<Boolean> original) {
        return LoadingServer.host(mcServer) == null && original.call(world, all);
    }

    // Includes random ticks, lightning, ice and snow. Only prepare the chunks waiting to be sent.
    @WrapWithCondition(
        method = "tick",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/WorldServer;func_147456_g()V"),
        require = 1)
    private boolean adventuraarcanacore$prepareTerrain(WorldServer world) {
        return LoadingServer.tickBlocks(world);
    }

    @Inject(method = "updateWeather", at = @At("HEAD"), cancellable = true, require = 1)
    private void adventuraarcanacore$holdWeather(CallbackInfo ci) {
        if (LoadingServer.host(mcServer) != null) ci.cancel();
    }
}
