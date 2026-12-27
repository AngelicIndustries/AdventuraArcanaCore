package industries.angelic.adventuraarcanacore.mixins.early.panoramaxxing;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Invoker;

@Pseudo
@Mixin(targets = "industries.angelic.panoramaxxing.client.LoadingPanorama", remap = false)
public interface AccessorLoadingPanorama {

    @Invoker("isActive")
    static boolean adventuraarcanacore$isActive() {
        throw new AssertionError();
    }
}
