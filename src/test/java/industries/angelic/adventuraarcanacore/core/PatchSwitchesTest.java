package industries.angelic.adventuraarcanacore.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Map;

import org.junit.Test;

public class PatchSwitchesTest {

    @Test
    public void readsOnlyThePatchesCategory() {
        Map<String, Boolean> values = PatchSwitches.parse(
            Arrays.asList(
                "# Configuration file",
                "general {",
                "    B:noNaturaClouds=false",
                "}",
                "patches {",
                "    # Natura generates no clouds in any dimension.",
                "    B:noNaturaClouds=false",
                "    B:\"saltyModDedicatedServer\"=true",
                "    nested {",
                "        B:growthcraftWithoutForestry=false",
                "    }",
                "}"));
        assertEquals(2, values.size());
        assertFalse(values.get("noNaturaClouds"));
        assertTrue(values.get("saltyModDedicatedServer"));
    }

    @Test
    public void chatModeControlsEarlyMixinSelection() {
        for (String entry : Arrays.asList("B:inventoryChat=false", "S:inventoryChat=off")) {
            assertFalse(
                PatchSwitches.parse(Arrays.asList("patches {", entry, "}"))
                    .get("inventoryChat"));
        }
        for (String entry : Arrays.asList(
            "B:inventoryChat=true",
            "S:inventoryChat=wrap",
            "S:inventoryChat=fade",
            "S:inventoryChat=unknown")) {
            assertTrue(
                PatchSwitches.parse(Arrays.asList("patches {", entry, "}"))
                    .get("inventoryChat"));
        }
        assertTrue(
            PatchSwitches.parse(Arrays.asList("patches {", "S:unrelated=off", "}"))
                .isEmpty());
    }
}
