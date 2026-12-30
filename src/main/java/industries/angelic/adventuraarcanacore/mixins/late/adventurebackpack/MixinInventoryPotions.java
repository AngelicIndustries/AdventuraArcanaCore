package industries.angelic.adventuraarcanacore.mixins.late.adventurebackpack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.InventoryEffectRenderer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.gtnewhorizons.dashboard.api.HudElement;
import com.gtnewhorizons.dashboard.api.HudRegistry;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;

@Mixin(value = HudRegistry.class, remap = false)
public abstract class MixinInventoryPotions {

    @ModifyReturnValue(method = "shouldRender", at = @At("RETURN"), require = 1)
    private static boolean aac$preferEffectCards(boolean visible, HudElement element) {
        return visible && !("adventurebackpack:potion_icons".equals(element.getId())
            && Minecraft.getMinecraft().currentScreen instanceof InventoryEffectRenderer);
    }
}
