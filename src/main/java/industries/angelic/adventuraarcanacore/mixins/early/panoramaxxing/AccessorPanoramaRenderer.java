package industries.angelic.adventuraarcanacore.mixins.early.panoramaxxing;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = "industries.angelic.panoramaxxing.client.PanoramaRenderer", remap = false)
public interface AccessorPanoramaRenderer {

    // Includes the current panorama and pack overrides, even when the default camera is vanilla.
    @Accessor("customCamera")
    static boolean adventuraarcanacore$customCamera() {
        throw new AssertionError();
    }
}
