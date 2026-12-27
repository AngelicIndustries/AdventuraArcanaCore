package industries.angelic.adventuraarcanacore.gametest;

import net.minecraft.entity.EntityList;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.entity.projectile.EntitySnowball;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.Chunk;

import industries.angelic.adventuraarcanacore.compat.mobrewindmm.SeaNaga;
import industries.angelic.adventuraarcanacore.compat.projectzulu.RipperFinSpawning;
import industries.angelic.adventuraarcanacore.core.PatchSwitches;
import industries.angelic.behavioral.gametest.GameTest;
import industries.angelic.behavioral.gametest.TestContext;

public final class PackMobsGameTests {

    private PackMobsGameTests() {}

    @GameTest(description = "RipperFins use the same depth and collision check at both sea levels")
    public static void ripperFin(TestContext t) {
        World world = t.world();
        int x = MathHelper.floor_double(t.x(0));
        int z = MathHelper.floor_double(t.z(0));
        EntitySquid fish = new EntitySquid(world);
        EntityCow other = t.spawn(EntityCow::new, 4, 0);
        for (int top : new int[] { 63, 190 }) {
            for (int y = top - 20; y < top; y++) world.setBlock(x, y, z, Blocks.water);
            fish.setPosition(x + .5, top, z + .5);
            t.check(!RipperFinSpawning.canSpawn(fish), "above water");
            fish.setPosition(x + .5, top - 18, z + .5);
            t.check(!RipperFinSpawning.canSpawn(fish), "lower bound is exclusive");
            fish.setPosition(x + .5, top - 17.5, z + .5);
            t.check(RipperFinSpawning.canSpawn(fish), "inside the lower bound");
            fish.setPosition(x + .5, top - 1, z + .5);
            t.check(RipperFinSpawning.canSpawn(fish), "top water block");
            other.setPosition(fish.posX, fish.posY, fish.posZ);
            world.updateEntityWithOptionalForce(other, false);
            t.check(!RipperFinSpawning.canSpawn(fish), "occupied water");
            for (int y = top - 20; y < top; y++) world.setBlockToAir(x, y, z);
        }
        t.sequence()
            .succeed();
    }

    @GameTest(description = "Vanilla slimes need an open swamp surface, low light and moonlight")
    public static void swamp(TestContext t) {
        World world = t.world();
        int x = MathHelper.floor_double(t.x(0));
        int z = MathHelper.floor_double(t.z(0));
        byte[] biomes = world.getChunkFromBlockCoords(x, z)
            .getBiomeArray();
        int index = (z & 15) * 16 + (x & 15);
        byte old = biomes[index];
        long time = world.getWorldTime();
        int light = world.skylightSubtracted;
        t.onEnd(() -> {
            biomes[index] = old;
            world.setWorldTime(time);
            world.skylightSubtracted = light;
        });
        EntitySlime slime = new EntitySlime(world);
        boolean surface = PatchSwitches.enabled("swampSlimeSurface");
        for (int y : new int[] { 63, 190 }) {
            world.setBlock(x, y - 1, z, Blocks.grass);
            slime.setPosition(x + .5, y, z + .5);
            world.setWorldTime(18000);
            world.skylightSubtracted = 11;
            biomes[index] = (byte) BiomeGenBase.plains.biomeID;
            t.check(!canSpawn(slime), "plains");
            biomes[index] = (byte) BiomeGenBase.swampland.biomeID;
            t.check(canSpawn(slime) == (surface || y == 63), "full moon at " + y);
            // Forge tags the mutated swamp too. Vanilla compares only to the original biome.
            biomes[index] = (byte) (BiomeGenBase.swampland.biomeID + 128);
            t.check(canSpawn(slime) == surface, "Forge swamp at " + y);
            biomes[index] = (byte) BiomeGenBase.swampland.biomeID;
            world.setBlock(x, y + 5, z, Blocks.stone);
            t.check(canSpawn(slime) == (!surface && y == 63), "cave at " + y);
            world.setBlockToAir(x, y + 5, z);
            world.setWorldTime(4 * 24000 + 18000);
            t.check(!canSpawn(slime), "new moon");
            world.setWorldTime(6000);
            world.skylightSubtracted = 0;
            t.check(!canSpawn(slime), "daylight");
            world.setBlockToAir(x, y - 1, z);
        }
        t.sequence()
            .succeed();
    }

    @GameTest(description = "Even a slime chunk cannot spawn underground slimes")
    public static void underground(TestContext t) {
        World world = t.world();
        for (int i = 0; i < 256; i++) {
            Chunk chunk = world.getChunkFromChunkCoords((i & 15) - 8, (i >> 4) - 8);
            if (chunk.getRandomWithSeed(987234911L)
                .nextInt(10) != 0) continue;
            EntitySlime slime = new EntitySlime(world);
            slime.setPosition(chunk.xPosition * 16 + 8.5, 24, chunk.zPosition * 16 + 8.5);
            t.check(canSpawn(slime) != PatchSwitches.enabled("disableSlimeChunks"), "slime chunk");
            t.sequence()
                .succeed();
            return;
        }
        t.fail("no slime chunk found");
    }

    // The flat test world rejects three out of four attempts before the slime's own rolls.
    private static boolean canSpawn(EntitySlime slime) {
        slime.getRNG()
            .setSeed(1234);
        for (int i = 0; i < 512; i++) {
            if (slime.getCanSpawnHere()) return true;
        }
        return false;
    }

    @GameTest(description = "MM's English keys reach the mob, egg and death message")
    public static void seaNaga(TestContext t) {
        SeaNaga.installServerNames();
        EntityCow mob = new EntityCow(t.world()) {};
        EntityList.classToStringMapping.put(mob.getClass(), "mobrewindmm.naga");
        t.onEnd(() -> EntityList.classToStringMapping.remove(mob.getClass()));
        t.check("Sea Naga".equals(mob.getCommandSenderName()), "WAILA name");
        t.check("Sea Naga".equals(StatCollector.translateToLocal(mob.getCommandSenderName())), "indicator name");
        ItemStack egg = new ItemStack(new Item().setUnlocalizedName("mobrewindmm.spawn_egg_naga"));
        t.check("Spawn Sea Naga".equals(egg.getDisplayName()), "egg name");
        t.check(
            DamageSource.causeMobDamage(mob)
                .func_151519_b(new EntityCow(t.world()))
                .getUnformattedText()
                .contains("Sea Naga"),
            "death message");
        t.check(
            DamageSource.causeIndirectMagicDamage(new EntitySnowball(t.world()), mob)
                .func_151519_b(new EntityCow(t.world()))
                .getUnformattedText()
                .contains("Sea Naga"),
            "poison ball death message");
        mob.setCustomNameTag("Bob");
        t.check("Bob".equals(mob.getCommandSenderName()), "name tag");
        t.sequence()
            .succeed();
    }
}
