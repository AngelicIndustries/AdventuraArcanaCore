package industries.angelic.adventuraarcanacore.mixins.late.nei;

import net.minecraft.client.gui.GuiScreen;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import codechicken.core.gui.GuiCCButton;
import codechicken.nei.config.preset.GuiPresetList;

@Mixin(value = GuiPresetList.class, remap = false)
public abstract class MixinPresetTitle extends GuiScreen {

    @Shadow
    protected GuiCCButton toggleButton;

    @Shadow
    public abstract String getTitle();

    @Inject(method = { "initGui", "func_73866_w_" }, at = @At("RETURN"), require = 1)
    private void aac$separateButtons(CallbackInfo ci) {
        int titleRight = (width + fontRendererObj.getStringWidth(getTitle())) / 2;
        if (toggleButton.x < titleRight + 6) toggleButton.x = 15;
    }
}
