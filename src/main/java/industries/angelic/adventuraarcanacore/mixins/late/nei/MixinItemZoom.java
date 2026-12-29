package industries.angelic.adventuraarcanacore.mixins.late.nei;

import net.minecraft.util.EnumChatFormatting;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import codechicken.lib.config.ConfigTag;
import codechicken.nei.ItemZoom;
import codechicken.nei.NEIClientConfig;

@Mixin(value = ItemZoom.class, remap = false)
public abstract class MixinItemZoom {

    // Color the actual binding before NEI translates and wraps the hint.
    @ModifyArg(
        method = "draw",
        at = @At(
            value = "INVOKE",
            target = "Lcodechicken/nei/NEIClientUtils;translate(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;"),
        index = 1)
    private Object[] aac$highlightShortcut(Object[] args) {
        args[0] = EnumChatFormatting.GOLD.toString() + args[0] + EnumChatFormatting.GRAY;
        return args;
    }

    // GuiDraw.drawStringC already draws a shadow. The item name has its own configurable color.
    @ModifyConstant(method = "draw", constant = @Constant(intValue = 0x66555555))
    private int aac$hintColor(int original) {
        return 0xFFAAAAAA;
    }

    // Only the toggle writes this setting. Hold and resize also consume hotkeys.
    @Inject(
        method = "onHotkeyPressed",
        at = @At(
            value = "INVOKE",
            target = "Lcodechicken/lib/config/ConfigTag;setBooleanValue(Z)V",
            shift = At.Shift.AFTER))
    private void aac$dismissOnce(CallbackInfoReturnable<Boolean> cir) {
        ConfigTag seen = NEIClientConfig.getSetting("inventory.itemzoom.aacToggled");
        if (seen.getBooleanValue(false)) return;
        // Remember the first toggle separately so manually re-enabling Display Help Text sticks.
        ConfigTag help = NEIClientConfig.getSetting("inventory.itemzoom.helpText");
        if (help.getBooleanValue()) help.setBooleanValue(false);
        seen.setBooleanValue(true);
    }
}
