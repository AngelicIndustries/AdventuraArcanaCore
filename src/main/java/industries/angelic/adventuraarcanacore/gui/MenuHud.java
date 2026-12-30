package industries.angelic.adventuraarcanacore.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiControls;
import net.minecraft.client.gui.GuiLanguage;
import net.minecraft.client.gui.GuiOptions;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiScreenOptionsSounds;
import net.minecraft.client.gui.GuiScreenResourcePacks;
import net.minecraft.client.gui.GuiSnooper;
import net.minecraft.client.gui.GuiVideoSettings;
import net.minecraft.client.gui.ScreenChatOptions;
import net.minecraft.client.gui.inventory.GuiChest;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.client.gui.stream.GuiStreamOptions;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import net.minecraftforge.common.MinecraftForge;

import cpw.mods.fml.client.GuiIngameModOptions;
import cpw.mods.fml.client.GuiModList;
import cpw.mods.fml.client.config.GuiConfig;
import cpw.mods.fml.client.config.GuiEditArray;
import cpw.mods.fml.client.config.GuiSelectString;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import industries.angelic.adventuraarcanacore.compat.loading.WorldProgress;
import industries.angelic.adventuraarcanacore.compat.nei.InventoryHud;
import industries.angelic.adventuraarcanacore.core.PatchSwitches;
import industries.angelic.adventuraarcanacore.mixins.early.minecraft.AccessorInventoryBounds;

public final class MenuHud {

    private final boolean settings = PatchSwitches.enabled("menuHud");
    private final boolean creative = PatchSwitches.enabled("creativeHotbar");

    private final boolean inventory = PatchSwitches.enabled("neiInventoryHud") && Loader.isModLoaded("NotEnoughItems");
    private final boolean vitals = PatchSwitches.enabled("inventoryVitals");
    private static final InventoryLayout layout = new InventoryLayout();

    public static int inventoryBarOffset() {
        return layout.bars;
    }

    public static int inventoryXpOffset() {
        return layout.xp;
    }

    // At 240 GUI pixels high the inventory ends at 203. Forge starts hearts at 201 and ends XP at 216.
    // NEI starts at 218, leaving room to move the whole stack down two pixels.
    static int offset(int height, int searchTop) {
        return Math.max(0, Math.min(2, searchTop - (height - 24)));
    }

    public static void register() {
        MenuHud hud = new MenuHud();
        if (hud.settings || hud.creative || hud.inventory || hud.vitals) MinecraftForge.EVENT_BUS.register(hud);
        if (hud.vitals) MinecraftForge.EVENT_BUS.register(new InventoryVitals());
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void beforeOverlay(RenderGameOverlayEvent.Pre event) {
        if (event.type != ElementType.ALL) {
            boolean hidden = switch (event.type) {
                case HOTBAR -> layout.hideHotbar;
                case EXPERIENCE, JUMPBAR -> layout.hideXp;
                case HEALTH, ARMOR, FOOD, HEALTHMOUNT, AIR -> layout.hideBars;
                default -> false;
            };
            if (hidden) event.setCanceled(true);
            return;
        }

        layout.reset();
        Minecraft mc = Minecraft.getMinecraft();
        GuiScreen screen = mc.currentScreen;
        if (screen == null) return;
        if (screen instanceof GuiContainerCreative) {
            layout.hideHotbar = creative;
        } else if (screen instanceof GuiContainer) {
            int searchTop = inventory ? InventoryHud.searchTop() : -1;
            int height = event.resolution.getScaledHeight();
            if (vitals) {
                AccessorInventoryBounds gui = (AccessorInventoryBounds) screen;
                int bottom = gui.aac$top() + gui.aac$height();
                // Vanilla draws the chest one pixel shorter than ySize. The market draws 21 extra
                // pixels starting ten higher, without changing ySize. Keep NEI's bounds untouched.
                if (screen.getClass() == GuiChest.class) bottom--;
                if ("com.pam.harvestcraft.GuiMarket".equals(
                    screen.getClass()
                        .getName()))
                    bottom += 11;
                layout.fit(height, bottom, searchTop);
            } else if (searchTop >= 0) {
                layout.hideHotbar = true;
                layout.bars = layout.xp = offset(height, searchTop);
            }
        }

        // FluxLoading needs Post(ALL) until the fade ends. Forge normally sets up the menu projection after Pre(ALL).
        if (settings && !WorldProgress.active() && isSettings(screen.getClass())) {
            mc.entityRenderer.setupOverlayRendering();
            event.setCanceled(true);
        }
    }

    // A pause check would miss multiplayer and would also hide the previews in HUD editors.
    static boolean isSettings(Class<? extends GuiScreen> screen) {
        for (Class<?> type = screen; type != GuiScreen.class; type = type.getSuperclass()) {
            if (type == GuiOptions.class || type == GuiControls.class
                || type == GuiVideoSettings.class
                || type == GuiScreenOptionsSounds.class
                || type == ScreenChatOptions.class
                || type == GuiLanguage.class
                || type == GuiSnooper.class
                || type == GuiScreenResourcePacks.class
                || type == GuiStreamOptions.class
                || type == GuiIngameModOptions.class
                || type == GuiModList.class
                || type == GuiConfig.class
                || type == GuiEditArray.class
                || type == GuiSelectString.class) return true;

            // Match optional screens without loading their mods.
            switch (type.getName()) {
                case "codechicken.nei.config.GuiOptionList":
                case "codechicken.nei.config.GuiOptionPane":
                case "codechicken.nei.config.GuiPanelSettings":
                case "codechicken.nei.config.preset.GuiPresetSettings":
                case "com.cleanroommc.catalogue.client.screen.CatalogueModListScreen":
                case "carbonconfiglib.gui.base.screen.BaseCarbonScreen":
                case "carbonconfiglib.gui.base.screen.LayeredScreen":
                case "industries.angelic.angellib.gui.ColorPicker":
                case "industries.angelic.salamander.skin.expression.ExpressionEditorScreen":
                case "industries.angelic.wawelauth.client.gui.GuiSkinCustomization":
                case "me.flashyreese.mods.reeses_sodium_options.client.gui.ReeseSodiumVideoOptionsScreen":
                case "net.coderbot.iris.gui.screen.ShaderPackScreen":
                    return true;
            }
        }
        return false;
    }
}
