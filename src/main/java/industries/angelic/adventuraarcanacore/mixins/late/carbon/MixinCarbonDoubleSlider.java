package industries.angelic.adventuraarcanacore.mixins.late.carbon;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import carbonconfiglib.gui.api.types.EntrySettingTypes.FloatingSlider;
import carbonconfiglib.gui.nodes.NumberElement;

@Mixin(value = NumberElement.DoubleElement.class, remap = false)
public abstract class MixinCarbonDoubleSlider {

    @Shadow
    FloatingSlider slider;

    // 0.83 / 0.001 is just below 830. Truncating it displays the previous tick.
    @Inject(method = "parseValue", at = @At("HEAD"), cancellable = true, require = 1)
    private void aac$nearestTick(String input, CallbackInfoReturnable<Long> cir) {
        cir.setReturnValue(Math.round(Double.parseDouble(input) / slider.stepSize()));
    }
}
