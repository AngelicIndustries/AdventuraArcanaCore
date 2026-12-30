package industries.angelic.adventuraarcanacore.mixins.early.minecraft;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ChatLine;
import net.minecraft.client.gui.GuiNewChat;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.entity.player.EntityPlayer;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

import industries.angelic.adventuraarcanacore.Config;
import industries.angelic.adventuraarcanacore.core.InventoryChatMode;
import industries.angelic.adventuraarcanacore.gui.InventoryChat;
import industries.angelic.adventuraarcanacore.gui.InventoryChatFade;

@Mixin(GuiNewChat.class)
public abstract class MixinInventoryChat {

    @Shadow
    @Final
    private Minecraft mc;
    @Shadow
    @Final
    private List<ChatLine> chatLines;
    @Unique
    private InventoryChat aac$inventoryChat;

    @WrapMethod(method = "drawChat")
    private void aac$inventoryMessages(int ticks, Operation<Void> original) {
        GuiNewChat chat = (GuiNewChat) (Object) this;
        if (mc.currentScreen instanceof GuiContainer screen && !(chat instanceof InventoryChat)
            && Config.inventoryChat != InventoryChatMode.OFF
            && mc.gameSettings.chatVisibility != EntityPlayer.EnumChatVisibility.HIDDEN
            && !chatLines.isEmpty()
            && ticks - chatLines.get(0)
                .getUpdatedCounter() < 200) {
            int right = InventoryChat.rightEdge(screen.width, ((AccessorInventoryBounds) screen).aac$left());
            if (right < chat.func_146228_f() + 6) {
                if (Config.inventoryChat == InventoryChatMode.FADE) {
                    InventoryChatFade.draw(mc, screen, right, () -> original.call(ticks));
                } else {
                    if (aac$inventoryChat == null) aac$inventoryChat = new InventoryChat(mc);
                    aac$inventoryChat.drawBeside(mc, screen, chatLines, right, ticks);
                }
                return;
            }
        }
        original.call(ticks);
    }
}
