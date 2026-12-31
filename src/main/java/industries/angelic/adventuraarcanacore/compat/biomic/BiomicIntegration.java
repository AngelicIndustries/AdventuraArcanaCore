package industries.angelic.adventuraarcanacore.compat.biomic;

import cpw.mods.fml.common.Loader;
import industries.angelic.adventuraarcanacore.Config;
import industries.angelic.adventuraarcanacore.compat.gaiablossom.GaiaCaves;
import industries.angelic.adventuraarcanacore.core.PatchSwitches;

/**
 * What the pack adds to Biomic's worlds through Biomic's API (industries.angelic.biomic.api). Only called when
 * Biomic is loaded.
 */
public final class BiomicIntegration {

    private BiomicIntegration() {}

    /** At preInit: data and stand-downs, before Biomic reads them. */
    public static void preInit() {
        if (Config.wildFoodInBiomic) FoodPlants.preInit();
        Bamboo.preInit();
        Flora.preInit();
        if (Config.netherFoodInBiomic) NetherFood.preInit();
    }

    /** At postInit, once every mod's blocks exist. */
    public static void postInit() {
        if (Loader.isModLoaded("gaiablossom") && PatchSwitches.enabled("gaiaBiomicCaves")) GaiaCaves.register();
        boolean preferredPlants = PatchSwitches.enabled("preferredPlants");
        if (preferredPlants) PreferredPlants.register();
        if (Config.pmpIvyForVines || preferredPlants) PmpIvy.register(Config.pmpIvyForVines, preferredPlants);
        if (Config.wildFoodInBiomic) FoodPlants.postInit();
        if (Config.beeNestsInBiomic) FoodPlants.nests();
        Bamboo.postInit();
        if (Config.netherFoodInBiomic) NetherFood.postInit();
    }
}
