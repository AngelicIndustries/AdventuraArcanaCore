package industries.angelic.adventuraarcanacore.util;

import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

public final class SpawnHeights {

    private SpawnHeights() {}

    public static int surface(Entity mob) {
        return mob.worldObj.getHeightValue(MathHelper.floor_double(mob.posX), MathHelper.floor_double(mob.posZ));
    }

    public static int fireflyLimit(Entity firefly, int original) {
        return firefly.worldObj.provider.dimensionId == 0 ? surface(firefly) : original;
    }

    public static int jellyfishLimit(Entity jellyfish) {
        int x = MathHelper.floor_double(jellyfish.posX);
        int y = MathHelper.floor_double(jellyfish.posY);
        int z = MathHelper.floor_double(jellyfish.posZ);
        // Wild Mobs tests posY < surface - 8. Nine water blocks settle it even at fractional heights.
        int surface = y;
        while (surface - y < 9 && jellyfish.worldObj.getBlock(x, surface, z)
            .getMaterial() == Material.water) {
            surface++;
        }
        return surface - 8;
    }
}
