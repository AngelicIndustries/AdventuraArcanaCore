package industries.angelic.adventuraarcanacore.compat.config;

import java.lang.reflect.Constructor;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraftforge.common.config.Configuration;

import carbonconfiglib.gui.api.background.BackgroundTexture.BackgroundHolder;
import carbonconfiglib.gui.base.helpers.Align;
import carbonconfiglib.gui.base.helpers.Icon;
import carbonconfiglib.gui.screens.ConfigListScreen;
import carbonconfiglib.gui.screens.ConfigScreen;
import cpw.mods.fml.common.event.FMLInterModComms;
import industries.angelic.adventuraarcanacore.AdventuraArcanaCore;
import industries.angelic.adventuraarcanacore.core.PatchSwitches;

/** Client mods register screens or editable settings without a dependency on Carbon or AAC. */
public final class CarbonTools {

    private static final String PAGE_PREFIX = "carbonPage.";
    private static final String PREFIX = "carbonScreen.";
    private static final String IN_GAME_PREFIX = "carbonScreenInGame.";
    private static final Map<String, Map<String, Registration>> screens = new HashMap<>();

    private static final class Registration {

        final String className;
        final boolean inGameOnly;
        final boolean page;

        Registration(String className, boolean inGameOnly, boolean page) {
            this.className = className;
            this.inGameOnly = inGameOnly;
            this.page = page;
        }
    }

    static {
        if (PatchSwitches.enabled("carbonPlantMegaPack")) {
            addScreen("plantmegapack", "gui.screen.configPlants", "plantmegapack.gui.PMPGuiConfigPlants", false);
            addScreen(
                "plantmegapack",
                "gui.screen.configDecorators",
                "plantmegapack.gui.PMPGuiConfigDecoratorSelect",
                false);
        }
        addScreen("dashboard", "dashboard.config.open_editor", "com.gtnewhorizons.dashboard.client.GuiHudEditor", true);
        addScreen(
            "Waila",
            "screen.button.configureaspect",
            "mcp.mobius.waila.gui.screens.config.ScreenHUDConfig",
            false);
        addScreen("Waila", "screen.button.modules", "mcp.mobius.waila.gui.screens.config.ScreenModuleChoice", false);
        addScreen("battlegear2", "gui.open.fake", "mods.battlegear2.client.gui.BattlegearFakeGUI", false);
    }

    private static void addScreen(String mod, String key, String type, boolean inGame) {
        screens.computeIfAbsent(mod, ignored -> new LinkedHashMap<>())
            .put(key, new Registration(type, inGame, false));
    }

    private CarbonTools() {}

    public static void register(FMLInterModComms.IMCEvent event) {
        for (FMLInterModComms.IMCMessage message : event.getMessages()) {
            if (!message.isStringMessage()) continue;
            boolean inGameOnly = message.key.startsWith(IN_GAME_PREFIX);
            boolean page = message.key.startsWith(PAGE_PREFIX);
            String prefix = page ? PAGE_PREFIX : inGameOnly ? IN_GAME_PREFIX : PREFIX;
            if (!message.key.startsWith(prefix)) continue;
            String label = message.key.substring(prefix.length());
            if (label.isEmpty()) continue;
            screens.computeIfAbsent(message.getSender(), ignored -> new LinkedHashMap<>())
                .put(label, new Registration(message.getStringValue(), inGameOnly, page));
        }
    }

    public static boolean isEnabled(String mod, String label) {
        if ("NotEnoughItems".equals(mod)) return inWorld();
        Registration tool = screens.getOrDefault(mod, Collections.emptyMap())
            .get(label);
        return tool == null || !tool.inGameOnly || inWorld();
    }

    private static boolean inWorld() {
        Minecraft mc = Minecraft.getMinecraft();
        return mc.theWorld != null && mc.thePlayer != null;
    }

    public static void forgeButton(ConfigListScreen screen, Constructor<? extends GuiScreen> original) {
        forgeButton(screen, () -> OriginalSettings.open(original, screen));
    }

    public static void forgeButton(ConfigListScreen screen, Runnable open) {
        Icon icon = ForgeIcon.get();
        int x = ((int) (screen.width * 0.3F) >> 1) + 42;
        int y = (int) (screen.height * 0.15F) - 21;
        screen.iconButton(x, y, 18, 18, Align.CENTER, Align.START, icon, button -> open.run())
            .setPadding(1)
            .withTooltip(new ChatComponentTranslation("adventuraarcanacore.gui.originalSettings"));
    }

    public static Map<String, Runnable> actions(String mod, ConfigListScreen parent,
        Constructor<? extends GuiScreen> original, BackgroundHolder holder) {
        if (!PatchSwitches.enabled("carbonTools")) return Collections.emptyMap();
        Map<String, Runnable> actions = new LinkedHashMap<>();
        screens.getOrDefault(mod, Collections.emptyMap())
            .forEach((key, tool) -> {
                try {
                    Class<?> type = Class.forName(tool.className, false, CarbonTools.class.getClassLoader());
                    if (tool.page) {
                        Constructor<? extends Configuration> factory = type.asSubclass(Configuration.class)
                            .getConstructor();
                        actions.put(key, () -> openPage(mod, key, factory, parent, holder));
                        return;
                    }
                    Class<? extends GuiScreen> gui = type.asSubclass(GuiScreen.class);
                    Constructor<? extends GuiScreen> constructor = "dashboard".equals(mod) ? gui.getConstructor()
                        : gui.getConstructor(GuiScreen.class);
                    actions.put(key, () -> OriginalSettings.open(constructor, parent));
                } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
                    AdventuraArcanaCore.LOG.warn("Cannot open Carbon tool " + tool.className, failure);
                }
            });
        if ("NotEnoughItems".equals(mod) && PatchSwitches.enabled("carbonNEI")) NeiSettings.addTools(actions, parent);
        if ("dsurround".equals(mod) && original != null) {
            actions.put("adventuraarcanacore.gui.blockedSounds", () -> soundSettings(original, parent, holder, false));
            actions.put("adventuraarcanacore.gui.soundVolumes", () -> soundSettings(original, parent, holder, true));
        }
        return actions;
    }

    private static void openPage(String mod, String key, Constructor<? extends Configuration> factory, GuiScreen parent,
        BackgroundHolder holder) {
        try {
            Minecraft.getMinecraft()
                .displayGuiScreen(new ConfigScreen(new SettingsPage(mod, key, factory.newInstance()), holder, parent));
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            AdventuraArcanaCore.LOG.warn("Could not open Carbon settings for " + mod, failure);
            Minecraft.getMinecraft()
                .displayGuiScreen(parent);
        }
    }

    private static void soundSettings(Constructor<? extends GuiScreen> original, GuiScreen parent,
        BackgroundHolder holder, boolean volumes) {
        try {
            GuiScreen gui = original.newInstance(parent);
            if (gui instanceof SoundPage.Editor editor)
                gui = new SoundPage.Screen(editor.aac$soundPage(volumes), holder, parent);
            Minecraft.getMinecraft()
                .displayGuiScreen(gui);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            AdventuraArcanaCore.LOG.warn("Could not open Dynamic Surroundings sounds", failure);
            Minecraft.getMinecraft()
                .displayGuiScreen(parent);
        }
    }
}
