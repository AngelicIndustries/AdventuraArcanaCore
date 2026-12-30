package industries.angelic.adventuraarcanacore.compat.fluxloading;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.server.management.ServerConfigurationManager;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;

public final class LoadingServer {

    private LoadingServer() {}

    /** Keep the chunk readiness step normally buried in WorldServer's random block tick loop. */
    public static boolean tickBlocks(WorldServer world) {
        EntityPlayerMP player = host(world.func_73046_m());
        if (player == null) return true;
        if (player.worldObj == world) {
            for (ChunkCoordIntPair pos : player.loadedChunks) {
                if (pos == null || !world.getChunkProvider()
                    .chunkExists(pos.chunkXPos, pos.chunkZPos)) continue;
                Chunk chunk = world.getChunkFromChunkCoords(pos.chunkXPos, pos.chunkZPos);
                if (!chunk.func_150802_k()) chunk.func_150804_b(false);
            }
        }
        return false;
    }

    /** Server thread only. Leave login, dedicated servers and open LAN worlds alone. */
    public static EntityPlayerMP host(MinecraftServer server) {
        if (!LoadingPause.active() || !(server instanceof IntegratedServer integrated) || integrated.getPublic())
            return null;
        ServerConfigurationManager manager = server.getConfigurationManager();
        if (manager == null || manager.playerEntityList.size() != 1) return null;
        return manager.playerEntityList.get(0);
    }
}
