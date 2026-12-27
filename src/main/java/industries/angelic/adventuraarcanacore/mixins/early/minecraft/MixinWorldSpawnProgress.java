package industries.angelic.adventuraarcanacore.mixins.early.minecraft;

import net.minecraft.server.MinecraftServer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import industries.angelic.adventuraarcanacore.compat.loading.WorldProgress;
import industries.angelic.adventuraarcanacore.compat.loading.WorldProgress.Stage;

@Mixin(MinecraftServer.class)
public abstract class MixinWorldSpawnProgress {

    @Inject(method = "initialWorldChunkLoad", at = @At("HEAD"), require = 1)
    private void adventuraarcanacore$spawn(CallbackInfo ci) {
        WorldProgress.task(Stage.SPAWN, "Preparing spawn chunks", WorldProgress.SPAWN_CHUNKS);
    }

    @Inject(
        method = "initialWorldChunkLoad",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/gen/ChunkProviderServer;loadChunk(II)Lnet/minecraft/world/chunk/Chunk;",
            shift = At.Shift.AFTER),
        require = 1)
    private void adventuraarcanacore$chunk(CallbackInfo ci) {
        WorldProgress.advance(Stage.SPAWN);
    }

    @Inject(method = "initialWorldChunkLoad", at = @At("RETURN"), require = 1)
    private void adventuraarcanacore$mods(CallbackInfo ci) {
        WorldProgress.stage(Stage.MODS);
    }
}
