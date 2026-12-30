package industries.angelic.adventuraarcanacore.mixins.late.carbon;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.IChatComponent;

import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import carbonconfiglib.gui.api.IModConfig;
import carbonconfiglib.gui.base.helpers.GuiUtils;
import carbonconfiglib.gui.nodes.base.BaseElement;
import carbonconfiglib.gui.screens.ConfigScreen;
import industries.angelic.adventuraarcanacore.compat.config.CarbonDescription;
import industries.angelic.adventuraarcanacore.compat.config.ColorFormat;
import industries.angelic.adventuraarcanacore.compat.config.NetherColors;

@Mixin(value = ConfigScreen.class, remap = false)
public abstract class MixinCarbonTooltip extends GuiScreen {

    @Shadow
    IModConfig configs;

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
        if ("netherlicious".equals(configs.getModId())) {
            String decimal = NetherColors.defaultColor(key);
            if (decimal != null) {
                aac$wrappedKey = I18n.format(
                    "adventuraarcanacore.fog.default",
                    ColorFormat.HASH_RGB.format(Integer.parseInt(decimal)),
                    decimal);
                return null;
            }
        }
        // The header never wraps. Carbon scales it in whole multiples of the font height.
        int scale = Math.max(1, (int) (height * 0.05F) / fontRendererObj.FONT_HEIGHT);
        if (key.indexOf(':') < 0 && fontRendererObj.getStringWidth(label + " (" + key + ")") * scale <= width - 4)
            return key;
        aac$wrappedKey = key;
        return null;
    }

    @Unique
    private CarbonDescription aac$layout;
    @Unique
    private String aac$text;
    @Unique
    private int aac$width, aac$height, aac$scale;
    @Unique
    private long aac$since;

    // Keep Carbon's header. Its body normally tries 150%, 100% or 50% without rechecking the last size.
    @Inject(
        method = "drawTooltip",
        at = @At(
            value = "INVOKE",
            target = "Lcarbonconfiglib/gui/nodes/base/BaseElement;getTooltip()Lnet/minecraft/util/IChatComponent;"),
        cancellable = true)
    private void aac$description(BaseElement element, CallbackInfo ci) {
        ci.cancel();
        IChatComponent tip = element.getTooltip();
        String text = tip == null ? "" : tip.getFormattedText();
        if (aac$wrappedKey != null) text = aac$wrappedKey + "\n" + text;
        aac$wrappedKey = null;
        if (text.isEmpty()) return;
        int top = (int) Math.ceil(height * 0.85F) + 2;
        int factor = new ScaledResolution(mc, mc.displayWidth, mc.displayHeight).getScaleFactor();
        if (!text.equals(aac$text) || width != aac$width || height != aac$height || factor != aac$scale) {
            aac$text = text;
            aac$width = width;
            aac$height = height;
            aac$scale = factor;
            aac$since = Minecraft.getSystemTime();
            aac$layout = aac$fit(width - 4, height - top - 2, factor);
            if (aac$layout.pages > 1) aac$layout = aac$fit(width - 40, height - top - 2, factor);
        }
        int page = (int) ((Minecraft.getSystemTime() - aac$since) / 7000L % aac$layout.pages);
        if (aac$layout.pages > 1) {
            String count = (page + 1) + "/" + aac$layout.pages;
            fontRendererObj.drawString(count, width - 3 - fontRendererObj.getStringWidth(count), top, 0xAAAAAA);
        }
        int start = page * aac$layout.rows;
        GL11.glPushMatrix();
        try {
            GL11.glTranslatef(2, top, 0);
            GL11.glScalef(aac$layout.scale, aac$layout.scale, 1);
            for (int i = start; i < Math.min(start + aac$layout.rows, aac$layout.lines.size()); i++) {
                fontRendererObj
                    .drawString(aac$layout.lines.get(i), 0, (i - start) * fontRendererObj.FONT_HEIGHT, 0xFFFFFF);
            }
        } finally {
            GL11.glPopMatrix();
        }
    }

    @Unique
    private CarbonDescription aac$fit(int availableWidth, int availableHeight, int factor) {
        return CarbonDescription.fit(
            availableWidth,
            availableHeight,
            fontRendererObj.FONT_HEIGHT,
            factor,
            limit -> GuiUtils.splitLines(fontRendererObj, aac$text, limit));
    }
}
