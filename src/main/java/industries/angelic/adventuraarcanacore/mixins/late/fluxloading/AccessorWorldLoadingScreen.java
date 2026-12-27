package industries.angelic.adventuraarcanacore.mixins.late.fluxloading;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Invoker;

@Pseudo
@Mixin(targets = "com.tttsaurus.fluxloading.core.WorldLoadingScreenOverhaul", remap = false)
public interface AccessorWorldLoadingScreen {

    @Invoker("getDrawOverlay")
    static boolean adventuraarcanacore$drawOverlayEnabled() {
        throw new AssertionError();
    }

    @Invoker("isTextureAvailable")
    static boolean adventuraarcanacore$hasTexture() {
        throw new AssertionError();
    }

    @Invoker("drawOverlay")
    static void adventuraarcanacore$drawBackground() {
        throw new AssertionError();
    }
}
