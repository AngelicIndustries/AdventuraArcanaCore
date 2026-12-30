package industries.angelic.adventuraarcanacore.mixins.late.nei;

import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import codechicken.nei.Button;
import codechicken.nei.LayoutManager;
import codechicken.nei.LayoutStyleMinecraft;
import industries.angelic.adventuraarcanacore.core.PatchSwitches;

@Mixin(value = LayoutStyleMinecraft.class, remap = false)
public abstract class MixinControlLabels {

    @WrapOperation(
        method = "drawButton",
        at = @At(value = "INVOKE", target = "Lcodechicken/lib/gui/GuiDraw;drawStringC(Ljava/lang/String;III)V"),
        require = 1)
    private void aac$centerControlLabel(String text, int x, int y, int color, Operation<Void> draw,
        @Local(argsOnly = true) Button button) {
        boolean quantity = button == LayoutManager.more || button == LayoutManager.less;
        boolean pull = LayoutManager.bookmarkPanel != null && button == LayoutManager.bookmarkPanel.pullBookmarkedItems;
        if (!(quantity && PatchSwitches.enabled("neiItemPanel") || pull && PatchSwitches.enabled("neiBookmarkPanel"))) {
            draw.call(text, x, y, color);
            return;
        }
        // P, + and - occupy five pixels of a six-pixel advance, centered on row three.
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
