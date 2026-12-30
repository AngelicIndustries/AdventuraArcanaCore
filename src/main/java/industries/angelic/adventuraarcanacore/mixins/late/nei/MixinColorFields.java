package industries.angelic.adventuraarcanacore.mixins.late.nei;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import codechicken.nei.NEIClientConfig;
import codechicken.nei.config.OptionIntegerField;
import industries.angelic.adventuraarcanacore.compat.config.AngelColorPicker;
import industries.angelic.adventuraarcanacore.compat.nei.NeiColor;
import industries.angelic.adventuraarcanacore.compat.nei.NeiColorField;

@Mixin(value = NEIClientConfig.class, remap = false)
public abstract class MixinColorFields {

    @WrapOperation(
        method = "setDefaults",
        at = @At(value = "NEW", target = "(Ljava/lang/String;JJ)Lcodechicken/nei/config/OptionIntegerField;"),
        require = 1)
    private static OptionIntegerField aac$colorField(String name, long min, long max,
        Operation<OptionIntegerField> original) {
        NeiColor color = NeiColor.find(name);
        if (color != null && AngelColorPicker.available()) return new NeiColorField(name, min, max, color);
        return original.call(name, min, max);
    }
}
