package industries.angelic.adventuraarcanacore.compat.betterfoliage;

import net.minecraft.block.Block;
import net.minecraft.world.IBlockAccess;

import cpw.mods.fml.common.registry.GameRegistry;

/** Resolve both blocks on the first tuft draw, after SaltyMod has registered its overlay. */
public final class SaltGrassTint {

    private static final Block SALT_GRASS = GameRegistry.findBlock("saltymod", "salt_grass");
    private static final Block GRASS_TOP = GameRegistry.findBlock("saltymod", "grass_top");

    private SaltGrassTint() {}

    public static int color(int fallback, Block block, IBlockAccess world, int x, int y, int z) {
        if (block != SALT_GRASS || GRASS_TOP == null) return fallback;
        return GRASS_TOP.colorMultiplier(world, x, y, z);
    }
}
