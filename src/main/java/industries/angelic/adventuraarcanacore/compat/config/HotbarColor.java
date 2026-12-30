package industries.angelic.adventuraarcanacore.compat.config;

import com.gtnewhorizon.gtnhlib.config.ConfigurationManager;

import industries.angelic.adventuraarcanacore.mixins.late.dashboard.AccessorHotbarConfig;

public final class HotbarColor {

    private static final int[] CHAT_COLORS = { 0x000000, 0x0000AA, 0x00AA00, 0x00AAAA, 0xAA0000, 0xAA00AA, 0xFFAA00,
        0xAAAAAA, 0x555555, 0x5555FF, 0x55FF55, 0x55FFFF, 0xFF5555, 0xFF55FF, 0xFFFF55, 0xFFFFFF };
    private static String last;
    private static int rgb;

    private HotbarColor() {}

    public static int legacy() {
        return CHAT_COLORS[Math.max(0, Math.min(15, AccessorHotbarConfig.adventuraarcanacore$getChatColor()))];
    }

    public static String override() {
        String value = AccessorHotbarConfig.adventuraarcanacore$getRGB();
        return value == null ? "" : value;
    }

    public static int current() {
        String value = override();
        if (value.isEmpty()) return legacy();
        // Dashboard draws all nine slots every frame.
        if (!value.equals(last)) {
            last = value;
            rgb = ColorFormat.HASH_RGB.parse(value) & 0xFFFFFF;
        }
        return rgb;
    }

    public static void clear() {
        AccessorHotbarConfig.adventuraarcanacore$setRGB("");
    }

    public static void pick() {
        int original = current();
        AngelColorPicker.open(original, false, value -> {
            if ((value & 0xFFFFFF) == original) return;
            try {
                Class<?> config = Class.forName("com.gtnewhorizons.dashboard.DashboardConfig");
                AccessorHotbarConfig.adventuraarcanacore$setRGB(ColorFormat.HASH_RGB.format(value));
                ConfigurationManager.save(config);
            } catch (ClassNotFoundException missing) {
                throw new IllegalStateException(missing);
            }
        });
    }
}
