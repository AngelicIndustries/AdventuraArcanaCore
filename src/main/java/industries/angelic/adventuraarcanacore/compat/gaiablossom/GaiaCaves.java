package industries.angelic.adventuraarcanacore.compat.gaiablossom;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.IChunkProvider;

import cpw.mods.fml.common.IWorldGenerator;
import cpw.mods.fml.common.registry.GameRegistry;
import henrykado.gaiablossom.Config;
import henrykado.gaiablossom.quark.Quark;
import henrykado.gaiablossom.quark.world.UndergroundBiomeGenerator;
import henrykado.gaiablossom.quark.world.UndergroundBiomeIcy;
import henrykado.gaiablossom.util.BlockPos;

/** Biomic places ores without posting the vanilla dirt vein event that GaiaTweaks uses. */
public final class GaiaCaves implements IWorldGenerator {

    private final UndergroundBiomeGenerator[] normal;
    private final UndergroundBiomeGenerator[] tall;

    private GaiaCaves() {
        normal = new UndergroundBiomeGenerator[Quark.undergroundBiomes.size()];
        tall = new UndergroundBiomeGenerator[normal.length];
        for (int i = 0; i < normal.length; i++) {
            UndergroundBiomeGenerator generator = Quark.undergroundBiomes.get(i);
            normal[i] = adapt(generator, 0);
            // Biomic's 512-block layout lifts the terrain and sea level by 128 blocks.
            tall[i] = adapt(generator, 128);
        }
    }

    public static void register() {
        // Decorate after other mods have placed their veins, while the surrounding chunks are still available.
        if (Config.undergroundBiomes) GameRegistry.registerWorldGenerator(new GaiaCaves(), Integer.MAX_VALUE);
    }

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world, IChunkProvider generator,
        IChunkProvider provider) {
        if (world.isRemote || world.provider.dimensionId != 0
            || !"biomic".equals(
                world.getWorldInfo()
                    .getTerrainType()
                    .getWorldTypeName()))
            return;
        for (UndergroundBiomeGenerator cave : world.getHeight() == 512 ? tall : normal) {
            cave.generate(chunkX, chunkZ, world);
        }
    }

    private static UndergroundBiomeGenerator adapt(UndergroundBiomeGenerator source, int shift) {
        return new UndergroundBiomeGenerator(
            source.biome instanceof UndergroundBiomeIcy ? new SurfaceIce() : source.biome,
            source.rarity,
            source.minXSize,
            source.minYSize,
            source.minZSize,
            source.xVariation,
            source.yVariation,
            source.zVariation,
            source.minY + shift,
            source.maxY + shift,
            source.types) {

            @Override
            public boolean shouldOffset() {
                // Ice coats this chunk after ore placement. Trees and spider nests need the vanilla border.
                return !(biome instanceof SurfaceIce);
            }

            @Override
            public boolean isSourceValid(World world, BlockPos pos) {
                // Source positions can be several chunks away. Sample Biomic without loading those chunks.
                BiomeGenBase surface = world.getWorldChunkManager()
                    .getBiomeGenAt(pos.x, pos.z);
                return (types.isEmpty() || biomeTypeIntersectCheck(types, surface)) && biome.isValidBiome(surface);
            }

            @Override
            public long modifyWorldSeed(long seed) {
                // GaiaTweaks derives the seed from the biome class name. Keep the original cave locations.
                return source.modifyWorldSeed(seed);
            }
        };
    }

    private static final class SurfaceIce extends UndergroundBiomeIcy {

        @Override
        public boolean isWall(World world, int x, int y, int z, Block block) {
            // The wall check reads adjacent blocks. Don't generate a neighbor just to look at its edge.
            if ((x & 15) == 0 && !world.blockExists(x - 1, y, z)) return false;
            if ((z & 15) == 0 && !world.blockExists(x, y, z - 1)) return false;
            return super.isWall(world, x, y, z, block);
        }

        @Override
        public void fillInside(World world, int x, int y, int z, Block block) {
            // Only coat exposed floors, walls and ceilings. Leave buried stone available to ore generators.
        }
    }
}
