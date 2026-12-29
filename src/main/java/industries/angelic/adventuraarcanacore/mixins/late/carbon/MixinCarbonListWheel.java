package industries.angelic.adventuraarcanacore.mixins.late.carbon;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import carbonconfiglib.gui.base.interaction.IInteractable;
import carbonconfiglib.gui.base.widgets.CarbonDynamicList;

@Mixin(value = CarbonDynamicList.class, remap = false)
public abstract class MixinCarbonListWheel {

    // The default container asks every preceding entry to repeat the same variable-height lookup.
    @Redirect(
        method = "mouseScroll",
        at = @At(
            value = "INVOKE",
            target = "Lcarbonconfiglib/gui/base/widgets/CarbonDynamicList;getChildAt(DD)Lcarbonconfiglib/gui/base/interaction/IInteractable;"))
    private IInteractable aac$wheelTarget(CarbonDynamicList<?> list, double x, double y) {
        return list.getHovered(x, y);
    }
}
