package industries.angelic.adventuraarcanacore.mixins.late.distanthorizons;

import net.coderbot.iris.shadows.ShadowRenderingState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.seibel.distanthorizons.core.render.RenderBufferHandler;
import com.seibel.distanthorizons.core.util.objects.SortedArraySet;

import industries.angelic.adventuraarcanacore.compat.fluxloading.InitialTerrain;

/** LodRenderer obtains this list for each terrain pass. An empty list means DH is active but still streaming. */
@Mixin(value = RenderBufferHandler.class, remap = false)
public abstract class MixinLoadingTerrain {

    @Inject(method = "getColumnRenderBuffers", at = @At("RETURN"), require = 1)
    private void adventuraarcanacore$observeTerrain(CallbackInfoReturnable<SortedArraySet<?>> cir) {
        InitialTerrain wait = InitialTerrain.pending;
        if (wait == null || ShadowRenderingState.areShadowsCurrentlyBeingRendered()) return;
        SortedArraySet<?> buffers = cir.getReturnValue();
        wait.distantPass(buffers != null && buffers.size() > 0);
    }
}
