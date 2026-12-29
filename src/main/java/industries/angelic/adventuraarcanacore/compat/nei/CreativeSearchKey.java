package industries.angelic.adventuraarcanacore.compat.nei;

import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.item.ItemStack;

import codechicken.nei.BookmarkPanel;
import codechicken.nei.ItemPanels;
import codechicken.nei.KeyManager;
import codechicken.nei.NEIClientConfig;
import codechicken.nei.guihook.GuiContainerManager;

public final class CreativeSearchKey {

    private CreativeSearchKey() {}

    public static boolean hasTarget(GuiContainerCreative screen, int keyCode) {
        if (keyCode == 0 || keyCode != screen.mc.gameSettings.keyBindChat.getKeyCode() || !NEIClientConfig.isLoaded())
            return false;

        ItemStack stack = GuiContainerManager.getStackMouseOver(screen);
        if (stack != null) return stack.getItem() != null && KeyManager.isHashDown("gui.findit.find_item");

        BookmarkPanel bookmarks = ItemPanels.bookmarkPanel;
        if (!KeyManager.isKeyDown("bookmark.open_crafting_tree") || !bookmarks.isVisible()) return false;
        int group = bookmarks.getHoveredGroupId(true);
        return group != -1 && bookmarks.getGrid()
            .isCraftingMode(group);
    }
}
