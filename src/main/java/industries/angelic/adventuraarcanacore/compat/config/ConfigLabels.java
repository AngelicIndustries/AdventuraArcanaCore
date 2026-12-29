package industries.angelic.adventuraarcanacore.compat.config;

import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/** Only the display text changes. Never rewrite a property, config path or translated sentence. */
public final class ConfigLabels {

    private static final Pattern WORDS = Pattern.compile("(?<=[a-z0-9])(?=[A-Z])|(?<=[A-Z])(?=[A-Z][a-z])|[_.-]+");
    private static ConfigLabels current = new ConfigLabels(Collections.emptyMap());
    private final Map<String, String> translations;
    private Map<String, String> aliases;

    ConfigLabels(Map<String, String> translations) {
        this.translations = translations;
    }

    public static void reload(Map<String, String> translations) {
        current = new ConfigLabels(translations);
    }

    static ConfigLabels current() {
        return current;
    }

    String lookup(String key) {
        if (key == null || key.isEmpty()) return null;
        String value = translations.get(key);
        if (value == null && key.contains(".")) {
            if (aliases == null) {
                aliases = new HashMap<>();
                for (String candidate : translations.keySet()) {
                    if (candidate.contains("."))
                        aliases.merge(candidate.toLowerCase(Locale.ROOT), candidate, (a, b) -> "");
                }
            }
            String match = aliases.get(key.toLowerCase(Locale.ROOT));
            if (match != null && !match.isEmpty()) value = translations.get(match);
        }
        return value == null || value.isEmpty() || value.equals(key) ? null : value;
    }

    String text(String scoped, String nativeKey) {
        String override = translations.get(scoped);
        return override == null ? lookup(nativeKey) : override;
    }

    String label(String scoped, String nativeKey, String raw) {
        String value = text(scoped, nativeKey);
        return value == null ? readable(raw) : value;
    }

    private static final String PICKUP = "anextratouch:item.pickup.";

    static String pickupMod(String id) {
        if (!id.startsWith(PICKUP)) return null;
        int end = id.indexOf('.', PICKUP.length());
        return end > PICKUP.length() && end < id.length() - 1 ? id.substring(PICKUP.length(), end) : null;
    }

    static String soundName(String id) {
        String mod = pickupMod(id);
        if (mod != null) {
            String item = id.substring(PICKUP.length() + mod.length() + 1);
            if (item.startsWith("item.") || item.startsWith("tile.")) item = item.substring(5);
            if (item.endsWith("Item") && item.length() > 4) item = item.substring(0, item.length() - 4);
            return readable("pickup." + item);
        }
        String path = id.substring(id.indexOf(':') + 1);
        // AA Soundscape puts the pack, module and biome before an already descriptive event.
        if (path.startsWith("aamix.")) return readable(path.substring(path.lastIndexOf('.') + 1));
        if (path.startsWith("mob.")) path = path.substring(4);
        return readable(path);
    }

    static String readable(String raw) {
        String name = WORDS.matcher(raw)
            .replaceAll(" ")
            .trim();
        if (name.isEmpty()) return raw;
        return Character.toUpperCase(name.charAt(0)) + name.substring(1);
    }
}
