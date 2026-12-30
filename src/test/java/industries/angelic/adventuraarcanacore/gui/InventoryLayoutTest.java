package industries.angelic.adventuraarcanacore.gui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class InventoryLayoutTest {

    private final InventoryLayout layout = new InventoryLayout();

    @Test
    public void keepsHotbarBelowStandardInventoryWithoutSearch() {
        layout.fit(240, 203, -1);
        assertFalse(layout.hideHotbar);
        assertEquals(2, layout.bars);
        assertEquals(1, layout.xp);
    }

    @Test
    public void dropsDuplicateHotbarAndFitsXpUnderBackpack() {
        layout.fit(240, 223, -1);
        assertTrue(layout.hideHotbar);
        assertFalse(layout.hideBars);
        assertFalse(layout.hideXp);
        assertEquals(22, layout.bars);
        assertEquals(layout.bars, layout.xp);
    }

    @Test
    public void prioritizesHealthOverXpAboveSearchOrScreenEdge() {
        for (int end : new int[] { 218, 240 }) {
            for (int room = 0; room <= 60; room++) {
                int bottom = end - room;
                layout.fit(240, bottom, end == 240 ? -1 : end);
                assertEquals(room < 10, layout.hideBars);
                assertEquals(room < 15, layout.hideXp);
                assertEquals(end == 218 || room < 37, layout.hideHotbar);
                if (!layout.hideBars) {
                    assertTrue(201 + layout.bars >= bottom);
                    assertTrue(211 + layout.bars <= end);
                }
                if (!layout.hideXp) assertTrue(216 + layout.xp <= end);
            }
        }
    }

    @Test
    public void closingCompartmentRestoresWorldHud() {
        layout.fit(240, 236, -1);
        assertTrue(layout.hideBars);
        layout.reset();
        assertFalse(layout.hideBars);
        assertFalse(layout.hideXp);
        assertFalse(layout.hideHotbar);
        assertEquals(0, layout.bars);
        assertEquals(0, layout.xp);
    }
}
