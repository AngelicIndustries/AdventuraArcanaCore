package industries.angelic.adventuraarcanacore.mixins.early.minecraft;

import java.util.List;

import net.minecraft.client.gui.ChatLine;
import net.minecraft.client.gui.GuiNewChat;
import net.minecraft.util.IChatComponent;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(GuiNewChat.class)
public interface AccessorChatLines {

    @Accessor("field_146253_i")
    List<ChatLine> aac$displayLines();

    @Invoker("func_146237_a")
    void aac$wrapMessage(IChatComponent message, int id, int ticks, boolean refresh);
}
