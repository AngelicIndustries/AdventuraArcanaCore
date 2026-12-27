package industries.angelic.adventuraarcanacore.giraffe.client;

import cpw.mods.fml.client.registry.RenderingRegistry;
import industries.angelic.adventuraarcanacore.giraffe.EntityGiraffe;

/** Client side of the giraffe module; only touched when {@code Giraffes.enabled()}. */
public final class GiraffeClient {

    private GiraffeClient() {}

    public static void preInit() {
        RenderingRegistry.registerEntityRenderingHandler(EntityGiraffe.class, new RenderGiraffe());
        GiraffeSounds.inject();
    }
}
