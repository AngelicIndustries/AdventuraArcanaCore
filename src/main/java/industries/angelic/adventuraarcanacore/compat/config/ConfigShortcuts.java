package industries.angelic.adventuraarcanacore.compat.config;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;

import carbonconfiglib.gui.screens.ConfigScreenFactory;
import cpw.mods.fml.client.FMLClientHandler;
import cpw.mods.fml.client.IModGuiFactory;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.ModContainer;
import industries.angelic.adventuraarcanacore.AdventuraArcanaCore;

public final class ConfigShortcuts {

    private ConfigShortcuts() {}

    /** Leave the original key handler in charge unless Carbon owns this mod's factory. */
    public static boolean open(String id) {
        ModContainer mod = Loader.instance()
            .getIndexedModList()
            .get(id);
        if (mod == null) return false;
        IModGuiFactory factory = FMLClientHandler.instance()
            .getGuiFactoryFor(mod);
        if (!(factory instanceof ConfigScreenFactory)) return false;

        Minecraft mc = Minecraft.getMinecraft();
        GuiScreen screen;
        try {
            screen = factory.mainConfigGuiClass()
                .getConstructor(GuiScreen.class)
                .newInstance(mc.currentScreen);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
            AdventuraArcanaCore.LOG.warn("Could not open Carbon settings for " + id, error);
            return false;
        }
        mc.displayGuiScreen(screen);
        return true;
    }
}
