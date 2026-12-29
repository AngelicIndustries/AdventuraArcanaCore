package industries.angelic.adventuraarcanacore.compat.config;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;

import carbonconfiglib.gui.base.helpers.Align;
import carbonconfiglib.gui.base.helpers.GuiUtils;
import carbonconfiglib.gui.base.widgets.CarbonButton;
import industries.angelic.salamander.skin.expression.FaceIcon;

/** Only instantiated for Salamander's registered editor. Hover timing belongs to this button. */
public final class ExpressionButton extends CarbonButton {

    private static final int SIZE = 12;
    private static final int GAP = 4;
    private final FaceIcon face = new FaceIcon();
    private final String label;

    public ExpressionButton(int x, int y, int width, int height, IChatComponent text, Runnable open) {
        super(x, y, width, height, new ChatComponentText(""), button -> open.run());
        label = text.getFormattedText();
    }

    @Override
    public void render(int mouseX, int mouseY, float partialTicks) {
        super.render(mouseX, mouseY, partialTicks);
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        // Keep the icon still while Carbon scrolls a long translation beside it.
        int space = Math.min(font.getStringWidth(label), getWidth() - SIZE - GAP - 8);
        int left = getX() + (getWidth() - space - GAP - SIZE) / 2;
        boolean hovered = isActive() && isHovered();
        int tint = !isActive() ? 0xFFA0A0A0 : hovered ? 0xFFFFFFA0 : 0xFFE0E0E0;
        face.draw(left, getY() + (getHeight() - SIZE) / 2.0F, SIZE, SIZE, tint, hovered);
        GuiUtils.drawScrollingShadowText(
            font,
            label,
            left + SIZE + GAP,
            getY() + 2,
            space,
            getHeight() - 4,
            Align.CENTER,
            tint,
            0L);
    }
}
