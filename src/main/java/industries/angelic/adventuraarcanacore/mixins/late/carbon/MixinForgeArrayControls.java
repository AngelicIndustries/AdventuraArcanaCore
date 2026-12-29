package industries.angelic.adventuraarcanacore.mixins.late.carbon;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import carbonconfiglib.gui.api.node.IArrayNode;
import carbonconfiglib.gui.nodes.ArrayElement;
import carbonconfiglib.gui.nodes.base.BaseElement;
import industries.angelic.adventuraarcanacore.compat.config.CarbonListLimits;

@Mixin(value = ArrayElement.class, remap = false)
public abstract class MixinForgeArrayControls {

    @Shadow
    IArrayNode node;

    @Inject(method = "getChildNodes", at = @At("RETURN"))
    private void aac$limitAdditions(CallbackInfoReturnable<List<BaseElement>> cir) {
        CarbonListLimits limits = node.getSetting(CarbonListLimits.class);
        if (limits != null && !limits.allowsAddition(node.size())) {
            cir.getReturnValue()
                .removeIf(row -> row instanceof ArrayElement.AddElement);
        }
    }
}
