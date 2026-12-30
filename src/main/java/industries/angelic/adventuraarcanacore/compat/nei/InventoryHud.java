package industries.angelic.adventuraarcanacore.compat.nei;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiContainerCreative;

import codechicken.nei.LayoutManager;
import codechicken.nei.NEIClientConfig;
import codechicken.nei.SearchField;

public final class InventoryHud {

    private InventoryHud() {}

    private static boolean visible() {
        return Minecraft.getMinecraft().currentScreen instanceof GuiContainer && NEIClientConfig.isEnabled()
            && !NEIClientConfig.isHidden();
    }

    public static boolean itemPanelVisible() {
        return visible() && LayoutManager.itemPanel != null && LayoutManager.itemPanel.isVisible();
    }

    public static int searchTop() {
        if (!visible() || Minecraft.getMinecraft().currentScreen instanceof GuiContainerCreative) return -1;
        SearchField search = LayoutManager.searchField;
        if (search == null || !search.isVisible() || !NEIClientConfig.isSearchWidgetCentered()) return -1;
        return search.y;
    }
}
