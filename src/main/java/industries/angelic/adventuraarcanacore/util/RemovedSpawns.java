package industries.angelic.adventuraarcanacore.util;

import java.util.List;

import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.world.biome.BiomeGenBase;

import industries.angelic.adventuraarcanacore.AdventuraArcanaCore;

/** Takes the creatures in Config.removedSpawns out of every biome's natural spawns. */
public final class RemovedSpawns {

    private RemovedSpawns() {}

    public static void apply(String[] names) {
        for (String name : names) {
            Class<?> type = (Class<?>) EntityList.stringToClassMapping.get(name.trim());
            if (type == null || !EntityLiving.class.isAssignableFrom(type)) {
                AdventuraArcanaCore.LOG.warn("removedSpawns: no creature is called {}", name);
                continue;
            }
            int removed = 0;
            for (BiomeGenBase biome : BiomeGenBase.getBiomeGenArray()) {
                if (biome == null) continue;
                // Creature types other mods add have no list in most biomes, so FML's removeSpawn would crash on them
                for (EnumCreatureType kind : EnumCreatureType.values()) {
                    List<BiomeGenBase.SpawnListEntry> spawns = biome.getSpawnableList(kind);
                    if (spawns == null) continue;
                    int before = spawns.size();
                    spawns.removeIf(entry -> entry.entityClass == type);
                    removed += before - spawns.size();
                }
            }
            AdventuraArcanaCore.LOG.info("removedSpawns: took {} out of {} biome spawn lists", name, removed);
        }
    }
}
