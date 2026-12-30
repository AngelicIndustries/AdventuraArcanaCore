package industries.angelic.adventuraarcanacore.mixins.late.nei;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;

import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import codechicken.nei.Button;
import codechicken.nei.LayoutManager;
import codechicken.nei.LayoutStyleMinecraft;
import codechicken.nei.NEIClientConfig;
import codechicken.nei.NEIClientUtils;
import industries.angelic.adventuraarcanacore.compat.nei.ItemPanelLayout;

@Mixin(value = LayoutStyleMinecraft.class, remap = false)
public abstract class MixinQuantityLayout {

    @Inject(method = "layoutFooter", at = @At("RETURN"), require = 1)
    private void aac$fitQuantity(CallbackInfo ci) {
        if (!NEIClientConfig.showItemQuantityWidget()) return;
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        if (!NEIClientConfig.isSearchWidgetCentered() && LayoutManager.searchField.w
            < 12 + font.getStringWidth(NEIClientUtils.translate("inventory.search.placeholder"))) {
            ItemPanelLayout.stackSearch(
                LayoutManager.itemPanel,
                LayoutManager.searchField,
                LayoutManager.quantity,
                LayoutManager.less,
                LayoutManager.more);
        }
        String hint = NEIClientUtils.translate("itempanel.quantity.default");
        ItemPanelLayout
            .quantity(LayoutManager.quantity, LayoutManager.less, LayoutManager.more, font.getStringWidth(hint));
    }

    @WrapOperation(
        method = "drawButton",
        at = @At(value = "INVOKE", target = "Lcodechicken/lib/gui/GuiDraw;drawStringC(Ljava/lang/String;III)V"),
        require = 1)
    private void aac$centerQuantitySign(String text, int x, int y, int color, Operation<Void> draw,
        @Local(argsOnly = true) Button button) {
        if (button != LayoutManager.more && button != LayoutManager.less) {
            draw.call(text, x, y, color);
            return;
        }
        // Both signs occupy five pixels of a six-pixel advance, centered on row three.
        // NEI also rounds down the midpoint on odd widths. Keep the half pixels at larger GUI scales.
        GL11.glPushMatrix();
        try {
            GL11.glTranslatef(0.5F + (button.w & 1) * 0.5F, 0.5F, 0);
            draw.call(text, x, y, color);
        } finally {
            GL11.glPopMatrix();
        }
    }
}
