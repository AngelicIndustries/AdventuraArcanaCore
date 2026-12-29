package industries.angelic.adventuraarcanacore.compat.config;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Locale;

import net.minecraft.client.Minecraft;
import net.minecraftforge.common.config.Configuration;

import com.gtnewhorizon.gtnhlib.config.Config;
import com.gtnewhorizon.gtnhlib.config.ConfigFieldParser;

/** Use the parser that GTNHLib's editor uses, limited to the property that changed. */
final class GtnhFields {

    private GtnhFields() {}

    static void bind(Class<?> type, Configuration config) throws IllegalAccessException {
        Config spec = type.getAnnotation(Config.class);
        if (spec != null) bind(
            type,
            null,
            config,
            spec.category()
                .toLowerCase(Locale.ROOT),
            false);
    }

    private static void bind(Class<?> type, Object instance, Configuration config, String category,
        boolean inheritedSync) throws IllegalAccessException {
        Config.Sync group = type.getAnnotation(Config.Sync.class);
        boolean synced = group == null ? inheritedSync : group.value();
        for (Field field : type.getDeclaredFields()) {
            if (field.isSynthetic() || field.isAnnotationPresent(Config.Ignore.class)) continue;
            if (instance == null && !Modifier.isStatic(field.getModifiers())) continue;
            String name = ConfigFieldParser.getFieldName(field);
            Config.Sync sync = field.getAnnotation(Config.Sync.class);
            boolean server = sync == null ? synced : sync.value();
            if (!ConfigFieldParser.canParse(field)) {
                String child = (category.isEmpty() ? "" : category + ".") + name.toLowerCase(Locale.ROOT);
                if (!config.hasCategory(child)) continue;
                field.setAccessible(true);
                Object nested = field.get(instance);
                if (nested != null) bind(field.getType(), nested, config, child, server);
            } else if (config.hasKey(category, name)) {
                field.setAccessible(true);
                ConfigChanges.bind(config, category, name, () -> {
                    // Menu edits configure the next local world. Never overwrite a running server's synced values,
                    // even if Carbon's category restart patch is disabled.
                    if (server && Minecraft.getMinecraft().theWorld != null) return;
                    ConfigFieldParser.loadField(
                        instance,
                        field,
                        config,
                        category,
                        config.getCategory(category)
                            .get(name)
                            .getLanguageKey());
                });
            }
        }
    }
}
