package industries.angelic.adventuraarcanacore.compat.projectzulu;

import cpw.mods.fml.common.Loader;

/** Whether the pharaoh casts through Uralte Zauber; without it the pharaoh keeps Project Zulu's ways. */
public final class PharaohWizard {

    public static final boolean ENABLED = Loader.isModLoaded("uraltezauber");

    private PharaohWizard() {}
}
