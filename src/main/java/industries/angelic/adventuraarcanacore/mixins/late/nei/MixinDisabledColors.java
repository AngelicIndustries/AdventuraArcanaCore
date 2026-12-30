package industries.angelic.adventuraarcanacore.mixins.late.nei;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import codechicken.nei.ColorUtils;
import industries.angelic.adventuraarcanacore.Config;

@Mixin(value = ColorUtils.ThemeColor.class, remap = false)
public abstract class MixinDisabledColors {

    // GTNHLib resolves resource pack colors on reload. Only replace the original NEI defaults.
    @ModifyReturnValue(method = "getColor", at = @At("RETURN"), require = 1)
    private int aac$disabledContrast(int color) {
        if (!Config.buttons.improveNeiContrast()) return color;
        Object key = this;
        if (key == ColorUtils.buttonLabelDisabled && color == 0xFF601010) return 0xFFA0A0A0;
        if ((key == ColorUtils.buttonIconDisabled || key == ColorUtils.buttonIconOptionDisabled) && color == 0xFF808080)
            return 0xFFA0A0A0;
        if (key == ColorUtils.buttonIconFavoriteDisabled && color == 0xFF3A633A) return 0xFF87AC87;
        if (key == ColorUtils.buttonIconOverlayErrorDisabled && color == 0xFF682222) return 0xFFD48787;
        return color;
    }
}
