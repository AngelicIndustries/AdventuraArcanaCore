package industries.angelic.adventuraarcanacore.gui;

import static org.junit.Assert.assertEquals;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.junit.Test;

public class PatchGroupTest {

    @Test
    public void bothScreensKeepUnassignedKeysAndSkipEmptyGroups() {
        Map<PatchGroup, List<String>> pages = PatchGroup
            .group(Arrays.asList("inventoryVitals", "inventoryChat", "controlHints", "futurePatch"));
        assertEquals(3, pages.size());
        assertEquals(Arrays.asList("inventoryChat", "inventoryVitals"), pages.get(PatchGroup.HUD));
        assertEquals(Arrays.asList("controlHints"), pages.get(PatchGroup.CONTROLS));
        assertEquals(Arrays.asList("futurePatch"), pages.get(PatchGroup.OTHER));
    }
}
