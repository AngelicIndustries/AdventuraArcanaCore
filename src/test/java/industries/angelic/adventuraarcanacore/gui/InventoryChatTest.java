package industries.angelic.adventuraarcanacore.gui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class InventoryChatTest {

    @Test
    public void stopsBeforeHeartsOrAWiderContainer() {
        assertEquals(118, InventoryChat.rightEdge(427, 125));
        assertEquals(96, InventoryChat.rightEdge(427, 100));
    }

    @Test
    public void wideScreenFitsFullChat() {
        assertTrue(InventoryChat.rightEdge(854, 339) >= 320 + 6);
    }

    @Test
    public void onlyCompleteLinesShowBelowPotionCards() {
        assertEquals(10, InventoryChat.availableRows(240, 37, 0, 1, 10));
        assertEquals(4, InventoryChat.availableRows(240, 37, 4, 1, 10));
        assertEquals(1, InventoryChat.availableRows(240, 37, 5, 1, 10));
        assertEquals(2, InventoryChat.availableRows(240, 37, 8, 0.5F, 10));
    }

    @Test
    public void budgetsForFacesAtChatScale() {
        assertEquals(112, InventoryChat.textWidth(118, 1, false));
        assertEquals(101, InventoryChat.textWidth(118, 1, true));
        assertEquals(106, InventoryChat.textWidth(118, 0.5F, true));
        assertEquals(0, InventoryChat.rightEdge(320, -8));
    }
}
