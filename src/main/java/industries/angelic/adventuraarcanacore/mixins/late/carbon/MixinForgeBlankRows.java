package industries.angelic.adventuraarcanacore.mixins.late.carbon;

import java.util.Collections;
import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import carbonconfiglib.gui.impl.forge.ForgeArray;
import carbonconfiglib.gui.impl.forge.ForgeValue;

@Mixin(value = ForgeArray.class, remap = false)
public abstract class MixinForgeBlankRows {

    @Shadow
    List<String> currentValues;
    @Shadow
    List<String> savedValues;
    @Shadow
    List<ForgeValue> values;

    // Add creates a blank row without going through the text validator. Keep previous blanks
    // and lists where blank is a valid value, but never write a new invalid placeholder.
    @Inject(method = "save()V", at = @At("HEAD"))
    private void aac$discardPlaceholder(CallbackInfo ci) {
        int extra = Collections.frequency(currentValues, "") - Collections.frequency(savedValues, "");
        for (int i = currentValues.size() - 1; extra > 0 && i >= 0; i--) {
            if (!"".equals(currentValues.get(i))) continue;
            if (values.get(i)
                .isValid("")
                .isValid()) return;
            currentValues.remove(i);
            values.remove(i);
            extra--;
        }
    }
}
