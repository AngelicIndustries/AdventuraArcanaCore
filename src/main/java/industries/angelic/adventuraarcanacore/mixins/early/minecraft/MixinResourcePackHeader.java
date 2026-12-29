package industries.angelic.adventuraarcanacore.mixins.early.minecraft;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiResourcePackList;
import net.minecraft.client.gui.GuiSlot;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.Tessellator;

import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

@Mixin(GuiResourcePackList.class)
public abstract class MixinResourcePackHeader {

    // Clear My Background clips rows in drawSelectionBox. Vanilla draws the header before that.
    @WrapMethod(method = "drawListHeader")
    private void aac$clipHeader(int x, int y, Tessellator tess, Operation<Void> original) {
        GuiSlot list = (GuiSlot) (Object) this;
        if (y >= list.top) {
            original.call(x, y, tess);
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (y + mc.fontRenderer.FONT_HEIGHT + 1 <= list.top) return;
        int scale = new ScaledResolution(mc, mc.displayWidth, mc.displayHeight).getScaleFactor();
        GL11.glPushAttrib(GL11.GL_SCISSOR_BIT);
        try {
            GL11.glEnable(GL11.GL_SCISSOR_TEST);
            GL11.glScissor(
                list.left * scale,
                mc.displayHeight - list.bottom * scale,
                (list.right - list.left) * scale,
                (list.bottom - list.top) * scale);
            original.call(x, y, tess);
        } finally {
            GL11.glPopAttrib();
        }
    }
}
