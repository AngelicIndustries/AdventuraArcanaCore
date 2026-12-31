package industries.angelic.adventuraarcanacore.compat.biomic;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.biome.BiomeGenBase;

import cpw.mods.fml.common.Loader;
import industries.angelic.biomic.api.BlockSubstitutes;

/**
 * In Biomic's worlds vanilla's vine is not generated: every vine, whoever writes it, becomes a Plant Mega Pack ivy with
 * the same faces, Swedish ivy where it is hot and wet, Japanese ivy elsewhere.
 */
final class PmpIvy {

    private PmpIvy() {}

    static void register(boolean vanillaVines, boolean preferredPlants) {
        if (!Loader.isModLoaded("plantmegapack")) return;
        Block japanese = find("plantmegapack:vineJapaneseIvy"), swedish = find("plantmegapack:vineSwedishIvy");
        if (japanese == null) return;
        BlockSubstitutes.Substitute ivy = (chunk, localX, localZ) -> {
            BiomeGenBase biome = chunk.getBiomeGenForWorldCoords(localX, localZ, chunk.worldObj.getWorldChunkManager());
            boolean humid = biome != null && biome.temperature >= 0.9F && biome.rainfall >= 0.8F;
            return humid && swedish != null ? swedish : japanese;
        };
        if (vanillaVines) BlockSubstitutes.register(Blocks.vine, BlockSubstitutes.Scope.ALWAYS, ivy);
        // BoP ivy grows on faces. PMP groundcoverIvy is a separate, horizontal plant.
        Block bop = find("BiomesOPlenty:ivy");
        if (preferredPlants && bop != null) BlockSubstitutes.register(bop, BlockSubstitutes.Scope.GENERATION, ivy);
    }

    private static Block find(String id) {
        Block block = Block.getBlockFromName(id);
        return block == null || block == Blocks.air ? null : block;
    }
}
