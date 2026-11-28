package industries.angelic.adventuraarcanacore.core;

import net.minecraft.launchwrapper.Launch;

/**
 * Which Better Foliage Legacy Edition is loaded: 2.0 moved the block filters to
 * {@code mods.betterfoliage.config.blockfilters} and rewrote them, while 1.2.4 keeps them in
 * {@code mods.betterfoliage.config}. Looks the class up as a file, so it loads no Better Foliage class before the
 * mixins apply.
 */
public final class BetterFoliageBuild {

    private static final String FILTERS_2 = "mods/betterfoliage/config/blockfilters/BlockFilterSet.class";

    private BetterFoliageBuild() {}

    public static boolean filtersMoved() {
        return Launch.classLoader.getResource(FILTERS_2) != null;
    }
}
