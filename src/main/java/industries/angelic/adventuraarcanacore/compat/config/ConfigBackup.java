package industries.angelic.adventuraarcanacore.compat.config;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import net.minecraftforge.common.config.ConfigCategory;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;

/** Forge replaces Property instances on load. Keep the mod's original defaults, flags and editor references. */
public final class ConfigBackup {

    private ConfigBackup() {}

    public static Set<Property> reload(Configuration config) throws ReflectiveOperationException {
        Map<String, Map<String, Property>> previous = new HashMap<>();
        for (String name : config.getCategoryNames()) {
            previous.put(name, new HashMap<>(config.getCategory(name)));
        }
        config.load();
        Set<Property> changed = new HashSet<>();
        previous.forEach(
            (category, properties) -> {
                if (config.hasCategory(category)) merge(config.getCategory(category), properties, changed);
            });
        // Configuration.load normally ends with this step. Reattaching the original objects marked them dirty again.
        Method reset = Configuration.class.getDeclaredMethod("resetChangedState");
        reset.setAccessible(true);
        reset.invoke(config);
        return changed;
    }

    static void merge(ConfigCategory category, Map<String, Property> previous, Set<Property> changed) {
        previous.forEach((name, original) -> {
            Property loaded = category.get(name);
            if (loaded == null || loaded == original || loaded.isList() != original.isList()) return;
            category.put(name, original);
            if (original.isList()) {
                if (Arrays.equals(original.getStringList(), loaded.getStringList())) return;
                original.set(loaded.getStringList());
            } else {
                if (Objects.equals(original.getString(), loaded.getString())) return;
                original.set(loaded.getString());
            }
            changed.add(original);
        });
    }
}
