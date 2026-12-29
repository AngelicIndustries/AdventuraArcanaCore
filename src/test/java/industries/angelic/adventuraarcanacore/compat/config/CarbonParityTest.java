package industries.angelic.adventuraarcanacore.compat.config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import net.minecraftforge.common.config.Configuration;

import org.junit.Test;

public class CarbonParityTest {

    @Test
    public void forgeChangeIdsAreScopedToTheLiveConfig() {
        Configuration general = new Configuration();
        Configuration chunks = new Configuration();
        assertEquals("general", CarbonConfigs.eventId(general, null, general, chunks));
        assertEquals("chunkLoader", CarbonConfigs.eventId(chunks, null, general, chunks));
        assertEquals("other", CarbonConfigs.eventId(general, "other", general, chunks));
        assertNull(CarbonConfigs.eventId(new Configuration(), null, general, chunks));
    }

    @Test
    public void onlyApplyRestartWarningsToTheOriginalCategories() {
        Configuration config = new Configuration();
        config.get("world of color", "flag", true);
        config.get("general", "flag", true);
        ConfigRestarts.inherit(config, "VillageNames");
        assertTrue(
            config.getCategory("world of color")
                .get("flag")
                .requiresMcRestart());
        assertFalse(
            config.getCategory("general")
                .get("flag")
                .requiresMcRestart());
        assertTrue(ConfigScreenRestarts.requiresGame("reccomplex", "general"));
        assertFalse(ConfigScreenRestarts.requiresGame("reccomplex", "visuals"));
        assertFalse(ConfigScreenRestarts.requiresGame("other", "world of color"));
    }
}
