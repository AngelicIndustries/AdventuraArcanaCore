package industries.angelic.adventuraarcanacore.mixins.late.plantmegapack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

import cpw.mods.fml.client.GuiScrollingList;

@Pseudo
@Mixin(targets = "plantmegapack.gui.PMPGuiStringList", remap = false)
public abstract class MixinPmpListBackground extends GuiScrollingList {

    @Unique
    private static final ResourceLocation aac$background = new ResourceLocation(
        "clearmybackground",
        "textures/gui/menu_list_background.png");

    @Unique
    private static final ResourceLocation aac$inWorld = new ResourceLocation(
        "clearmybackground",
        "textures/gui/inworld_menu_list_background.png");

    private MixinPmpListBackground(Minecraft mc, int width, int height, int top, int bottom, int left, int row) {
        super(mc, width, height, top, bottom, left, row);
    }

    // PMP paints opaque strips outside the list to hide partial rows. Clip both to the actual viewport.
    @WrapMethod(method = "drawScreen")
    private void aac$clip(int x, int y, float ticks, Operation<Void> draw) {
        Minecraft mc = Minecraft.getMinecraft();
        int scale = new ScaledResolution(mc, mc.displayWidth, mc.displayHeight).getScaleFactor();
        GL11.glPushAttrib(GL11.GL_SCISSOR_BIT);
        try {
            GL11.glEnable(GL11.GL_SCISSOR_TEST);
            GL11.glScissor(left * scale, mc.displayHeight - bottom * scale, listWidth * scale, (bottom - top) * scale);
            draw.call(x, y, ticks);
        } finally {
            GL11.glPopAttrib();
        }
    }

    @ModifyExpressionValue(
        method = "drawScreen",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/client/gui/Gui;optionsBackground:Lnet/minecraft/util/ResourceLocation;",
            remap = true))
    private ResourceLocation aac$transparentList(ResourceLocation original) {
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        return aac$background;
    }

    // The pause menu takes Forge's gradient path instead of binding the dirt texture.
    @Override
    protected void drawGradientRect(int x, int y, int right, int bottom, int start, int end) {
        GL11.glColor4f(1, 1, 1, 1);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(aac$inWorld);
        Gui.func_146110_a(x, y, 0, 0, right - x, bottom - y, 32, 32);
    }

    @ModifyConstant(method = "drawSlot", constant = @Constant(intValue = 0x80C080))
    private int aac$rowColor(int original) {
        return 0xC2E8AE;
    }
}
