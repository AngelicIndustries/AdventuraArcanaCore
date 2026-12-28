package industries.angelic.adventuraarcanacore.compat.config;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import net.minecraftforge.common.config.ConfigCategory;
import net.minecraftforge.common.config.Property;

import org.junit.Test;

public class ConfigBackupTest {

    @Test
    public void keepsReferencesAndComparesListsByContent() {
        ConfigCategory category = new ConfigCategory("display");
        Property flag = new Property("flag", "true", Property.Type.BOOLEAN).setRequiresMcRestart(true);
        Property names = new Property("names", new String[] { "one" }, Property.Type.STRING);
        category.put("flag", flag);
        category.put("names", names);
        Map<String, Property> previous = new HashMap<>(category);
        Set<Property> changed = new HashSet<>();

        category.put("flag", new Property("flag", "false", Property.Type.BOOLEAN));
        category.put("names", new Property("names", new String[] { "one" }, Property.Type.STRING));
        ConfigBackup.merge(category, previous, changed);
        assertSame(flag, category.get("flag"));
        assertSame(names, category.get("names"));
        assertFalse(flag.getBoolean());
        assertTrue(flag.requiresMcRestart());
        assertEquals(1, changed.size());
        assertTrue(changed.contains(flag));

        changed.clear();
        category.put("flag", new Property("flag", "false", Property.Type.BOOLEAN));
        category.put("names", new Property("names", new String[] { "two", "three" }, Property.Type.STRING));
        ConfigBackup.merge(category, previous, changed);
        assertArrayEquals(new String[] { "two", "three" }, names.getStringList());
        assertEquals(1, changed.size());
        assertTrue(changed.contains(names));
    }
}
