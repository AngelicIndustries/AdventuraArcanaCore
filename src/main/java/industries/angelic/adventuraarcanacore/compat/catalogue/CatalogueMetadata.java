package industries.angelic.adventuraarcanacore.compat.catalogue;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;

import industries.angelic.adventuraarcanacore.AdventuraArcanaCore;

/** Local fallbacks for Catalogue Vintage. Never modify an FML mod container or contact a website. */
public final class CatalogueMetadata {

    static final String[] FILES = { "angelic", "third-party-a-l", "third-party-m-z", "logos" };
    private static final Pattern FORMATTING = Pattern.compile("(?i)\u00a7[0-9a-fk-or]");
    private static final Map<String, Map<String, String>> ENTRIES = load();

    private CatalogueMetadata() {}

    public static String get(String modId, String key) {
        Map<String, String> fields = ENTRIES.get(modId);
        return fields == null ? null : fields.get(key);
    }

    // Salutation 1.0.2 ships a literal version placeholder and the previous internal version.
    public static String version(String modId, String display, String original) {
        if (!"${version}".equals(display)) return original;
        String version = get(modId, "version");
        return version == null ? original : version;
    }

    // Catalogue treats any nonblank text as a clickable URL, including colour codes and author notes.
    public static String link(String modId, String key, String original) {
        if (original != null && !original.trim()
            .isEmpty()) {
            String value = FORMATTING.matcher(original)
                .replaceAll("")
                .trim();
            // Route only the retired origin through the archive. Respect later homepage changes.
            if ("plantmegapack".equals(modId) && "website".equals(key)
                && ("http://10paksmods.net".equals(value) || "http://10paksmods.net/".equals(value))) {
                return get(modId, key);
            }
            if (webLink(value)) return value;
            if (webLink("https://" + value)) return "https://" + value;
        }
        return get(modId, key);
    }

    static boolean webLink(String value) {
        try {
            URI uri = new URI(value);
            return ("https".equalsIgnoreCase(uri.getScheme()) || "http".equalsIgnoreCase(uri.getScheme()))
                && uri.getHost() != null
                && uri.getHost()
                    .contains(".");
        } catch (URISyntaxException invalid) {
            return false;
        }
    }

    private static Map<String, Map<String, String>> load() {
        Map<String, Map<String, String>> entries = new HashMap<>();
        for (String file : FILES) {
            try {
                read(file).forEach((id, fields) -> {
                    Map<String, String> entry = entries.computeIfAbsent(id, ignored -> new HashMap<>());
                    fields.forEach(entry::putIfAbsent);
                });
            } catch (IOException | JsonParseException e) {
                AdventuraArcanaCore.LOG.warn("Could not read Catalogue metadata from {}.json", file, e);
            }
        }
        return entries;
    }

    static Map<String, Map<String, String>> read(String file) throws IOException {
        String path = "/assets/adventuraarcanacore/catalogue/" + file + ".json";
        try (InputStream stream = CatalogueMetadata.class.getResourceAsStream(path)) {
            if (stream == null) throw new IOException("Missing " + path);
            return new Gson().fromJson(
                new InputStreamReader(stream, StandardCharsets.UTF_8),
                new TypeToken<Map<String, Map<String, String>>>() {}.getType());
        }
    }
}
