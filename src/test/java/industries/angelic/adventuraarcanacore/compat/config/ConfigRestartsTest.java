package industries.angelic.adventuraarcanacore.compat.config;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import net.minecraftforge.common.config.ConfigCategory;
import net.minecraftforge.common.config.Property;

import org.junit.Test;

public class ConfigRestartsTest {

    private static Property add(ConfigCategory category, String name) {
        Property property = new Property(name, "true", Property.Type.BOOLEAN);
        category.put(name, property);
        return property;
    }

    @Test
    public void inheritsStrongestAncestorAcrossNestedCategories() {
        ConfigCategory root = new ConfigCategory("root").setRequiresMcRestart(true);
        ConfigCategory child = new ConfigCategory("child", root).setRequiresWorldRestart(true);
        Property field = add(child, "flag");
        ConfigRestarts.inherit(child);
        assertTrue(field.requiresMcRestart());
        assertTrue(field.getBoolean());
        assertFalse(field.hasChanged());
    }

    @Test
    public void preservesStricterPropertiesAndUnrelatedLiveOptions() {
        ConfigCategory world = new ConfigCategory("world").setRequiresWorldRestart(true);
        ConfigCategory live = new ConfigCategory("live");
        Property field = add(world, "flag");
        Property stricter = add(world, "stricter").setRequiresMcRestart(true);
        Property untouched = add(live, "flag");
        ConfigRestarts.inherit(world);
        ConfigRestarts.inherit(live);
        assertTrue(field.requiresWorldRestart());
        assertFalse(field.requiresMcRestart());
        assertTrue(stricter.requiresMcRestart());
        assertFalse(untouched.requiresWorldRestart());
        assertFalse(untouched.requiresMcRestart());
    }
}
