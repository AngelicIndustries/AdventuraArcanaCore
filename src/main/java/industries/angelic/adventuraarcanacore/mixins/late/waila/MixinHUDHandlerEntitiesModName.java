package industries.angelic.adventuraarcanacore.mixins.late.waila;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import industries.angelic.adventuraarcanacore.compat.waila.WailaSneak;

/**
 * WAILA names an entity's mod at the bottom of its box only while the player sneaks, "Unknown" included when it
 * can't tell. Client only.
 */
@Pseudo
@Mixin(targets = "mcp.mobius.waila.handlers.HUDHandlerEntities", remap = false)
public abstract class MixinHUDHandlerEntitiesModName {

    @WrapOperation(
        method = "getWailaTail",
        at = @At(value = "INVOKE", target = "Ljava/util/List;add(Ljava/lang/Object;)Z", remap = false),
        remap = false,
        require = 2)
    private boolean adventuraarcanacore$modNameWhenSneaking(List<Object> tip, Object line,
        Operation<Boolean> original) {
        return WailaSneak.sneaking() && original.call(tip, line);
    }
}
