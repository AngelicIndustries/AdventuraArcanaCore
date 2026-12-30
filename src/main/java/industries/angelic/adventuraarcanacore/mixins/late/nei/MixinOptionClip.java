package industries.angelic.adventuraarcanacore.mixins.late.nei;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;

import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import codechicken.core.gui.GuiScrollPane;
import codechicken.nei.config.GuiOptionList;
import codechicken.nei.config.OptionScrollPane;

@Mixin(value = GuiScrollPane.class, remap = false)
public abstract class MixinOptionClip {

    // NEI normally hides partial rows behind opaque header and footer textures.
    @WrapOperation(
        method = "draw",
        at = @At(value = "INVOKE", target = "Lcodechicken/core/gui/GuiScrollPane;drawContent(IIF)V"),
        require = 1)
    private void aac$clipRows(GuiScrollPane pane, int x, int y, float frame, Operation<Void> draw) {
        if (!(pane instanceof GuiOptionList.OptionScrollSlot || pane instanceof OptionScrollPane)) {
            draw.call(pane, x, y, frame);
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        int scale = new ScaledResolution(mc, mc.displayWidth, mc.displayHeight).getScaleFactor();
        GL11.glPushAttrib(GL11.GL_SCISSOR_BIT);
        try {
            GL11.glEnable(GL11.GL_SCISSOR_TEST);
            GL11.glScissor(0, mc.displayHeight - (pane.y + pane.height) * scale, mc.displayWidth, pane.height * scale);
            draw.call(pane, x, y, frame);
        } finally {
            GL11.glPopAttrib();
        }
    }
}
