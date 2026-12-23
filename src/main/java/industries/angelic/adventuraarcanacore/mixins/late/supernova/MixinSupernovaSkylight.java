package industries.angelic.adventuraarcanacore.mixins.late.supernova;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mitchej123.supernova.light.SWMRNibbleArray;
import com.mitchej123.supernova.light.engine.SupernovaSkyEngine;

@Mixin(value = SupernovaSkyEngine.class, remap = false)
public abstract class MixinSupernovaSkylight {

    // Supernova 0.1.2 extrudes red from above, but only fills green and blue for full or dark sections.
    // Check for a missing channel before setNonNull loses the distinction between absent and dark.
    @Inject(
        method = "initSkyChannel",
        at = @At(value = "INVOKE", target = "Lcom/mitchej123/supernova/light/SWMRNibbleArray;setNonNull()V"),
        require = 0)
    private static void adventuraarcanacore$extrudeSkylight(SWMRNibbleArray[] cache, int index, SWMRNibbleArray red,
        boolean initRemovedNibbles, CallbackInfo ci) {
        SWMRNibbleArray channel = cache[index];
        if (!channel.isNullNibbleUpdating() || !red.isInitialisedOrHiddenUpdating()
            || red.isFullUpdating()
            || red.isZeroUpdating()) return;

        // Each Y level in the light engine's cache holds a 5x5 square of chunks.
        for (int above = index + 25; above < cache.length; above += 25) {
            SWMRNibbleArray source = cache[above];
            if (source == null || source.isNullNibbleUpdating()) continue;
            channel.setNonNull();
            channel.extrudeLower(source);
            return;
        }
    }
}
