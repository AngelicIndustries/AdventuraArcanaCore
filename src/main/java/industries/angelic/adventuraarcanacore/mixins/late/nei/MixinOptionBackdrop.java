package industries.angelic.adventuraarcanacore.mixins.late.nei;

import net.minecraft.client.gui.Gui;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import codechicken.nei.config.OptionScrollPane;

@Mixin(value = OptionScrollPane.class, remap = false)
public abstract class MixinOptionBackdrop {

    // The option list and preset editor both call this after drawing the default background.
    @Inject(method = "drawOverlayTex", at = @At("HEAD"), cancellable = true, require = 1)
    private static void aac$shadeStrip(int x, int y, int width, int height, float z, CallbackInfo ci) {
        Gui.drawRect(x, y, x + width, y + height, 0x60000000);
        ci.cancel();
    }
}
