package industries.angelic.adventuraarcanacore.mixins.late.dashboard;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import industries.angelic.adventuraarcanacore.compat.config.AngelColorPicker;
import industries.angelic.adventuraarcanacore.compat.config.HotbarColor;

@Pseudo
@Mixin(targets = "com.gtnewhorizons.dashboard.client.HotbarSection", remap = false)
public abstract class MixinHotbarSection {

    @Shadow
    @Final
    private static int BUTTON_COLOR;
    @Shadow
    @Final
    private static int BUTTON_RESET;

    @Inject(method = "getValueName", at = @At("HEAD"), cancellable = true)
    private static void aac$colorName(int id, CallbackInfoReturnable<String> cir) {
        if (id == BUTTON_COLOR && !HotbarColor.override()
            .isEmpty()) cir.setReturnValue(HotbarColor.override());
    }

    @Inject(method = "isDefault", at = @At("HEAD"), cancellable = true)
    private static void aac$customColor(CallbackInfoReturnable<Boolean> cir) {
        if (!HotbarColor.override()
            .isEmpty()) cir.setReturnValue(false);
    }

    @Inject(method = "actionPerformed", at = @At("HEAD"), cancellable = true)
    private void aac$selectColor(GuiButton button, CallbackInfoReturnable<Boolean> cir) {
        if (button.id == BUTTON_RESET) {
            HotbarColor.clear();
            return;
        }
        if (button.id != BUTTON_COLOR) return;
        if (GuiScreen.isShiftKeyDown() || !AngelColorPicker.rgbAvailable()) {
            HotbarColor.clear();
            return;
        }
        HotbarColor.pick();
        cir.setReturnValue(true);
    }
}
