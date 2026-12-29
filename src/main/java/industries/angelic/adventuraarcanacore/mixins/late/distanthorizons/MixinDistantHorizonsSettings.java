package industries.angelic.adventuraarcanacore.mixins.late.distanthorizons;

import net.minecraft.client.gui.GuiScreen;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.seibel.distanthorizons.common.wrappers.gui.GetConfigScreen;

import industries.angelic.adventuraarcanacore.AdventuraArcanaCore;
import industries.angelic.adventuraarcanacore.compat.config.DhSettings;

@Mixin(value = GetConfigScreen.class, remap = false)
public abstract class MixinDistantHorizonsSettings {

    @Inject(method = "getScreen", at = @At("HEAD"), cancellable = true, require = 1)
    private static void aac$carbonSettings(GuiScreen parent, CallbackInfoReturnable<GuiScreen> cir) {
        try {
            cir.setReturnValue(DhSettings.open(parent));
        } catch (RuntimeException | LinkageError failure) {
            AdventuraArcanaCore.LOG.warn("Could not open Distant Horizons in Carbon. Using its own screen.", failure);
        }
    }
}
