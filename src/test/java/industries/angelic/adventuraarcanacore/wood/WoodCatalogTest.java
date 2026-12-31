package industries.angelic.adventuraarcanacore.wood;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Properties;
import java.util.Set;

import org.junit.Test;

public class WoodCatalogTest {

    @Test
    public void existingBenchSlotsNeverMove() {
        StringBuilder keys = new StringBuilder();
        for (int i = 0; i < 71; i++) {
            WoodCatalog.Entry wood = WoodCatalog.entries()
                .get(i);
            assertEquals(i, wood.index());
            if (i != 0) keys.append(" ");
            keys.append(wood.key());
        }
        assertEquals(
            "sacred_oak dark_wood fir ethereal magic palm redwood willow pine hellbark jacaranda mahogany "
                + "bamboo wyvern_lair eucalyptus sakura ghostwood bloodwood hopseed silverbell amaranth tigerwood "
                + "shadowwood fusewood twilight_oak canopy_tree darkwood timewood transwood minewood sortingwood "
                + "towerwood encased_towerwood divine_oak golden_oak greatroot skyroot void wisproot alpha baobab "
                + "blackwood blue_bioshroom brimwood cobalt cypress dead green_bioshroom joshua kapok larch magnolia "
                + "maple pink_bioshroom socotra wisteria yellow_bioshroom crimson warped mangrove cherry nether "
                + "legacy_nether witchfire_cypress oak spruce birch jungle acacia dark_oak foxfire",
            keys.toString());
    }

    @Test
    public void distinctLocalizedFinishes() throws Exception {
        Properties names = new Properties();
        try (InputStreamReader reader = new InputStreamReader(
            getClass().getResourceAsStream("/assets/adventuraarcanacore/lang/en_US.lang"),
            StandardCharsets.UTF_8)) {
            names.load(reader);
        }
        Set<String> keys = new HashSet<>(), planks = new HashSet<>(), textures = new HashSet<>();
        for (WoodCatalog.Entry entry : WoodCatalog.entries()) {
            assertTrue(entry.key(), keys.add(entry.key()));
            assertTrue(entry.plankId(), planks.add(entry.plankId()));
            assertTrue(entry.texture(), textures.add(entry.texture()));
            assertTrue(entry.key(), names.containsKey("adventuraarcanacore.wood." + entry.key()));
        }
    }
}
