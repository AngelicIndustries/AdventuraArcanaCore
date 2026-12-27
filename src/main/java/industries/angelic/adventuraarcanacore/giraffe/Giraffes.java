package industries.angelic.adventuraarcanacore.giraffe;

import cpw.mods.fml.common.Loader;
import industries.angelic.adventuraarcanacore.Config;

/**
 * The giraffe module's switch. This class uses nothing from Behavioral, Salamander or Dep Ensurer, so AAC loads without
 * them; the classes that do are only touched once {@link #enabled()} says they are there.
 */
public final class Giraffes {

    private Giraffes() {}

    /** On in the config, and its mods installed. Needs the config loaded, so from preInit on. */
    public static boolean enabled() {
        return Config.giraffe && Loader.isModLoaded("behavioral") && Loader.isModLoaded("salamander");
    }

    public static void preInit() {
        if (enabled()) GiraffeEntities.register();
    }

    /** In init, before spawn managers such as JustAnotherSpawner copy the biome spawn lists in postInit. */
    public static void init() {
        if (enabled()) GiraffeEntities.addSpawns();
    }
}
