package industries.angelic.adventuraarcanacore;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;

import org.junit.Test;

import industries.angelic.adventuraarcanacore.core.InventoryChatMode;

public class InventoryChatConfigTest {

    @Test
    public void wrapIsTheDefaultAndAllModesSurviveSync() {
        Configuration config = new Configuration();
        assertEquals(InventoryChatMode.WRAP, Config.readInventoryChat(config));
        Property value = config.getCategory("patches")
            .get("inventoryChat");
        assertArrayEquals(new String[] { "off", "wrap", "fade" }, value.getValidValues());
        assertTrue(value.requiresMcRestart());
        value.set("fade");
        assertEquals(InventoryChatMode.FADE, Config.readInventoryChat(config));
        value.set("off");
        assertEquals(InventoryChatMode.OFF, Config.readInventoryChat(config));
        value.set("invalid");
        assertEquals(InventoryChatMode.WRAP, Config.readInventoryChat(config));
        assertEquals("wrap", value.getString());
    }

    @Test
    public void oldBooleansBecomeAChoiceWithoutLosingOptOut() {
        for (boolean enabled : new boolean[] { false, true }) {
            Configuration config = new Configuration();
            config.get("patches", "inventoryChat", enabled);
            Config.readInventoryChat(config);
            Property value = config.getCategory("patches")
                .get("inventoryChat");
            assertEquals(Property.Type.STRING, value.getType());
            assertEquals(enabled ? "wrap" : "off", value.getString());
            assertEquals("wrap", value.getDefault());
        }
    }
}
