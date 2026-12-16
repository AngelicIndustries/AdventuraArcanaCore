package industries.angelic.adventuraarcanacore.mixins.late.waila;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import industries.angelic.adventuraarcanacore.compat.waila.WailaSneak;

/** WAILA names a block's mod at the bottom of its box only while the player sneaks. Client only. */
@Pseudo
@Mixin(targets = "mcp.mobius.waila.handlers.HUDHandlerBlocks", remap = false)
public abstract class MixinHUDHandlerBlocksModName {

    @WrapOperation(
        method = "getWailaTail",
        at = @At(value = "INVOKE", target = "Ljava/util/List;add(Ljava/lang/Object;)Z", remap = false),
        remap = false,
        require = 1)
    private boolean adventuraarcanacore$modNameWhenSneaking(List<Object> tip, Object line,
        Operation<Boolean> original) {
        return WailaSneak.sneaking() && original.call(tip, line);
    }
}
