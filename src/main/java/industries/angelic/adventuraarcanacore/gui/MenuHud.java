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
    private static int barOffset;
    private static int xpOffset;
    private boolean searchOverHotbar;

    public static int inventoryBarOffset() {
        return barOffset;
    }

    public static int inventoryXpOffset() {
        return xpOffset;
    }

    // At 240 GUI pixels high the inventory ends at 203. Forge starts hearts at 201 and ends XP at 216.
    // NEI starts at 218, leaving room to move the whole stack down two pixels.
    static int offset(int height, int searchTop) {
        return Math.max(0, Math.min(2, searchTop - (height - 24)));
    }

    public static void register() {
        MenuHud hud = new MenuHud();
        if (hud.vitals) MinecraftForge.EVENT_BUS.register(new InventoryVitals());
        if (hud.settings || hud.creative || hud.inventory || hud.vitals) MinecraftForge.EVENT_BUS.register(hud);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void beforeOverlay(RenderGameOverlayEvent.Pre event) {
        if (event.type != ElementType.ALL && event.type != ElementType.HOTBAR) return;
        Minecraft mc = Minecraft.getMinecraft();
        GuiScreen screen = mc.currentScreen;
        if (event.type == ElementType.HOTBAR) {
            if (searchOverHotbar || creative && screen instanceof GuiContainerCreative) event.setCanceled(true);
            return;
        }

        int searchTop = inventory && screen != null ? InventoryHud.searchTop() : -1;
        searchOverHotbar = searchTop >= 0;
        int height = event.resolution.getScaledHeight();
        barOffset = xpOffset = searchOverHotbar ? offset(height, searchTop) : 0;
        if (!searchOverHotbar && vitals
            && screen instanceof GuiContainer
            && !(screen instanceof GuiContainerCreative)) {
            AccessorInventoryBounds gui = (AccessorInventoryBounds) screen;
            // A visible hotbar selection starts one pixel above the usual NEI search field.
            barOffset = Math.max(0, Math.min(2, gui.aac$top() + gui.aac$height() - (height - 39)));
            xpOffset = Math.min(1, barOffset);
        }
        if (screen == null) return;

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
                case "com.cleanroommc.catalogue.client.screen.CatalogueModListScreen":
                case "carbonconfiglib.gui.base.screen.BaseCarbonScreen":
                case "carbonconfiglib.gui.base.screen.LayeredScreen":
                case "industries.angelic.wawelauth.client.gui.GuiSkinCustomization":
                case "me.flashyreese.mods.reeses_sodium_options.client.gui.ReeseSodiumVideoOptionsScreen":
                case "net.coderbot.iris.gui.screen.ShaderPackScreen":
                    return true;
            }
        }
        return false;
    }
}
