package industries.angelic.adventuraarcanacore.mixins.early.minecraft;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.WorldServer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.WrapWithCondition;

import industries.angelic.adventuraarcanacore.compat.fluxloading.LoadingServer;

@Mixin(MinecraftServer.class)
public abstract class MixinLoadingEntities {

    // WorldServer.tick still needs to populate chunks and run Supernova's lighting pass.
    @WrapWithCondition(
        method = "updateTimeLightAndEntities",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/WorldServer;updateEntities()V"),
        require = 1)
    private boolean adventuraarcanacore$waitForTerrain(WorldServer world) {
        EntityPlayerMP host = LoadingServer.host((MinecraftServer) (Object) this);
        if (host == null) return true;

        // In 1.7.10 onUpdate sends queued chunks. Player simulation runs separately in onUpdateEntity.
        if (host.worldObj == world && !host.loadedChunks.isEmpty()) host.onUpdate();
        return false;
    }
}
