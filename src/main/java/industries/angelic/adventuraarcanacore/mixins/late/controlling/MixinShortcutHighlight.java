package industries.angelic.adventuraarcanacore.mixins.late.controlling;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import industries.angelic.adventuraarcanacore.compat.controls.ShortcutInfo;

@Pseudo
@Mixin(targets = "com.blamejared.controlling.client.gui.GuiNewKeyBindingList", remap = false)
public abstract class MixinShortcutHighlight {

    // A tooltip-only match can occur inside the emoji token. Splitting it would print the raw token.
    @WrapOperation(
        method = "drawHighlightedString",
        at = @At(value = "INVOKE", target = "Ljava/lang/String;indexOf(Ljava/lang/String;)I"),
        require = 1)
    private int aac$highlightLabel(String text, String query, Operation<Integer> original) {
        int index = original.call(text, query);
        return ShortcutInfo.labelMatch(text, index, query.length());
    }
}
