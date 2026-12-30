package industries.angelic.adventuraarcanacore.mixins.late.nei;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.gtnewhorizons.dashboard.api.HudElement;
import com.gtnewhorizons.dashboard.api.HudRegistry;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import industries.angelic.adventuraarcanacore.compat.nei.InventoryHud;

@Mixin(value = HudRegistry.class, remap = false)
public abstract class MixinInventoryWidgets {

    @ModifyReturnValue(method = "shouldRender", at = @At("RETURN"), require = 1)
    private static boolean aac$hideBehindItems(boolean visible, HudElement element) {
        if (!visible) return false;
        return switch (element.getId()) {
            case "uraltezauber:magic_stats", "bettersleeping:sleep_bar" -> !InventoryHud.itemPanelVisible();
            default -> true;
        };
    }
}
