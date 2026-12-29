package industries.angelic.adventuraarcanacore.compat.config;

import java.lang.reflect.Constructor;
import java.util.HashMap;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;

import carbonconfiglib.api.ConfigType;
import carbonconfiglib.gui.api.IModConfig;
import carbonconfiglib.gui.api.IModConfigs;
import carbonconfiglib.gui.impl.forge.ForgeConfig;
import carbonconfiglib.gui.screens.ConfigListScreen;
import cpw.mods.fml.client.IModGuiFactory;
import cpw.mods.fml.common.ModContainer;
import industries.angelic.adventuraarcanacore.AdventuraArcanaCore;

public final class OriginalSettings {

    private static final Map<String, IModGuiFactory> factories = new HashMap<>();

    private OriginalSettings() {}

    public static void remember(Map<ModContainer, IModGuiFactory> registered) {
        factories.clear();
        registered.forEach((mod, factory) -> factories.put(mod.getModId(), factory));
    }

    // Resolve only the selected mod. Some factories have no screen or depend on optional client classes.
    public static Constructor<? extends GuiScreen> find(IModConfigs configs) {
        for (IModConfig file : configs.getConfigInstances(ConfigType.SHARED)) {
            if (!(file instanceof ForgeConfig)) continue;
            IModGuiFactory factory = factories.get(file.getModId());
            if (factory == null) return null;
            try {
                Class<? extends GuiScreen> screen = factory.mainConfigGuiClass();
                if (screen == null || ConfigListScreen.class.isAssignableFrom(screen)) return null;
                return screen.getConstructor(GuiScreen.class);
            } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
                AdventuraArcanaCore.LOG.warn("Could not find the original settings for " + file.getModId(), failure);
                return null;
            }
        }
        return null;
    }

    public static void open(Constructor<? extends GuiScreen> constructor, GuiScreen parent) {
        try {
            Minecraft.getMinecraft()
                .displayGuiScreen(constructor.newInstance(parent));
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            AdventuraArcanaCore.LOG.warn(
                "Could not open " + constructor.getDeclaringClass()
                    .getName(),
                failure);
            Minecraft.getMinecraft()
                .displayGuiScreen(parent);
        }
    }
}
