package industries.angelic.adventuraarcanacore.compat.fluxloading;

import industries.angelic.adventuraarcanacore.mixins.late.fluxloading.AccessorWorldLoadingScreen;

/** Et Futurum keeps its normal screen unless FluxLoading has an image for this save. */
public final class FluxBackground {

    private FluxBackground() {}

    public static boolean available() {
        return AccessorWorldLoadingScreen.adventuraarcanacore$drawOverlayEnabled()
            && AccessorWorldLoadingScreen.adventuraarcanacore$hasTexture();
    }
}
