package industries.angelic.adventuraarcanacore.giraffe;

import java.util.ArrayList;
import java.util.List;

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

    private GiraffeEntities() {}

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

    /** Every savanna; {@link EntityGiraffe#getCanSpawnHere()} keeps them to the Overworld. */
    static void addSpawns() {
        if (Config.giraffeSpawnWeight <= 0) return;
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
