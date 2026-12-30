package industries.angelic.adventuraarcanacore.mixins.early.angelica;

import java.util.Arrays;

import net.coderbot.iris.Iris;
import net.coderbot.iris.gui.screen.ShaderPackScreen;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.EnumChatFormatting;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import industries.angelic.adventuraarcanacore.compat.angelica.ShaderPackLogo;

@Mixin(value = ShaderPackScreen.class, remap = false)
public abstract class MixinShaderPackLogo extends GuiScreen {

    // Angelica moves this label up a line when it has an update or development notice.
    @WrapOperation(
        method = { "drawScreen", "func_73863_a" },
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/FontRenderer;drawStringWithShadow(Ljava/lang/String;III)I",
            remap = true),
        require = 1)
    private int aac$shaderLogo(FontRenderer font, String text, int x, int y, int color, Operation<Integer> draw,
        int mouseX, int mouseY, float ticks) {
        if (!Iris.MODNAME.equals(text)) return draw.call(font, text, x, y, color);
        int size = font.getStringWidth(ShaderPackLogo.TOKEN);
        // Keep the original label if emoji rendering is disabled or still loading.
        if (size <= 0 || size > 10) return draw.call(font, text, x, y, color);
        int end = draw.call(font, ShaderPackLogo.TOKEN, x, y, color);
        // Minemoticon centers its ten-pixel icon on the eight-pixel text line.
        if (mouseX >= x && mouseX < x + size && mouseY >= y - 1 && mouseY < y - 1 + size) {
            drawHoveringText(Arrays.asList(text, EnumChatFormatting.GRAY + Iris.getVersion()), mouseX, mouseY, font);
        }
        return end;
    }
}
