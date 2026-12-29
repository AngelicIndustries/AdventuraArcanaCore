package industries.angelic.adventuraarcanacore.mixins.late.carbon;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;

import carbonconfiglib.gui.nodes.base.BaseElement;
import carbonconfiglib.gui.screens.ConfigScreen;

@Mixin(value = ConfigScreen.class, remap = false)
public abstract class MixinCarbonTooltip extends GuiScreen {

    @Unique
    private String aac$wrappedKey;

    @ModifyConstant(method = "drawTooltip", constant = @Constant(stringValue = "("))
    private String aac$separateKey(String bracket) {
        return " " + bracket;
    }

    @Redirect(
        method = "drawTooltip",
        at = @At(
            value = "INVOKE",
            target = "Lcarbonconfiglib/gui/nodes/base/BaseElement;getNodeName()Ljava/lang/String;"))
    private String aac$tooltipKey(BaseElement element) {
        aac$wrappedKey = null;
        String key = element.getNodeName();
        String label = element.getName()
            .getUnformattedText();
        if (key == null || key.isEmpty() || key.equalsIgnoreCase(label)) return null;
        // The header never wraps. Carbon scales it in whole multiples of the font height.
        int scale = Math.max(1, (int) (height * 0.05F) / fontRendererObj.FONT_HEIGHT);
        if (key.indexOf(':') < 0 && fontRendererObj.getStringWidth(label + " (" + key + ")") * scale <= width - 4)
            return key;
        aac$wrappedKey = key;
        return null;
    }

    @Redirect(
        method = "drawTooltip",
        at = @At(
            value = "INVOKE",
            target = "Lcarbonconfiglib/gui/nodes/base/BaseElement;getTooltip()Lnet/minecraft/util/IChatComponent;"))
    private IChatComponent aac$wrapKey(BaseElement element) {
        IChatComponent tip = element.getTooltip();
        String key = aac$wrappedKey;
        aac$wrappedKey = null;
        if (key == null) return tip;
        if (tip == null || tip.getUnformattedText()
            .isEmpty()) return new ChatComponentText(key);
        return new ChatComponentText(key + "\n").appendSibling(tip);
    }
}
