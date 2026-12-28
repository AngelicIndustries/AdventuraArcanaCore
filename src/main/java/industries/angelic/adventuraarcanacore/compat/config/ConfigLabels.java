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

    static String readable(String raw) {
        String name = WORDS.matcher(raw)
            .replaceAll(" ")
            .trim();
        if (name.isEmpty()) return raw;
        return Character.toUpperCase(name.charAt(0)) + name.substring(1);
    }
}
