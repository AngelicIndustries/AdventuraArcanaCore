package industries.angelic.adventuraarcanacore.mixins.late.nei;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import codechicken.nei.config.OptionButton;
import codechicken.nei.config.OptionStringSet;
import industries.angelic.adventuraarcanacore.compat.nei.OptionLabel;

@Mixin(value = { OptionButton.class, OptionStringSet.class }, remap = false)
public abstract class MixinOptionLabels {

    @WrapOperation(
        method = "drawPrefix",
        at = @At(value = "INVOKE", target = "Lcodechicken/lib/gui/GuiDraw;drawString(Ljava/lang/String;III)V"),
        require = 1)
    private void aac$wrapLabel(String label, int x, int y, int color, Operation<Void> draw) {
        Object option = this;
        int right;
        if (option instanceof OptionButton button) {
            // NEI has already cropped the label at this point.
            label = button.getPrefix();
            right = button.buttonSize().x;
        } else {
            right = ((OptionStringSet) option).buttonX();
        }
        OptionLabel.draw(label, x, y, color, right, draw::call);
    }
}
