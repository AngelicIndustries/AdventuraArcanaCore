package industries.angelic.adventuraarcanacore.mixins.late.carbon;

import java.util.List;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.util.IChatComponent;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import carbonconfiglib.gui.base.helpers.Align;
import carbonconfiglib.gui.base.helpers.GuiUtils;
import carbonconfiglib.gui.nodes.FolderElement;
import carbonconfiglib.gui.nodes.base.ValueElement;

@Mixin(value = { ValueElement.class, FolderElement.class }, remap = false)
public abstract class MixinCarbonRows {

    // Only change the row renderer. Search, sorting and the tooltip still receive the full name.
    @Redirect(
        method = "renderLeftPart",
        at = @At(
            value = "INVOKE",
            target = "Lcarbonconfiglib/gui/base/helpers/GuiUtils;drawScrollingShadowText(Lnet/minecraft/client/gui/FontRenderer;Lnet/minecraft/util/IChatComponent;FFFFLcarbonconfiglib/gui/base/helpers/Align;IJ)V"))
    private void aac$wrapLabel(FontRenderer font, IChatComponent label, float x, float y, float width, float height,
        Align align, int color, long since) {
        String text = label.getFormattedText();
        int limit = (int) width - 2;
        if (limit < 24 || height < font.FONT_HEIGHT * 2 || font.getStringWidth(text) <= limit) {
            GuiUtils.drawScrollingShadowText(font, label, x, y, width, height, align, color, since);
            return;
        }
        List<?> lines = font.listFormattedStringToWidth(text, limit);
        int top = (int) (y + height / 2) - font.FONT_HEIGHT;
        for (int i = 0; i < Math.min(2, lines.size()); i++) {
            String line = (String) lines.get(i);
            if (i == 1 && lines.size() > 2) {
                // Related settings often differ only in the last word. Keep both ends visible.
                String tail = font
                    .trimStringToWidth(label.getUnformattedText(), limit - font.getStringWidth("... "), true);
                int space = tail.indexOf(' ');
                line = space >= 0 ? "..." + tail.substring(space) : "..." + tail;
            }
            font.drawStringWithShadow(line, (int) x, top + i * font.FONT_HEIGHT, color);
        }
    }
}
