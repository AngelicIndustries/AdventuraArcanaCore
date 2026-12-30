package industries.angelic.adventuraarcanacore.compat.config;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;

import net.minecraft.util.EnumChatFormatting;

/** Wrap at the actual drawing width. Whole physical pixels keep the bitmap font sharp. */
public final class CarbonDescription {

    public final List<String> lines;
    public final float scale;
    public final int rows;
    public final int pages;

    private CarbonDescription(List<String> lines, float scale, int rows) {
        this.lines = lines;
        this.scale = scale;
        this.rows = rows;
        this.pages = Math.max(1, (lines.size() + rows - 1) / rows);
    }

    public static CarbonDescription fit(int width, int height, int fontHeight, int guiScale,
        IntFunction<List<String>> wrap) {
        int minimum = (guiScale + 1) / 2;
        for (int pixels = guiScale;; pixels--) {
            float scale = (float) pixels / guiScale;
            int rows = Math.max(1, height * guiScale / (fontHeight * pixels));
            List<String> lines = wrap.apply(Math.max(1, width * guiScale / pixels));
            if (lines.size() <= rows) return new CarbonDescription(lines, scale, rows);
            List<String> compact = new ArrayList<>();
            for (String line : lines) {
                if (!EnumChatFormatting.getTextWithoutFormattingCodes(line)
                    .trim()
                    .isEmpty()) compact.add(line);
            }
            if (compact.size() <= rows || pixels == minimum) return new CarbonDescription(compact, scale, rows);
        }
    }
}
