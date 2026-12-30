package industries.angelic.adventuraarcanacore.compat.config;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Netherlicious includes the decimal default and an equals sign in each Forge key. */
public final class NetherColors {

    private static final String CATEGORY = "6 biome fog and sky color";
    private static final String PREFIX = "netherlicious.Biome_Configuration.cfg.";
    private static final Pattern KEY = Pattern
        .compile("(.+), Default Color =([0-9]{1,8}), Uses Decimal", Pattern.CASE_INSENSITIVE);

    private NetherColors() {}

    static boolean category(String mod, String name) {
        return "netherlicious".equals(mod) && (CATEGORY.equals(name) || (CATEGORY + " natura").equals(name));
    }

    static String biome(String path, String property) {
        if (!path.startsWith(PREFIX)) return null;
        if (!path.equals(PREFIX + CATEGORY + "." + property) && !path.equals(PREFIX + CATEGORY + " natura." + property))
            return null;
        Matcher match = KEY.matcher(property);
        return match.matches() ? match.group(1) : null;
    }

    public static String defaultColor(String property) {
        Matcher match = KEY.matcher(property);
        return match.matches() ? match.group(2) : null;
    }
}
