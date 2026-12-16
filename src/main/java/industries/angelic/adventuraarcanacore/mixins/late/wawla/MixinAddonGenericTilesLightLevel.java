package industries.angelic.adventuraarcanacore.mixins.late.wawla;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import industries.angelic.adventuraarcanacore.compat.waila.WailaSneak;

/**
 * Wawla shows the light level above a block in WAILA's box only while the player sneaks: its wawla.light.lightLevel
 * setting reads as off otherwise. Client only.
 */
@Pseudo
@Mixin(targets = "net.darkhax.wawla.addons.generic.AddonGenericTiles", remap = false)
public abstract class MixinAddonGenericTilesLightLevel {

    @WrapOperation(
        method = "getWailaBody",
        at = @At(
            value = "INVOKE",
            target = "Lmcp/mobius/waila/api/IWailaConfigHandler;getConfig(Ljava/lang/String;)Z",
            remap = false),
        remap = false,
        require = 1)
    private boolean adventuraarcanacore$lightLevelWhenSneaking(@Coerce Object config, String key,
        Operation<Boolean> original) {
        boolean on = original.call(config, key);
        return "wawla.light.lightLevel".equals(key) ? on && WailaSneak.sneaking() : on;
    }
}
