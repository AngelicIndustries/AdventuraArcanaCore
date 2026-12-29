package industries.angelic.adventuraarcanacore.compat.controls;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.util.ResourceLocation;

import industries.angelic.adventuraarcanacore.AdventuraArcanaCore;
import industries.angelic.minemoticon.api.MinemoticonApi;

public final class ShortcutInfo {

    private static final String PREFIX = "aacui";
    private static final String NAME = "info";
    private static final String SUFFIX = " :" + PREFIX + "/" + NAME + ":";
    private static boolean registered;

    private ShortcutInfo() {}

    public static void register() {
        Registration.register();
        registered = true;
    }

    public static String suffix(FontRenderer font) {
        // Skip the raw token if emoji rendering is disabled or still loading.
        return registered && font.getStringWidth(SUFFIX) <= font.getStringWidth(" ") + 10 ? SUFFIX : "";
    }

    public static int labelMatch(String text, int index, int length) {
        if (index >= 0 && text.endsWith(SUFFIX) && index + length > text.length() - SUFFIX.length()) return -1;
        return index;
    }

    private static final class Registration {

        private static void register() {
            MinemoticonApi.registerResourceEmoji(
                PREFIX,
                NAME,
                "Controls",
                new ResourceLocation(AdventuraArcanaCore.MODID, "emojis/info-box.png"),
                true);
        }
    }
}
