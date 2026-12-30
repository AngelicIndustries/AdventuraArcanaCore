package industries.angelic.adventuraarcanacore.compat.config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class CarbonColumnsTest {

    @Test
    public void narrowScreensKeepTheParentAndEnoughRoomForEditors() {
        assertTrue(CarbonColumns.compact(427));
        for (int width = 320; width < 660; width++) {
            float labels = CarbonColumns.labelFraction(width, 2, 0.42F);
            assertTrue(width - Math.round(width * labels) >= 166);
            assertTrue(labels >= 0.42F);
        }
    }

    @Test
    public void threeColumnsShareTheAvailableLabelArea() {
        assertFalse(CarbonColumns.compact(660));
        assertEquals(150, Math.round(854 * CarbonColumns.labelFraction(854, 3, 0.42F) / 3));
        assertEquals(0.42F, CarbonColumns.labelFraction(1200, 3, 0.42F), 0.001F);
        assertEquals(0.42F, CarbonColumns.labelFraction(427, 1, 0.42F), 0.001F);
    }
}
