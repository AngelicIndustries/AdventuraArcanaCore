package industries.angelic.adventuraarcanacore.mixins.late.nei;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

import codechicken.nei.config.GuiOptionList.OptionScrollSlot;

@Mixin(value = OptionScrollSlot.class, remap = false)
public abstract class MixinOptionRows {

    @Inject(method = "resize", at = @At("RETURN"), require = 1)
    private void aac$fitRows(CallbackInfo ci) {
        OptionScrollSlot pane = (OptionScrollSlot) (Object) this;
        // The utilities row needs 212 pixels for its nine icons, plus the label.
        int screen = pane.getGui().width;
        int width = Math.min(screen - 12, 320);
        pane.marginright = 14;
        pane.setSize((screen - width) / 2, pane.y, width, pane.height);
    }

    @WrapMethod(method = "handleTooltip(IILjava/util/List;)Ljava/util/List;")
    private List<String> aac$alignTooltip(int x, int y, List<String> lines, Operation<List<String>> original) {
        OptionScrollSlot pane = (OptionScrollSlot) (Object) this;
        // NEI subtracts the pane origin here. CodeChicken draws and clicks from the inner window instead.
        if (!pane.windowBounds()
            .contains(x, y)) return lines;
        return original.call(x - pane.marginleft, y - pane.margintop, lines);
    }
}
