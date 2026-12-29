package industries.angelic.adventuraarcanacore.mixins.late.carbon;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import carbonconfiglib.gui.api.node.IArrayNode;
import carbonconfiglib.gui.base.widgets.CarbonButton;
import carbonconfiglib.gui.nodes.base.BaseElement;
import industries.angelic.adventuraarcanacore.compat.config.CarbonListLimits;

@Mixin(value = BaseElement.class, remap = false)
public abstract class MixinForgeArrayDelete {

    @Shadow
    private CarbonButton delete;

    @Inject(method = "setArray", at = @At("RETURN"))
    private void aac$keepFixedRows(IArrayNode array, Runnable reloader, CallbackInfo ci) {
        CarbonListLimits limits = array.getSetting(CarbonListLimits.class);
        if (limits != null && limits.fixed) delete.setActive(false);
    }
}
