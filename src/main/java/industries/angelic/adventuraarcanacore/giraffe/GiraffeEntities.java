package industries.angelic.adventuraarcanacore.giraffe;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeDictionary.Type;

import cpw.mods.fml.common.registry.EntityRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import industries.angelic.adventuraarcanacore.AdventuraArcanaCore;
import industries.angelic.adventuraarcanacore.Config;
import industries.angelic.behavioral.entity.ItemMobSpawnEgg;
import industries.angelic.behavioral.host.Replacements;

/** Registers the giraffe, its egg and its spawns; only called when {@link Giraffes#enabled()}. */
final class GiraffeEntities {

    private static final int GIRAFFE_ID = 0;

    private static Function<Class<?>, Predicate<EntityLiving>> rules = type -> null;

    private GiraffeEntities() {}

    // Older Behavioral releases have no spawn API. Bind once, before other spawners copy the biome lists.
    @SuppressWarnings("unchecked")
    private static void loadSpawnRules() {
        try {
            Class<?> api = Class.forName("industries.angelic.behavioral.entity.NaturalSpawns");
            rules = (Function<Class<?>, Predicate<EntityLiving>>) api
                .getMethod("configure", String.class, Class[].class, Class[].class, Class[].class)
                .invoke(
                    null,
                    AdventuraArcanaCore.MODID,
                    new Class<?>[] { EntityGiraffe.class },
                    new Class<?>[0],
                    new Class<?>[0]);
        } catch (ClassNotFoundException older) {
            // Keep the original savanna spawning rules.
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot configure giraffe spawning", e);
        }
    }

    static Predicate<EntityLiving> spawnOverride() {
        return rules.apply(EntityGiraffe.class);
    }

    static void register() {
        EntityRegistry
            .registerModEntity(EntityGiraffe.class, "giraffe", GIRAFFE_ID, AdventuraArcanaCore.instance, 80, 3, true);
        Replacements.own(AdventuraArcanaCore.MODID + ".giraffe", EntityGiraffe.class, EntityGiraffe.BEHAVIOR);
        ItemMobSpawnEgg egg = new ItemMobSpawnEgg(
            AdventuraArcanaCore.MODID,
            "giraffe",
            0xE3C07A,
            0x7A4A22,
            EntityGiraffe::new,
            () -> true);
        GameRegistry.registerItem(egg, "spawn_egg_giraffe");
        egg.registerDispenserBehavior();
    }

    /** Built-in spawning uses Overworld savannas. */
    static void addSpawns() {
        loadSpawnRules();
        if (spawnOverride() != null || Config.giraffeSpawnWeight <= 0) return;
        List<BiomeGenBase> biomes = new ArrayList<>();
        for (BiomeGenBase biome : BiomeDictionary.getBiomesForType(Type.SAVANNA)) {
            if (biome != null && !BiomeDictionary.isBiomeOfType(biome, Type.NETHER)
                && !BiomeDictionary.isBiomeOfType(biome, Type.END)) biomes.add(biome);
        }
        EntityRegistry.addSpawn(
            EntityGiraffe.class,
            Config.giraffeSpawnWeight,
            1,
            3,
            EnumCreatureType.creature,
            biomes.toArray(new BiomeGenBase[0]));
    }
}
