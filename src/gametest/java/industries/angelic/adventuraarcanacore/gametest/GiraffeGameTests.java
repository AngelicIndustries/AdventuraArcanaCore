package industries.angelic.adventuraarcanacore.gametest;

import net.minecraft.entity.EntityList;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import industries.angelic.adventuraarcanacore.giraffe.EntityGiraffe;
import industries.angelic.behavioral.gametest.CrowdCost;
import industries.angelic.behavioral.gametest.GameTest;
import industries.angelic.behavioral.gametest.TestContext;
import industries.angelic.behavioral.gametest.TestPlayer;

/** The giraffe: running from harm, coming to food, breeding, its calf, saving, and what a herd costs. */
public final class GiraffeGameTests {

    private GiraffeGameTests() {}

    private static EntityGiraffe spawn(TestContext t, double dx, double dz) {
        EntityGiraffe giraffe = t.spawn(EntityGiraffe::new, dx, dz);
        t.always(
            "its brain runs",
            () -> !t.brain(giraffe)
                .hasFailed());
        t.always(
            "nothing but its motor moves it",
            () -> t.brain(giraffe)
                .foreignWrites() == 0);
        return giraffe;
    }

    private static TestPlayer holding(TestPlayer player, Item item) {
        player.entity().inventory
            .setInventorySlotContents(player.entity().inventory.currentItem, new ItemStack(item, 64));
        return player;
    }

    @GameTest(timeout = 400, description = "a giraffe hit by a player runs off, playing its run, then calms down")
    public static void giraffeRunsWhenHurt(TestContext t) {
        TestPlayer player = t.player("Poacher", 0, 0);
        EntityGiraffe giraffe = spawn(t, 3, 0);
        boolean[] ran = new boolean[1];
        t.always("it is watched", () -> {
            ran[0] |= giraffe.isRunning();
            return true;
        });
        t.sequence()
            .waitTicks(5)
            .then(() -> player.attack(giraffe))
            .waitUntil("it is 10 blocks off", () -> player.distanceTo(giraffe) > 10, 150)
            .then(() -> t.check(ran[0], "it never ran"))
            .waitUntil("it calms down and walks again", () -> !giraffe.isRunning(), 200)
            .succeed();
    }

    @GameTest(timeout = 300, description = "a giraffe comes to a player holding a hay bale")
    public static void giraffeComesToHay(TestContext t) {
        TestPlayer player = holding(t.player("Keeper", 0, 0), Item.getItemFromBlock(Blocks.hay_block));
        EntityGiraffe giraffe = spawn(t, 7, 0);
        t.sequence()
            .waitUntil("it comes within 4 blocks", () -> player.distanceTo(giraffe) < 4, 250)
            .succeed();
    }

    @GameTest(timeout = 600, description = "two giraffes fed hay bales have a calf, which stays by them")
    public static void giraffesBreedOnHay(TestContext t) {
        TestPlayer player = holding(t.player("Keeper", 0, -6), Item.getItemFromBlock(Blocks.hay_block));
        EntityGiraffe a = spawn(t, -2, 0), b = spawn(t, 2, 0);
        EntityGiraffe[] calf = new EntityGiraffe[1];
        t.sequence()
            .waitTicks(5)
            .then(() -> {
                t.check(a.interact(player.entity()) && b.interact(player.entity()), "they didn't take the hay");
                t.check(a.isInLove() && b.isInLove(), "the hay didn't ready them");
            })
            .waitUntil("a calf is born", () -> {
                for (Object o : t.world()
                    .getEntitiesWithinAABB(EntityGiraffe.class, a.boundingBox.expand(16, 8, 16))) {
                    if (((EntityGiraffe) o).isChild()) calf[0] = (EntityGiraffe) o;
                }
                return calf[0] != null;
            }, 400)
            .then(() -> {
                t.onEnd(calf[0]::setDead);
                t.check(calf[0].height < 3, "the calf is as tall as its parents");
            })
            .waitTicks(100)
            .then(
                () -> t.check(
                    Math.min(calf[0].getDistanceToEntity(a), calf[0].getDistanceToEntity(b)) < 10,
                    "the calf wandered off"))
            .succeed();
    }

    @GameTest(timeout = 200, description = "an apple grows a calf, and a calf saved and loaded is still a calf")
    public static void calfGrowsAndReloads(TestContext t) {
        TestPlayer player = holding(t.player("Keeper", 0, -4), Items.apple);
        EntityGiraffe calf = spawn(t, 0, 0);
        calf.setGrowingAge(-24000);
        t.sequence()
            .waitTicks(5)
            .then(() -> {
                int before = calf.getGrowingAge();
                t.check(calf.interact(player.entity()), "it didn't eat the apple");
                // Naturalist's 20 seconds of growth
                t.check(
                    calf.getGrowingAge() - before == 400,
                    "the apple grew it by " + (calf.getGrowingAge() - before));
                NBTTagCompound tag = new NBTTagCompound();
                t.check(calf.writeToNBTOptional(tag), "it doesn't save");
                calf.worldObj.removeEntity(calf);
                EntityGiraffe fresh = (EntityGiraffe) EntityList.createEntityFromNBT(tag, calf.worldObj);
                t.check(fresh != null, "nothing loads from its NBT");
                fresh.worldObj.spawnEntityInWorld(fresh);
                t.onEnd(fresh::setDead);
                t.check(fresh.isChild() && fresh.height < 3, "it loaded grown up");
            })
            .succeed();
    }

    @GameTest(timeout = 100, description = "giraffes spawn only in the Overworld")
    public static void giraffesSpawnOnlyInTheOverworld(TestContext t) {
        EntityGiraffe giraffe = new EntityGiraffe(t.world());
        giraffe.setLocationAndAngles(t.x(0), t.y(0), t.z(0), 0, 0);
        t.check(t.world().provider.dimensionId == 0, "the test runs outside the Overworld");
        int saved = t.world().provider.dimensionId;
        t.world().provider.dimensionId = 7;
        try {
            t.check(!giraffe.getCanSpawnHere(), "it may spawn in another dimension");
        } finally {
            t.world().provider.dimensionId = saved;
        }
        t.sequence()
            .succeed();
    }

    @GameTest(timeout = CrowdCost.TIMEOUT, description = "a hundred giraffes cost at most three times what zombies do")
    public static void giraffeCrowdCost(TestContext t) {
        CrowdCost.check(t, 100, 3, EntityGiraffe::new);
    }
}
