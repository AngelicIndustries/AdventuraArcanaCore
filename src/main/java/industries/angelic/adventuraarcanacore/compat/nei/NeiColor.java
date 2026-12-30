package industries.angelic.adventuraarcanacore.compat.nei;

import java.util.Locale;

/** NEI stores these colours as hex strings in ordinary integer fields. */
public enum NeiColor {

    MARKER("bookmarks.recipeMarkerColor", "FFADADAD"),
    NAME("itemzoom.nameColor", "FFFFFFFF"),
    HISTORY("history.color", "EE555555"),
    CRAFTABLES("craftables.color", "EE555555"),
    EXPANDED("collapsibleItems.expandedColor", "335555EE"),
    COLLAPSED("collapsibleItems.collapsedColor", "335555EE");

    public final String path;
    public final String defaultValue;

    NeiColor(String path, String defaultValue) {
        this.path = path;
        this.defaultValue = defaultValue;
    }

    public static NeiColor find(String key) {
        for (NeiColor color : values()) {
            if (key.equals("inventory." + color.path)) return color;
        }
        return null;
    }

    public int argb(int value) {
        // NEI's six-digit recipe marker is opaque. Panel colours can be fully transparent.
        return this == MARKER && value >>> 24 == 0 ? value | 0xFF000000 : value;
    }

    public String encode(int value) {
        if (this == MARKER && value >>> 24 == 255) return String.format(Locale.ROOT, "0x%06x", value & 0xFFFFFF);
        return String.format(Locale.ROOT, "0x%08x", value);
    }
}
