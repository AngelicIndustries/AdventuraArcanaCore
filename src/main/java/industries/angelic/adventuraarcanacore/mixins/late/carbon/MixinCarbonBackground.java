package industries.angelic.adventuraarcanacore.mixins.late.carbon;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import carbonconfiglib.gui.api.background.BackgroundTexture;
import carbonconfiglib.gui.base.helpers.GuiUtils;
import carbonconfiglib.gui.base.screen.BaseCarbonScreen;
import carbonconfiglib.gui.base.screen.LayeredScreen;

@Mixin(value = GuiUtils.class, remap = false)
public abstract class MixinCarbonBackground {

    // BaseCarbonScreen has already called drawDefaultBackground, including Clear My Background's hook.
    @Inject(
        method = "renderBackground(IIIIFLcarbonconfiglib/gui/api/background/BackgroundTexture;)V",
        at = @At("HEAD"),
        cancellable = true)
    private static void aac$keepBackground(int left, int right, int top, int bottom, float scroll,
        BackgroundTexture texture, CallbackInfo ci) {
        GuiScreen screen = Minecraft.getMinecraft().currentScreen;
        if ((screen instanceof BaseCarbonScreen || screen instanceof LayeredScreen) && left == 0
            && right == screen.width
            && top == 0
            && bottom == screen.height) ci.cancel();
    }

    @Inject(method = "renderListOverlay", at = @At("HEAD"), cancellable = true)
    private static void aac$shadeList(int left, int right, int top, int bottom, int width, int height,
        BackgroundTexture texture, CallbackInfo ci) {
        GuiScreen screen = Minecraft.getMinecraft().currentScreen;
        if (!(screen instanceof BaseCarbonScreen || screen instanceof LayeredScreen)) return;
        Gui.drawRect(left, top, right, bottom, 0x60000000);
        ci.cancel();
    }
}
