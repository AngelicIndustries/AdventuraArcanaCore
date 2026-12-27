package industries.angelic.adventuraarcanacore.gametest;

import net.minecraft.entity.passive.EntityBat;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.DimensionManager;

import industries.angelic.adventuraarcanacore.core.PatchSwitches;
import industries.angelic.adventuraarcanacore.util.SpawnHeights;
import industries.angelic.behavioral.gametest.GameTest;
import industries.angelic.behavioral.gametest.TestContext;

public final class SpawnHeightGameTests {

    private SpawnHeightGameTests() {}

    @GameTest(description = "Bats need overhead cover and low light at either terrain height")
    public static void bats(TestContext t) {
        World world = t.world();
        int x = MathHelper.floor_double(t.x(0));
        int z = MathHelper.floor_double(t.z(0));
        int light = world.skylightSubtracted;
        t.onEnd(() -> world.skylightSubtracted = light);
        world.skylightSubtracted = 15;
        boolean relative = PatchSwitches.enabled("batSpawnHeight");
        EntityBat bat = new EntityBat(world);
        for (int top : new int[] { 63, 190 }) {
            int y = top - 32;
            bat.setPosition(x + .5, y, z + .5);
            t.check(canSpawn(bat) == (!relative && top == 63), "open sky at " + y);
            world.setBlock(x, top - 1, z, Blocks.stone);
            t.check(canSpawn(bat) == (relative || top == 63), "dark cave at " + y);
            world.setBlock(x + 1, y, z, Blocks.glowstone);
            t.check(!canSpawn(bat), "lit cave at " + y);
            world.setBlockToAir(x + 1, y, z);
            bat.setPosition(x + .5, top, z + .5);
            t.check(!canSpawn(bat), "on the surface at " + top);
            world.setBlockToAir(x, top - 1, z);
        }
        t.sequence()
            .succeed();
    }

    private static boolean canSpawn(EntityBat bat) {
        bat.getRNG()
            .setSeed(1234);
        for (int i = 0; i < 64; i++) {
            if (bat.getCanSpawnHere()) return true;
        }
        return false;
    }

    @GameTest(description = "Only Overworld mobile fireflies use the local surface")
    public static void fireflies(TestContext t) {
        World world = t.world();
        int x = MathHelper.floor_double(t.x(0));
        int z = MathHelper.floor_double(t.z(0));
        EntityBat flyer = new EntityBat(world);
        for (int top : new int[] { 63, 190 }) {
            world.setBlock(x, top - 1, z, Blocks.stone);
            flyer.setPosition(x + .5, top - 20, z + .5);
            t.check(SpawnHeights.fireflyLimit(flyer, 63) == top, "Overworld surface at " + top);
            world.setBlockToAir(x, top - 1, z);
        }
        EntityBat elsewhere = new EntityBat(DimensionManager.getWorld(-1));
        t.check(SpawnHeights.fireflyLimit(elsewhere, 63) == 63, "other dimensions keep their limit");
        t.sequence()
            .succeed();
    }

    @GameTest(description = "Squid keep their strict depth band and reject occupied water")
    public static void squid(TestContext t) {
        World world = t.world();
        int x = MathHelper.floor_double(t.x(0));
        int z = MathHelper.floor_double(t.z(0));
        EntitySquid squid = new EntitySquid(world);
        EntityCow other = t.spawn(EntityCow::new, 4, 0);
        boolean relative = PatchSwitches.enabled("squidSpawnDepth");
        for (int top : new int[] { 63, 190 }) {
            for (int y = top - 20; y < top; y++) world.setBlock(x, y, z, Blocks.water);
            squid.setPosition(x + .5, top - 18, z + .5);
            t.check(!squid.getCanSpawnHere(), "18 blocks down at " + top);
            squid.setPosition(x + .5, top - 17.5, z + .5);
            t.check(squid.getCanSpawnHere() == (relative || top == 63), "inside lower bound at " + top);
            squid.setPosition(x + .5, top, z + .5);
            t.check(!squid.getCanSpawnHere(), "above water at " + top);
            squid.setPosition(x + .5, top - 1, z + .5);
            t.check(squid.getCanSpawnHere() == (relative || top == 63), "top water block at " + top);
            other.setPosition(squid.posX, squid.posY, squid.posZ);
            world.updateEntityWithOptionalForce(other, false);
            t.check(!squid.getCanSpawnHere(), "occupied water at " + top);
            for (int y = top - 20; y < top; y++) world.setBlockToAir(x, y, z);
        }
        t.sequence()
            .succeed();
    }

    @GameTest(description = "Wild Mobs jellyfish need more than eight blocks of continuous water")
    public static void jellyfish(TestContext t) {
        World world = t.world();
        int x = MathHelper.floor_double(t.x(0));
        int z = MathHelper.floor_double(t.z(0));
        EntitySquid fish = new EntitySquid(world);
        for (int top : new int[] { 63, 190 }) {
            for (int y = top - 20; y < top; y++) world.setBlock(x, y, z, Blocks.water);
            fish.setPosition(x + .5, top - 8, z + .5);
            t.check(fish.posY >= SpawnHeights.jellyfishLimit(fish), "eight blocks down at " + top);
            fish.setPosition(x + .5, top - 8.5, z + .5);
            t.check(fish.posY < SpawnHeights.jellyfishLimit(fish), "just deep enough at " + top);
            fish.setPosition(x + .5, top - 20, z + .5);
            t.check(fish.posY < SpawnHeights.jellyfishLimit(fish), "deep water at " + top);
            world.setBlock(x, top - 16, z, Blocks.stone);
            t.check(fish.posY >= SpawnHeights.jellyfishLimit(fish), "interrupted water at " + top);
            for (int y = top - 20; y < top; y++) world.setBlockToAir(x, y, z);
        }
        t.sequence()
            .succeed();
    }
}
