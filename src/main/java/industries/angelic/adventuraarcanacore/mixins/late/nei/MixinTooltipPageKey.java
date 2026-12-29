package industries.angelic.adventuraarcanacore.mixins.late.nei;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import codechicken.nei.KeyManager;
import codechicken.nei.LayoutManager;
import industries.angelic.adventuraarcanacore.compat.nei.ItemZoomKey;

@Mixin(value = LayoutManager.class, remap = false)
public abstract class MixinTooltipPageKey {

    @WrapOperation(
        method = "onHotkeyPressed",
        at = @At(value = "INVOKE", target = "Lcodechicken/nei/guihook/GuiContainerManager;incrementTooltipPage()Z"),
        require = 1)
    private boolean aac$pageUnlessZooming(Operation<Boolean> original) {
        return !ItemZoomKey.matches(KeyManager.getKeyCode("gui.next_tooltip")) && original.call();
    }
}
