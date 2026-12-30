package industries.angelic.adventuraarcanacore.gui;

import java.util.regex.Pattern;

import net.minecraftforge.common.config.Configuration;

import industries.angelic.adventuraarcanacore.AdventuraArcanaCore;
import industries.angelic.adventuraarcanacore.Config;

/** The common config also loads on dedicated servers. Keep client classes out of it. */
public final class ButtonStyle {

    private static final String CATEGORY = Config.Categories.BUTTONS;
    private static final String KEY = AdventuraArcanaCore.MODID + ".config.buttons";
    private static final Pattern RGB = Pattern.compile("#?[0-9a-fA-F]{6}");
    private static final String HONEY = "#F5AB42";
    public static final ButtonStyle DEFAULT = new ButtonStyle(
        true,
        "minecraft:textures/blocks/planks_spruce.png",
        HONEY,
        30);

    final boolean enabled;
    final boolean stoneWaystoneEntries;
    final boolean catalogue;
    final boolean serverUtilities;
    final boolean cookingForBlockheads;
    final boolean nei;
    private final boolean neiDisabledContrast;
    final String texture;
    final int hoverColor;
    final int hoverOpacity;

    ButtonStyle(boolean enabled, String texture, String color, int opacity) {
        this(enabled, texture, color, opacity, true, true, true, true, true, true);
    }

    private ButtonStyle(boolean enabled, String texture, String color, int opacity, boolean stoneWaystoneEntries,
        boolean catalogue, boolean serverUtilities, boolean cookingForBlockheads, boolean nei,
        boolean neiDisabledContrast) {
        this.neiDisabledContrast = neiDisabledContrast;
        this.nei = nei;
        this.cookingForBlockheads = cookingForBlockheads;
        this.catalogue = catalogue;
        this.serverUtilities = serverUtilities;
        this.stoneWaystoneEntries = stoneWaystoneEntries;
        this.enabled = enabled;
        this.texture = texture.trim();
        String hex = RGB.matcher(color.trim())
            .matches() ? color.trim() : HONEY;
        hoverColor = Integer.parseInt(hex.startsWith("#") ? hex.substring(1) : hex, 16);
        hoverOpacity = Math.max(0, Math.min(100, opacity));
    }

    public boolean improveNeiContrast() {
        return enabled && nei && neiDisabledContrast;
    }

    public static ButtonStyle read(Configuration config) {
        config.setCategoryLanguageKey(CATEGORY, KEY);
        config.setCategoryComment(CATEGORY, "Vanilla and supported mod buttons. Client only.");
        return new ButtonStyle(
            config.getBoolean("enabled", CATEGORY, DEFAULT.enabled, "Use textured buttons.", KEY + ".enabled"),
            config.getString(
                "texture",
                CATEGORY,
                DEFAULT.texture,
                "Tile this PNG across each button. Use modid:textures/blocks/name.png. Animated textures use their first frame.",
                KEY + ".texture"),
            config
                .getString("hoverColor", CATEGORY, HONEY, "Hover overlay color in #RRGGBB.", KEY + ".hoverColor", RGB),
            config.getInt(
                "hoverOpacity",
                CATEGORY,
                DEFAULT.hoverOpacity,
                0,
                100,
                "Hover overlay opacity as a percentage. 0 keeps the texture unchanged, 100 hides it.",
                KEY + ".hoverOpacity"),
            config.getBoolean(
                "stoneWaystoneEntries",
                CATEGORY,
                DEFAULT.stoneWaystoneEntries,
                "Keep the original stone buttons for Waystones destinations. Turn off to use the configured texture.",
                KEY + ".stoneWaystoneEntries"),
            config
                .getBoolean("catalogue", CATEGORY, true, "Apply the button texture to Catalogue.", KEY + ".catalogue"),
            config.getBoolean(
                "serverUtilities",
                CATEGORY,
                true,
                "Apply the button texture to ServerUtilities. Keep status colors.",
                KEY + ".serverUtilities"),
            config.getBoolean(
                "cookingForBlockheads",
                CATEGORY,
                true,
                "Apply the button texture to Cooking for Blockheads sorting controls and brighten dark icons.",
                KEY + ".cookingForBlockheads"),
            config.getBoolean(
                "nei",
                CATEGORY,
                true,
                "Apply the button texture to NEI navigation and recipe actions.",
                KEY + ".nei"),
            config.getBoolean(
                "neiDisabledContrast",
                CATEGORY,
                true,
                "Brighten NEI's default disabled labels and recipe icons on textured buttons. Keep custom theme colors.",
                KEY + ".neiDisabledContrast"));
    }
}
