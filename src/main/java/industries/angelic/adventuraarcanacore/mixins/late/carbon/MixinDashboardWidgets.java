package industries.angelic.adventuraarcanacore.mixins.late.carbon;

import net.minecraft.client.Minecraft;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.gtnewhorizons.dashboard.api.HudElement;
import com.gtnewhorizons.dashboard.api.HudRegistry;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import carbonconfiglib.gui.base.screen.BaseCarbonScreen;
import carbonconfiglib.gui.base.screen.LayeredScreen;

@Mixin(value = HudRegistry.class, remap = false)
public abstract class MixinDashboardWidgets {

    // Use Dashboard's normal hide path so the sleep bar's render state and the stats' click targets stay in sync.
    @ModifyReturnValue(method = "shouldRender", at = @At("RETURN"), require = 1)
    private static boolean aac$hideBehindCarbon(boolean visible, HudElement element) {
        if (!visible) return false;
        Object screen = Minecraft.getMinecraft().currentScreen;
        if (!(screen instanceof BaseCarbonScreen || screen instanceof LayeredScreen)) return true;
        String id = element.getId();
        return !"uraltezauber:magic_stats".equals(id) && !"bettersleeping:sleep_bar".equals(id);
    }
}
