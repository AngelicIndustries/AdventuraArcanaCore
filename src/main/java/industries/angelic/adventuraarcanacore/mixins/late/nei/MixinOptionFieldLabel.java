package industries.angelic.adventuraarcanacore.mixins.late.nei;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import codechicken.nei.config.OptionTextField;
import industries.angelic.adventuraarcanacore.compat.nei.OptionLabel;

@Mixin(value = OptionTextField.class, remap = false)
public abstract class MixinOptionFieldLabel {

    @WrapOperation(
        method = "draw",
        at = @At(value = "INVOKE", target = "Lcodechicken/lib/gui/GuiDraw;drawString(Ljava/lang/String;III)V"),
        require = 1)
    private void aac$wrapLabel(String label, int x, int y, int color, Operation<Void> draw) {
        // Text fields grow into spare space but never shrink below 60 pixels.
        OptionTextField field = (OptionTextField) (Object) this;
        OptionLabel.draw(
            label,
            x,
            y,
            color,
            field.getSlot()
                .slotWidth() - 60,
            draw::call);
    }
}
