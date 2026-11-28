package industries.angelic.adventuraarcanacore.core;

import net.minecraft.launchwrapper.Launch;

/**
 * Whether the loaded Aether fixes the bugs some of AAC's Aether patches fix: the Angelic Industries fork of Aether
 * Legacy Departure does, and lists them in {@code com.gildedgames.the_aether.api.AetherFixes}; upstream doesn't. Looks
 * that class up as a file, so it loads no Aether class before the mixins apply.
 */
public final class AetherBuild {

    private static final String FIXES = "com/gildedgames/the_aether/api/AetherFixes.class";

    private AetherBuild() {}

    public static boolean fixesItself() {
        return Launch.classLoader.getResource(FIXES) != null;
    }
}
