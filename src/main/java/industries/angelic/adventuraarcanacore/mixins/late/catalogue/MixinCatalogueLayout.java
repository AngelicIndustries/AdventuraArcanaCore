package industries.angelic.adventuraarcanacore.mixins.late.catalogue;

import java.util.LinkedHashMap;
import java.util.Map;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.EnumChatFormatting;

import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.WrapWithCondition;

@Pseudo
@Mixin(targets = "com.cleanroommc.catalogue.client.screen.CatalogueModListScreen", remap = false)
public abstract class MixinCatalogueLayout extends GuiScreen {

    @Shadow
    private void setActiveTooltip(String content) {
        throw new AssertionError();
    }

    @Unique
    private String aac$title;
    @Unique
    private String aac$modId;
    @Unique
    private String aac$clippedVersion;

    @Unique
    private final Map<GuiButton, String> aac$actions = new LinkedHashMap<>();

    // These three buttons are equal thirds of the details pane, regardless of the translated labels.
    @Inject(method = { "func_73866_w_", "initGui" }, at = @At("RETURN"), require = 1)
    private void aac$fitActions(CallbackInfo ci) {
        aac$actions.clear();
        boolean compact = false;
        for (Object entry : buttonList) {
            if (!(entry instanceof GuiButton button) || button.yPosition != 105) continue;
            aac$actions.put(button, button.displayString);
            // Ten pixels of icon, four of spacing and four pixels at each edge.
            if (fontRendererObj.getStringWidth(button.displayString) + 22 > button.width) compact = true;
        }
        if (compact) {
            for (GuiButton button : aac$actions.keySet()) button.displayString = "";
        } else {
            aac$actions.clear();
        }
    }

    @Inject(method = "drawModInfo", at = @At("RETURN"), require = 1)
    private void aac$actionTooltip(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        for (Map.Entry<GuiButton, String> action : aac$actions.entrySet()) {
            GuiButton button = action.getKey();
            if (button.visible && mouseX >= button.xPosition
                && mouseX < button.xPosition + button.width
                && mouseY >= button.yPosition
                && mouseY < button.yPosition + button.height) {
                setActiveTooltip(action.getValue());
                return;
            }
        }
    }

    // Catalogue draws both strings before it knows which version to display. Defer them until
    // drawStringWithLabel supplies the localized version, panel bounds and mouse coordinates.
    @WrapWithCondition(
        method = "drawModInfo",
        at = { @At(
            value = "INVOKE",
            target = "Lcom/cleanroommc/catalogue/client/screen/CatalogueModListScreen;func_73731_b(Lnet/minecraft/client/gui/FontRenderer;Ljava/lang/String;III)V"),
            @At(
                value = "INVOKE",
                target = "Lcom/cleanroommc/catalogue/client/screen/CatalogueModListScreen;drawString(Lnet/minecraft/client/gui/FontRenderer;Ljava/lang/String;III)V") },
        require = 2)
    private boolean aac$deferHeading(@Coerce GuiScreen screen, FontRenderer font, String text, int x, int y,
        int color) {
        if (y == 0) aac$title = text;
        else if (y == 92) aac$modId = EnumChatFormatting.GRAY + EnumChatFormatting.getTextWithoutFormattingCodes(text);
        else return true;
        return false;
    }

    @Inject(method = "drawStringWithLabel", at = @At("HEAD"), require = 1)
    private void aac$drawHeading(String key, String text, int x, int y, int maxWidth, int mouseX, int mouseY,
        EnumChatFormatting labelColor, EnumChatFormatting contentColor, CallbackInfo ci) {
        if (!"catalogue.gui.version".equals(key) && !"catalogue.gui.inner_version".equals(key)) return;

        int versionWidth = fontRendererObj.getStringWidth(labelColor + I18n.format(key, contentColor + text));
        aac$clippedVersion = versionWidth > maxWidth ? text : null;
        int idWidth = fontRendererObj.getStringWidth(aac$modId);
        boolean stack = versionWidth + 8 + idWidth > maxWidth;

        // Use the space between the banner (ends at 60) and buttons (start at 105).
        // Keep the version at 92 so Catalogue's inner-version hover target stays aligned.
        int idY = stack ? y - 11 : y;
        int titleWidth = fontRendererObj.getStringWidth(aac$title) + 1;
        float scale = titleWidth * 2 <= maxWidth ? 2F : titleWidth * 1.5F <= maxWidth ? 1.5F : 1F;
        int titleY = (stack ? 62 : 70) + (int) ((2F - scale) * 5);
        aac$drawFitted(aac$title, x, titleY, maxWidth, scale, mouseX, mouseY);
        aac$drawFitted(aac$modId, stack ? x : x + maxWidth - idWidth, idY, maxWidth, 1F, mouseX, mouseY);
    }

    @Unique
    private void aac$drawFitted(String text, int x, int y, int maxWidth, float scale, int mouseX, int mouseY) {
        int available = (int) (maxWidth / scale);
        if (fontRendererObj.getStringWidth(text) > available) {
            int remaining = available - fontRendererObj.getStringWidth("...");
            if (remaining < 0) return;
            if (mouseX >= x && mouseX < x + maxWidth && mouseY >= y && mouseY < y + fontRendererObj.FONT_HEIGHT) {
                setActiveTooltip(EnumChatFormatting.getTextWithoutFormattingCodes(text));
            }
            text = fontRendererObj.trimStringToWidth(text, remaining) + EnumChatFormatting.RESET + "...";
        }
        GL11.glPushMatrix();
        try {
            GL11.glTranslatef(x, y, 0);
            GL11.glScalef(scale, scale, 1);
            fontRendererObj.drawStringWithShadow(text, 0, 0, 0xFFFFFF);
        } finally {
            GL11.glPopMatrix();
        }
    }

    // The inner-version tooltip otherwise replaces the full display version on narrow screens.
    @ModifyArg(
        method = "drawModInfo",
        at = @At(
            value = "INVOKE",
            target = "Lcom/cleanroommc/catalogue/client/screen/CatalogueModListScreen;setActiveTooltip(Ljava/lang/String;)V"),
        index = 0,
        require = 1)
    private String aac$keepDisplayVersion(String innerVersion) {
        return aac$clippedVersion == null ? innerVersion : aac$clippedVersion + "\n" + innerVersion;
    }
}
