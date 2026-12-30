package industries.angelic.adventuraarcanacore.compat.config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class SlotGridTest {

    @Test
    public void respectBothOrigins() {
        check(SlotGrid.DASHBOARD, "012345678");
        check(SlotGrid.DURADISPLAY, "789456123");
    }

    private static void check(SlotGrid grid, String layout) {
        assertEquals(layout.length(), grid.side * grid.side);
        for (int i = 0; i < layout.length(); i++) {
            int value = Character.digit(layout.charAt(i), 16);
            assertEquals(value, grid.value(i));
            assertEquals(i, grid.cell(Integer.toString(value)));
        }
        assertEquals(-1, grid.cell("16"));
        assertEquals(-1, grid.cell("invalid"));
    }

    @Test
    public void onlyTargetSlotTextSettings() {
        String editor = "dashboard.editor.cfg.editor.hotbarNumber";
        String charge = "duradisplay.duradisplay.cfg.charge.styleconfig.";
        assertEquals(SlotGrid.DASHBOARD, SlotGrid.forPath(editor + "Position"));
        assertNull(SlotGrid.forPath(editor + "Color"));
        assertEquals(SlotGrid.DURADISPLAY, SlotGrid.forPath(charge + "text.Position"));
        assertNull(SlotGrid.forPath(editor + "Size"));
        assertNull(SlotGrid.forPath(charge + "bar.Position"));
        assertNull(SlotGrid.forPath("other.cfg.charge.styleconfig.text.Position"));
    }
}
