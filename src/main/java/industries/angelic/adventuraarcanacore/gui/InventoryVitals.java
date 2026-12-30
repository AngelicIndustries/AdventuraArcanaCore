package industries.angelic.adventuraarcanacore.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraftforge.client.GuiIngameForge;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import net.minecraftforge.common.ForgeHooks;

import org.lwjgl.opengl.GL11;

import com.gtnewhorizons.dashboard.api.HudElement;
import com.gtnewhorizons.dashboard.api.HudRegistry;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import industries.angelic.adventuraarcanacore.mixins.early.minecraft.AccessorInventoryBounds;

/** Use points beside the vanilla icons only where the next row would sit behind the inventory. */
public final class InventoryVitals extends Gui {

    private final boolean dashboard = Loader.isModLoaded("dashboard");
    private boolean compactLeft;

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void beforeBar(RenderGameOverlayEvent.Pre event) {
        if (event.type == ElementType.ALL) compactLeft = false;
        if (event.type == ElementType.ARMOR && compactLeft) event.setCanceled(true);
        if (event.type != ElementType.HEALTH && event.type != ElementType.HEALTHMOUNT) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (!(mc.currentScreen instanceof GuiContainer) || mc.currentScreen instanceof GuiContainerCreative) return;
        AccessorInventoryBounds gui = (AccessorInventoryBounds) mc.currentScreen;
        int height = event.resolution.getScaledHeight();
        int center = event.resolution.getScaledWidth() / 2;
        int top = height - 39 + MenuHud.inventoryBarOffset();
        int room = top - gui.aac$top() - gui.aac$height();
        EntityPlayer player = mc.thePlayer;
        if (event.type == ElementType.HEALTH) {
            int armor = GuiIngameForge.renderArmor ? ForgeHooks.getTotalArmorValue(player) : 0;
            int rows = healthRows(player.getMaxHealth() + player.getAbsorptionAmount());
            if (!crowded(room, rows, armor > 0)) return;
            compactLeft = true;
            event.setCanceled(true);
            int x = center - 91;
            if (visible("minecraft:health")) {
                int heartRow = mc.theWorld.getWorldInfo()
                    .isHardcoreModeEnabled() ? 45 : 0;
                int heart = player.isPotionActive(Potion.poison) ? 88 : player.isPotionActive(Potion.wither) ? 124 : 52;
                x = stat(mc, x, top, heart, heartRow, points(player.getHealth()));
                if (player.getAbsorptionAmount() > 0)
                    x = stat(mc, x, top, 160, heartRow, points(player.getAbsorptionAmount()));
            }
            if (armor > 0 && visible("minecraft:armor")) stat(mc, x, top, 34, 9, String.valueOf(armor));
            GuiIngameForge.left_height += 10;
        } else if (player.ridingEntity instanceof EntityLivingBase mount) {
            int rows = Math.min(3, healthRows(mount.getMaxHealth()));
            if (!crowded(room, rows, false)) return;
            event.setCanceled(true);
            if (visible("minecraft:mount_health")) {
                String value = points(mount.getHealth()) + "/" + points(mount.getMaxHealth());
                stat(mc, center + 80 - mc.fontRenderer.getStringWidth(value), top, 88, 9, value);
            }
            GuiIngameForge.right_height += 10;
        }
    }

    private boolean visible(String id) {
        return !dashboard || Dashboard.visible(id);
    }

    private static final class Dashboard {

        static boolean visible(String id) {
            HudElement element = HudRegistry.getElement(id);
            return element == null || HudRegistry.shouldRender(element);
        }
    }

    static int healthRows(float points) {
        return (int) Math.ceil(points / 20.0F);
    }

    static boolean crowded(int room, int rows, boolean armor) {
        int extra = rows - 1 + (armor ? 1 : 0);
        return extra > 0 && room < extra * 10;
    }

    private static String points(float value) {
        return Integer.toString((int) Math.ceil(value));
    }

    private int stat(Minecraft mc, int x, int y, int u, int v, String text) {
        GL11.glColor4f(1, 1, 1, 1);
        mc.getTextureManager()
            .bindTexture(icons);
        if (u != 34) drawTexturedModalRect(x, y, v == 9 ? 52 : 16, v, 9, 9);
        drawTexturedModalRect(x, y, u, v, 9, 9);
        mc.fontRenderer.drawStringWithShadow(text, x + 11, y + 1, 0xFFFFFF);
        mc.getTextureManager()
            .bindTexture(icons);
        return x + 16 + mc.fontRenderer.getStringWidth(text);
    }
}
