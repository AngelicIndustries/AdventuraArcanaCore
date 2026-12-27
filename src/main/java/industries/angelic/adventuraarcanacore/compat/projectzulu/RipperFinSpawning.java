package industries.angelic.adventuraarcanacore.compat.projectzulu;

import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public final class RipperFinSpawning {

    private RipperFinSpawning() {}

    public static boolean canSpawn(Entity fish) {
        World world = fish.worldObj;
        int x = MathHelper.floor_double(fish.posX);
        int y = MathHelper.floor_double(fish.posY);
        int z = MathHelper.floor_double(fish.posZ);
        // Zulu tests posY > surface - 18 and posY < surface. Stop as soon as the water is too deep.
        int surface = y;
        while (world.getBlock(x, surface, z)
            .getMaterial() == Material.water) {
            if (++surface - fish.posY >= 18) return false;
        }
        return surface > y && world.checkNoEntityCollision(fish.boundingBox);
    }
}
