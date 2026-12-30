package industries.angelic.adventuraarcanacore.mixins.late.carbon;

import java.util.List;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import carbonconfiglib.gui.base.helpers.Align;
import carbonconfiglib.gui.base.helpers.GuiUtils;
import carbonconfiglib.gui.screens.MultiChoiceScreen;

@Mixin(value = MultiChoiceScreen.class, remap = false)
public abstract class MixinCarbonPrompt extends GuiScreen {

    // Keep Carbon's translated text, line breaks and button positions. Vanilla shadows keep it legible on bright skies.
    @Redirect(
        method = "renderForeground",
        at = @At(
            value = "INVOKE",
            target = "Lcarbonconfiglib/gui/screens/MultiChoiceScreen;drawSplitText(Lnet/minecraft/util/IChatComponent;FFLcarbonconfiglib/gui/base/helpers/Align;II)V"))
    private void aac$readablePrompt(MultiChoiceScreen screen, IChatComponent message, float x, float y, Align align,
        int limit, int color) {
        List<String> lines = GuiUtils.splitLines(fontRendererObj, message, limit);
        int top = height / 2 + (int) y;
        for (String line : lines) {
            line = line.replace(EnumChatFormatting.GRAY.toString(), EnumChatFormatting.WHITE.toString());
            drawCenteredString(fontRendererObj, line, width / 2, top, 0xFFFFFF);
            top += fontRendererObj.FONT_HEIGHT;
        }
    }
}
