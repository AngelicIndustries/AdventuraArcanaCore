package industries.angelic.adventuraarcanacore.mixins.late.serverutilities;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import industries.angelic.adventuraarcanacore.compat.ScrollAxis;

@Pseudo
@Mixin(targets = "serverutils.lib.gui.ScrollBar", remap = false)
public abstract class MixinScrollBar {

    @Shadow
    private int grab;

    @Shadow
    public abstract int getValue();

    @Shadow
    public abstract int getMaxValue();

    @Shadow
    public abstract int getScrollStep();

    @Unique
    private final ScrollAxis adventuraarcanacore$axis = new ScrollAxis();

    @Unique
    private boolean adventuraarcanacore$settingFrame;

    // Let ServerUtilities choose the hovered panel and the horizontal or vertical bar first.
    @Inject(
        method = "mouseScrolled",
        at = @At(value = "INVOKE", target = "Lserverutils/lib/gui/ScrollBar;getValue()I"),
        cancellable = true)
    private void adventuraarcanacore$wheel(int scroll, CallbackInfoReturnable<Boolean> cir) {
        if (grab != -10000) return;
        if (!getClass().getName()
            .equals("serverutils.lib.gui.PanelScrollBar")) return;
        // GuiWrapper passes LWJGL wheel deltas, GuiContainerWrapper passes notches.
        float notches = Math.abs(scroll) >= 120 ? scroll / 120f : Integer.signum(scroll);
        if (adventuraarcanacore$axis.wheel(getValue(), -notches * getScrollStep(), getMaxValue())) {
            cir.setReturnValue(true);
        }
    }

    // draw calls setValue even at rest. Keep that call so PanelScrollBar.onMoved updates the panel.
    @ModifyArg(method = "draw", at = @At(value = "INVOKE", target = "Lserverutils/lib/gui/ScrollBar;setValue(I)V"))
    private int adventuraarcanacore$animate(int value) {
        if (grab != -10000 || !adventuraarcanacore$axis.isMoving()) return value;
        adventuraarcanacore$settingFrame = true;
        return Math.round(adventuraarcanacore$axis.position(value, getMaxValue()));
    }

    @Inject(method = "setValue", at = @At("HEAD"))
    private void adventuraarcanacore$stopOnDragOrReset(CallbackInfo ci) {
        if (!adventuraarcanacore$settingFrame) adventuraarcanacore$axis.stop();
        adventuraarcanacore$settingFrame = false;
    }
}
