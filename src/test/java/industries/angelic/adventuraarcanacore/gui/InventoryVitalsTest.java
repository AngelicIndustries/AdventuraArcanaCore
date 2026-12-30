package industries.angelic.adventuraarcanacore.gui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class InventoryVitalsTest {

    @Test
    public void singleRowKeepsVanillaHearts() {
        assertEquals(1, InventoryVitals.healthRows(20));
        assertFalse(InventoryVitals.crowded(0, 1, false));
        assertTrue(InventoryVitals.crowded(0, 1, true));
    }

    @Test
    public void absorptionAndArmorTakeSeparateRows() {
        int rows = InventoryVitals.healthRows(20 + 0.5F);
        assertEquals(2, rows);
        assertTrue(InventoryVitals.crowded(9, rows, false));
        assertFalse(InventoryVitals.crowded(10, rows, false));
        assertTrue(InventoryVitals.crowded(19, rows, true));
        assertFalse(InventoryVitals.crowded(20, rows, true));
    }

    @Test
    public void fullHorseHealthUsesThreeRows() {
        int rows = InventoryVitals.healthRows(52);
        assertEquals(3, rows);
        assertTrue(InventoryVitals.crowded(0, rows, false));
        assertFalse(InventoryVitals.crowded(20, rows, false));
    }
}
