package industries.angelic.adventuraarcanacore.mixins.late.serverutilities;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiInventory;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import industries.angelic.adventuraarcanacore.mixins.early.minecraft.AccessorInventoryBounds;

@Pseudo
@Mixin(targets = "serverutils.client.gui.GuiSidebar", remap = false)
public abstract class MixinPotionSidebar {

    @Shadow
    @Final
    private GuiContainer gui;
    @Shadow
    @Final
    public List<AccessorSidebarButton> buttons;
    @Shadow
    private boolean isDragging;

    // ServerUtilities recalculates positions before hit testing every frame. Leave its saved offsets alone.
    @Inject(method = "setButtonLocations", at = @At("RETURN"), require = 1)
    private void aac$clearEffects(Minecraft mc, int mouseX, int mouseY, CallbackInfo ci) {
        if (!(gui instanceof GuiInventory) || isDragging || buttons.isEmpty()) return;
        int count = mc.thePlayer.getActivePotionEffects()
            .size();
        if (count == 0) return;
        AccessorInventoryBounds bounds = (AccessorInventoryBounds) gui;
        int left = bounds.aac$left();
        int top = bounds.aac$top();
        int bottom = top + 32 + Math.min(count - 1, 4) * 33;
        int width = buttons.size() * 17 - 1;
        if (width > 176 || top < 37) return;
        for (AccessorSidebarButton button : buttons) {
            if (button.aac$x() >= left || button.aac$x() + 16 <= left - 124
                || button.aac$y() >= bottom
                || button.aac$y() + 16 <= top) continue;
            int x = left + (176 - width) / 2;
            for (AccessorSidebarButton entry : buttons) {
                entry.aac$x(x);
                entry.aac$y(top - 17);
                x += 17;
            }
            return;
        }
    }
}
