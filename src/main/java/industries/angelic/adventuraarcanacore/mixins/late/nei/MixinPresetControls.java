package industries.angelic.adventuraarcanacore.mixins.late.nei;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import codechicken.nei.TextField;
import codechicken.nei.config.preset.CheckboxButton;
import codechicken.nei.config.preset.LeftPanel;
import codechicken.nei.config.preset.PresetItemsGrid;
import industries.angelic.adventuraarcanacore.compat.nei.PresetLayout;

@Mixin(value = LeftPanel.class, remap = false)
public abstract class MixinPresetControls {

    @Shadow
    protected TextField nameField;
    @Shadow
    protected CheckboxButton enabledButton;
    @Shadow
    protected CheckboxButton modeHide;
    @Shadow
    protected CheckboxButton modeSubset;
    @Shadow
    protected CheckboxButton modeRemove;
    @Shadow
    protected CheckboxButton modeGroup;

    @WrapOperation(
        method = "update",
        at = @At(value = "INVOKE", target = "Lcodechicken/nei/config/preset/PresetItemsGrid;setGridSize(IIII)V"),
        require = 1)
    private void aac$fitControls(PresetItemsGrid grid, int x, int y, int width, int height, Operation<Void> resize) {
        LeftPanel panel = (LeftPanel) (Object) this;
        PresetLayout.name(nameField, enabledButton);
        int top = PresetLayout.modes(x, width, modeHide, modeSubset, modeRemove, modeGroup);
        // NEI passes an absolute top but the panel's height is relative to its origin.
        resize.call(grid, x, top, width, panel.y + panel.height - top);
    }
}
