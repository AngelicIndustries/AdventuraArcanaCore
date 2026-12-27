package industries.angelic.adventuraarcanacore.mixins.early.minecraft;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.util.EnumChatFormatting;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import com.llamalad7.mixinextras.sugar.Local;

// Run after Et Futurum shifts the text for the thumbnail.
@Mixin(targets = "net.minecraft.client.gui.GuiSelectWorld$List", priority = 1100)
public abstract class MixinWorldListText {

    @ModifyArg(
        method = "drawSlot",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiSelectWorld;drawString(Lnet/minecraft/client/gui/FontRenderer;Ljava/lang/String;III)V"),
        index = 1,
        require = 3)
    private String adventuraarcanacore$fitWorldText(FontRenderer font, String text, int x, int y, int color,
        @Local(argsOnly = true, index = 2) int rowX, @Local(argsOnly = true, index = 3) int rowY) {
        // Wawel Auth's WorldRowIcons draws the face at rowX + 219. Leave five pixels for the gap and hover outline.
        int width = rowX + 219 - 5 - x;
        if (font.getStringWidth(text) <= width) return text;

        // Keep the last-played time visible on the folder line whenever it fits.
        String suffix = EnumChatFormatting.RESET + "...";
        int date = y == rowY + 12 ? text.lastIndexOf(" (") : -1;
        if (date >= 0 && font.getStringWidth(suffix + text.substring(date)) < width) {
            suffix += text.substring(date);
        }
        int remaining = width - font.getStringWidth(suffix);
        if (remaining < 0) return "";
        String prefix = font.trimStringToWidth(text, remaining);
        if (!prefix.isEmpty() && Character.isHighSurrogate(prefix.charAt(prefix.length() - 1))) {
            prefix = prefix.substring(0, prefix.length() - 1);
        }
        return prefix + suffix;
    }
}
