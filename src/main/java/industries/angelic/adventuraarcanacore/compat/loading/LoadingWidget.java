package industries.angelic.adventuraarcanacore.compat.loading;

import java.util.regex.Pattern;

import net.minecraftforge.common.config.Configuration;

import industries.angelic.adventuraarcanacore.AdventuraArcanaCore;
import industries.angelic.adventuraarcanacore.Config;

/** A single set of options for the game and panorama renderers. */
public final class LoadingWidget {

    private static final Pattern RGB = Pattern.compile("#?[0-9a-fA-F]{6}");
    private static final String DEFAULT_COLOR = "#4DEC29";
    private static final String CATEGORY = Config.Categories.LOADING_WIDGET;
    private static final String KEY = AdventuraArcanaCore.MODID + ".config.loadingWidget";
    public static final LoadingWidget DEFAULT = new LoadingWidget(DEFAULT_COLOR, 50, 90, 87.5f, 100);

    final int color;
    final float centerX, centerY, width, scale;

    LoadingWidget(String color, float centerX, float centerY, float width, float scale) {
        String hex = RGB.matcher(color)
            .matches() ? color : DEFAULT_COLOR;
        this.color = 0xff000000 | Integer.parseInt(hex.startsWith("#") ? hex.substring(1) : hex, 16);
        this.centerX = centerX;
        this.centerY = centerY;
        this.width = width;
        this.scale = scale;
    }

    public static LoadingWidget read(Configuration config) {
        config.setCategoryLanguageKey(CATEGORY, KEY);
        config.setCategoryComment(
            CATEGORY,
            "World loading progress over FluxLoading. Requires worldLoadingInfo. Client only.");
        return new LoadingWidget(
            config
                .getString("barColor", CATEGORY, DEFAULT_COLOR, "Filled bar color in #RRGGBB.", KEY + ".barColor", RGB),
            percent(
                config,
                "centerX",
                DEFAULT.centerX,
                0,
                100,
                "Horizontal center as a percentage of screen width. 0 is left, 100 is right."),
            percent(
                config,
                "centerY",
                DEFAULT.centerY,
                0,
                100,
                "Vertical center as a percentage of screen height. 0 is top, 100 is bottom."),
            percent(
                config,
                "width",
                DEFAULT.width,
                25,
                100,
                "Width as a percentage of screen width. The widget stays inside the screen."),
            percent(
                config,
                "scale",
                DEFAULT.scale,
                50,
                300,
                "Text size and bar thickness as a percentage of Minecraft's GUI scale. Reduced if needed to fit."));
    }

    private static float percent(Configuration config, String name, float fallback, float min, float max,
        String comment) {
        double value = config.get(CATEGORY, name, fallback, comment, min, max)
            .setLanguageKey(KEY + "." + name)
            .getDouble(fallback);
        return Double.isFinite(value) ? (float) Math.max(min, Math.min(max, value)) : fallback;
    }
}
