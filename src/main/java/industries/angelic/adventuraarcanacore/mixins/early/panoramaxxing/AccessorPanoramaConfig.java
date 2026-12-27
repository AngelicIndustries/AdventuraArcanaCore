package industries.angelic.adventuraarcanacore.mixins.early.panoramaxxing;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Invoker;

@Pseudo
@Mixin(targets = "industries.angelic.panoramaxxing.client.PanoramaConfig", remap = false)
public interface AccessorPanoramaConfig {

    @Invoker("customCamera")
    static boolean adventuraarcanacore$customCamera() {
        throw new AssertionError();
    }
}
