package industries.angelic.adventuraarcanacore.compat.nei;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;

import codechicken.nei.KeyManager;
import codechicken.nei.util.NEIKeyboardUtils;

public final class ItemZoomKey {

    private ItemZoomKey() {}

    public static boolean matches(int pageKey) {
        return pageKey != 0 && pageKey == KeyManager.getKeyCode("itemzoom.toggle")
            && Minecraft.getMinecraft().currentScreen instanceof GuiContainer
            && KeyManager.isHashDown("itemzoom.toggle", NEIKeyboardUtils.SHIFT_HASH);
    }
}
