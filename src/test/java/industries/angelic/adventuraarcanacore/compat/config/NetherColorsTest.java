package industries.angelic.adventuraarcanacore.compat.config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class NetherColorsTest {

    private static final String COLORS = "6 biome fog and sky color";
    private static final String FILE = "netherlicious.Biome_Configuration.cfg.";

    @Test
    public void keepStableTranslationKeysInBothColorGroups() {
        String valley = "Soul Sand Valley, Default Color =47821, Uses Decimal";
        String cave = "Tainted Schroom Cave, Default Color =12910706, Uses Decimal";
        assertEquals("Soul Sand Valley", NetherColors.biome(FILE + COLORS + "." + valley, valley));
        assertEquals("Tainted Schroom Cave", NetherColors.biome(FILE + COLORS + " natura." + cave, cave));
        assertNull(NetherColors.biome(FILE + "2 biome ids." + valley, valley));
        assertNull(NetherColors.biome("other." + COLORS + "." + valley, valley));
        assertNull(NetherColors.biome(FILE + COLORS + ".Other", "Other"));
    }

    @Test
    public void defaultSurvivesCarbonLowercasing() {
        assertEquals("47821", NetherColors.defaultColor("soul sand valley, default color =47821, uses decimal"));
        assertNull(NetherColors.defaultColor("Soul Sand Valley, Default Color =?, Uses Decimal"));
    }

    @Test
    public void flagOnlyTheTwoStartupColorGroups() {
        assertTrue(ConfigScreenRestarts.requiresGame("netherlicious", COLORS));
        assertTrue(ConfigScreenRestarts.requiresGame("netherlicious", COLORS + " natura"));
        assertFalse(ConfigScreenRestarts.requiresGame("netherlicious", "3 biome weights"));
        assertFalse(ConfigScreenRestarts.requiresGame("other", COLORS));
    }
}
