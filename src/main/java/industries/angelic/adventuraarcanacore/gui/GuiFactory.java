package industries.angelic.adventuraarcanacore.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.minecraftforge.common.config.ConfigCategory;
import net.minecraftforge.common.config.ConfigElement;

import cpw.mods.fml.client.IModGuiFactory;
import cpw.mods.fml.client.config.DummyConfigElement.DummyCategoryElement;
import cpw.mods.fml.client.config.GuiConfig;
import cpw.mods.fml.client.config.IConfigElement;
import industries.angelic.adventuraarcanacore.AdventuraArcanaCore;
import industries.angelic.adventuraarcanacore.Config;

public class GuiFactory implements IModGuiFactory {

    @Override
    public void initialize(Minecraft minecraftInstance) {}

    @Override
    public Class<? extends GuiScreen> mainConfigGuiClass() {
        return ConfigGui.class;
    }

    @Override
    public Set<RuntimeOptionCategoryElement> runtimeGuiCategories() {
        return null;
    }

    @Override
    public RuntimeOptionGuiHandler getHandlerFor(RuntimeOptionCategoryElement element) {
        return null;
    }

    public static class ConfigGui extends GuiConfig {

        private static List<IConfigElement> elements() {
            List<IConfigElement> elements = new ArrayList<>(
                new ConfigElement<Object>(
                    Config.getRawConfig()
                        .getCategory(Config.Categories.GENERAL)).getChildElements());
            ConfigCategory patches = Config.getRawConfig()
                .getCategory(Config.Categories.PATCHES);
            List<IConfigElement> groups = new ArrayList<>();
            for (Map.Entry<PatchGroup, List<String>> group : PatchGroup.group(patches.keySet())
                .entrySet()) {
                List<IConfigElement> entries = new ArrayList<>();
                for (String key : group.getValue()) entries.add(new ConfigElement<Object>(patches.get(key)));
                PatchGroup page = group.getKey();
                groups.add(
                    new DummyCategoryElement<Object>(page.id(), page.languageKey(), entries)
                        .setRequiresMcRestart(true));
            }
            elements.add(
                new DummyCategoryElement<Object>(patches.getName(), patches.getLanguagekey(), groups)
                    .setRequiresMcRestart(true));
            for (String name : new String[] { Config.Categories.LOADING_WIDGET, Config.Categories.BUTTONS,
                Config.Categories.BIOMIC, Config.Categories.SOUNDS, Config.Categories.MOBS,
                Config.Categories.TORCHES }) {
                elements.add(
                    new ConfigElement<Object>(
                        Config.getRawConfig()
                            .getCategory(name)));
            }
            return elements;
        }

        public ConfigGui(GuiScreen parentScreen) {
            super(
                parentScreen,
                elements(),
                AdventuraArcanaCore.MODID,
                false,
                false,
                I18n.format("adventuraarcanacore.configgui.title"));
        }
    }
}
