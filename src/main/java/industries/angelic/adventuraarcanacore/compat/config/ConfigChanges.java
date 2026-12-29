package industries.angelic.adventuraarcanacore.compat.config;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

import net.minecraft.client.Minecraft;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;

import industries.angelic.adventuraarcanacore.AdventuraArcanaCore;

/** GTNHLib's own editor runs a field parser after editing. Carbon only writes the underlying Property. */
public final class ConfigChanges {

    private static final Map<Configuration, Map<String, Map<String, Runnable>>> fields = new IdentityHashMap<>();

    private ConfigChanges() {}

    public static void bind(Configuration config, String category, String name, Runnable apply) {
        fields.computeIfAbsent(config, ignored -> new HashMap<>())
            .computeIfAbsent(category, ignored -> new HashMap<>())
            .put(name, apply);
    }

    public static Runnable collect(Configuration config, Predicate<Property> changed) {
        Map<String, Map<String, Runnable>> categories = fields.get(config);
        if (categories == null) return null;
        boolean inWorld = Minecraft.getMinecraft().theWorld != null;
        List<Runnable> updates = new ArrayList<>();
        Set<Runnable> scheduled = new HashSet<>();
        categories.forEach((category, bindings) -> {
            if (!config.hasCategory(category)) return;
            bindings.forEach((name, apply) -> {
                Property property = config.getCategory(category)
                    .get(name);
                if (property == null || property.requiresMcRestart() || inWorld && property.requiresWorldRestart())
                    return;
                if (!changed.test(property) || !scheduled.add(apply)) return;
                updates.add(() -> {
                    try {
                        apply.run();
                    } catch (RuntimeException | LinkageError failure) {
                        AdventuraArcanaCore.LOG
                            .warn("Could not apply " + config.getConfigFile() + " " + category + "." + name, failure);
                    }
                });
            });
        });
        return () -> updates.forEach(Runnable::run);
    }
}
