package industries.angelic.adventuraarcanacore.gametest;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import industries.angelic.behavioral.gametest.GameTests;

/**
 * Registers the giraffe's game tests with Behavioral's runner. It lives in the gametest source set, on the classpath
 * only for {@code ./gradlew runServer -PgameTests}, so it never ships.
 */
@Mod(
    modid = "adventuraarcanacoregametests",
    name = "Adventura Arcana Core game tests",
    version = "1",
    dependencies = "required-after:adventuraarcanacore;required-after:behavioral",
    acceptableRemoteVersions = "*")
public class GiraffeGameTestsMod {

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        GameTests.register(GiraffeGameTests.class);
        GameTests.register(PackMobsGameTests.class);
        GameTests.register(SpawnHeightGameTests.class);
    }
}
