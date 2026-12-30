package industries.angelic.adventuraarcanacore.mixins.late.nei;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import industries.angelic.adventuraarcanacore.compat.nei.InventoryHud;
import industries.angelic.uraltezauber.client.gui.MagicHud;

@Mixin(value = MagicHud.class, remap = false)
public abstract class MixinMagicNumbers {

    // The composure readout belongs to the magic bars, independently of the top-right stats panel.
    @ModifyExpressionValue(
        method = "onRenderBars",
        at = @At(value = "INVOKE", target = "Lindustries/angelic/uraltezauber/common/magic/MagicStats;isWatching()Z"),
        require = 1)
    private boolean aac$hideDebugNumbers(boolean watching) {
        return watching && !InventoryHud.itemPanelVisible();
    }
}
