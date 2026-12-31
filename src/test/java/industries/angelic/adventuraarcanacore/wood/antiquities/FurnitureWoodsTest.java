package industries.angelic.adventuraarcanacore.wood.antiquities;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import java.util.List;

import org.junit.Test;

import industries.angelic.adventuraarcanacore.wood.WoodCatalog;

public class FurnitureWoodsTest {

    @Test
    public void stablePagesDoNotDuplicateNativeWoods() {
        List<WoodCatalog.Entry> woods = FurnitureWoods.WOODS;
        assertEquals(51, woods.size());
        assertEquals(
            "bamboo",
            woods.get(0)
                .key());
        assertEquals(
            "baobab",
            woods.get(28)
                .key());
        assertEquals(
            "foxfire",
            woods.get(50)
                .key());
        for (WoodCatalog.Entry wood : woods) {
            assertFalse(
                wood.plankId()
                    .startsWith("BiomesOPlenty:"));
            assertFalse(
                wood.plankId()
                    .startsWith("minecraft:planks@"));
            assertFalse("cherry".equals(wood.key()) || "mangrove".equals(wood.key()));
        }
    }
}
