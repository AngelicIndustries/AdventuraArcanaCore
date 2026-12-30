package industries.angelic.adventuraarcanacore.compat.catalogue;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import industries.angelic.adventuraarcanacore.compat.catalogue.LicenseIcons.Icon;
import industries.angelic.minemoticon.api.RenderableEmoji;
import industries.angelic.minemoticon.render.EmojiRenderer;

/** Only loaded when Minemoticon has registered the pack. Leave the normal ten-pixel text advance alone elsewhere. */
public final class CatalogueBadge implements RenderableEmoji {

    private final RenderableEmoji emoji;
    private final Icon icon;

    private CatalogueBadge(RenderableEmoji emoji, Icon icon) {
        this.emoji = emoji;
        this.icon = icon;
    }

    @Override
    public ResourceLocation getResourceLocation() {
        return emoji.getResourceLocation();
    }

    @Override
    public boolean isLoaded() {
        return emoji.isLoaded();
    }

    @Override
    public float[] getUV() {
        return icon.uv;
    }

    public static boolean draw(FontRenderer font, String key, String text, int x, int y, int width, int mouseX,
        int mouseY, EnumChatFormatting label, EnumChatFormatting content, java.util.function.Consumer<String> tooltip) {
        EmojiRenderer.EmojiMatch match = EmojiRenderer.matchAt(text, 0);
        if (match == null) return false;
        String token = match.getText();
        Icon icon = LicenseIcons.select("", token.substring(token.indexOf('/') + 1, token.length() - 1));
        if (icon.aspect == 1) return false;
        String line = label + I18n.format(key, content + text);
        int at = line.indexOf(token);
        if (at < 0) return false;
        String prefix = line.substring(0, at);
        String suffix = content + line.substring(at + token.length());
        int start = x + font.getStringWidth(prefix);
        int end = start + Math.round(icon.aspect * EmojiRenderer.EMOJI_SIZE);
        int available = x + width - end;
        int dots = font.getStringWidth("...");
        if (available < dots) return false;

        if (font.getStringWidth(suffix) > available) {
            if (mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + font.FONT_HEIGHT) tooltip.accept(
                text.substring(token.length())
                    .trim());
            suffix = font.trimStringToWidth(suffix, available - dots) + "...";
        }
        font.drawStringWithShadow(prefix, x, y, 0xFFFFFF);
        GL11.glPushMatrix();
        try {
            GL11.glTranslatef(start, y - 1, 0);
            GL11.glScalef(icon.aspect, 1, 1);
            EmojiRenderer.renderQuad(new CatalogueBadge(match.getEmoji(), icon), 0, 0);
        } finally {
            GL11.glPopMatrix();
        }
        font.drawStringWithShadow(suffix, end, y, 0xFFFFFF);
        return true;
    }
}
