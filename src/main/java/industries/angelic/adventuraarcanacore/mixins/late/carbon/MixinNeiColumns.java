package industries.angelic.adventuraarcanacore.mixins.late.carbon;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import carbonconfiglib.gui.api.IModConfig;
import carbonconfiglib.gui.screens.ConfigScreen;

@Mixin(value = ConfigScreen.class, remap = false)
public abstract class MixinNeiColumns extends GuiScreen {

    @Shadow
    IModConfig configs;

    // Carbon gives folders 40% of the label area, including the arrow and padding.
    // Size the whole area so the separator follows the text and leave at least half for controls.
    @ModifyReturnValue(method = "totalWidth", at = @At("RETURN"))
    private float aac$bookmarkWidth(float original) {
        if (width <= 0 || fontRendererObj == null || !"NotEnoughItems".equals(configs.getModId())) return original;
        int pixels = fontRendererObj.getStringWidth(I18n.format("adventuraarcanacore.nei.bookmarks")) + 34;
        return Math.max(original, Math.min(0.5F, pixels / (width * 0.4F)));
    }
}
