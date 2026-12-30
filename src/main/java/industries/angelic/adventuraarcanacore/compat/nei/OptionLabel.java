package industries.angelic.adventuraarcanacore.compat.nei;

import java.util.List;

import net.minecraft.client.gui.FontRenderer;

import codechicken.lib.gui.GuiDraw;
import codechicken.nei.NEIClientUtils;

public final class OptionLabel {

    private OptionLabel() {}

    @FunctionalInterface
    public interface Drawer {

        void call(String text, int x, int y, int color);
    }

    public static void draw(String label, int x, int y, int color, int right, Drawer draw) {
        int width = right - x - 6;
        FontRenderer font = GuiDraw.fontRenderer;
        if (font.getStringWidth(label) <= width) {
            draw.call(label, x, y, color);
            return;
        }
        if (width < 24 || font.FONT_HEIGHT > 10) {
            if (width >= font.getStringWidth("..."))
                draw.call(NEIClientUtils.cropText(font, label, width), x, y, color);
            return;
        }
        List<?> lines = font.listFormattedStringToWidth(label, width);
        for (int i = 0; i < Math.min(2, lines.size()); i++) {
            String line = (String) lines.get(i);
            if (i == 1 && lines.size() > 2)
                line = font.trimStringToWidth(line, width - font.getStringWidth("...")) + "...";
            draw.call(line, x, 10 + (i - 1) * font.FONT_HEIGHT, color);
        }
    }
}
