package industries.angelic.adventuraarcanacore.compat.config;

/** Widths are measured in scaled GUI pixels. Carbon splits the label area evenly for three columns. */
public final class CarbonColumns {

    private CarbonColumns() {}

    public static boolean compact(int width) {
        return width < 660;
    }

    public static float labelFraction(int width, int columns, float original) {
        if (columns < 2 || width <= 0) return original;
        // Leave at least 166 pixels for a value, its edit controls and the scrollbar.
        int target = columns == 3 ? 450 : 280;
        int budget = Math.min(target, Math.min(width - 166, Math.round(width * 0.57F)));
        return Math.max(original, (float) budget / width);
    }
}
