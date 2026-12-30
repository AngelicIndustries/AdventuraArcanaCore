package industries.angelic.adventuraarcanacore.gui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiControls;
import net.minecraft.client.gui.GuiIngameMenu;
import net.minecraft.client.gui.GuiOptions;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.client.gui.inventory.GuiInventory;

import org.junit.Test;

public class MenuHudTest {

    private static class CustomControls extends GuiControls {

        CustomControls() {
            super(null, null);
        }
    }

    @Test
    public void statusRowsFitBetweenInventoryAndSearch() {
        for (int height = 240; height <= 540; height++) {
            int searchTop = height - 22;
            int offset = MenuHud.offset(height, searchTop);
            int inventoryBottom = (height - 166) / 2 + 166;
            assertTrue(height - 39 + offset >= inventoryBottom);
            assertTrue(height - 24 + offset <= searchTop);
        }
        assertEquals(1, MenuHud.offset(240, 217));
        assertEquals(0, MenuHud.offset(240, 216));
    }

    @Test
    public void settingsIncludeControlsReplacements() {
        assertTrue(MenuHud.isSettings(GuiOptions.class));
        assertTrue(MenuHud.isSettings(CustomControls.class));
    }

    @Test
    public void unrelatedScreensKeepTheirOverlay() {
        assertFalse(MenuHud.isSettings(GuiChat.class));
        assertFalse(MenuHud.isSettings(GuiIngameMenu.class));
        assertFalse(MenuHud.isSettings(GuiScreen.class));
        assertFalse(MenuHud.isSettings(GuiInventory.class));
        assertFalse(MenuHud.isSettings(GuiContainerCreative.class));
    }
}
