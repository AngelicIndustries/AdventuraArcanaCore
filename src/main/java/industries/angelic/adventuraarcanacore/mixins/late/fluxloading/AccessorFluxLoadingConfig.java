package industries.angelic.adventuraarcanacore.mixins.late.fluxloading;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = "com.tttsaurus.fluxloading.FluxLoadingConfig", remap = false)
public interface AccessorFluxLoadingConfig {

    @Accessor("ENABLE_THUMBNAIL")
    static boolean adventuraarcanacore$thumbnailsEnabled() {
        throw new AssertionError();
    }
}
