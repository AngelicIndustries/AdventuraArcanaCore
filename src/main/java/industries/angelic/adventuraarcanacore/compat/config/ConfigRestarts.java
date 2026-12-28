package industries.angelic.adventuraarcanacore.compat.config;

import net.minecraftforge.common.config.ConfigCategory;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;

/** Carbon checks properties both when drawing rows and when deciding what to tell listeners. */
public final class ConfigRestarts {

    private ConfigRestarts() {}

    public static void inherit(Configuration config) {
        for (String name : config.getCategoryNames()) {
            inherit(config.getCategory(name));
        }
    }

    static void inherit(ConfigCategory category) {
        boolean game = false;
        boolean world = false;
        for (ConfigCategory parent = category; parent != null; parent = parent.parent) {
            game |= parent.requiresMcRestart();
            world |= parent.requiresWorldRestart();
        }
        if (!game && !world) return;
        for (Property property : category.values()) {
            if (game) property.setRequiresMcRestart(true);
            else if (!property.requiresMcRestart()) property.setRequiresWorldRestart(true);
        }
    }
}
