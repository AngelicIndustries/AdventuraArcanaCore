package industries.angelic.adventuraarcanacore.mixins.late.waila;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import industries.angelic.adventuraarcanacore.compat.ScrollAxis;
import mcp.mobius.waila.gui.events.MouseEvent;
import mcp.mobius.waila.gui.widgets.LayoutCropping;
import mcp.mobius.waila.gui.widgets.ViewportScrollable;

@Mixin(value = ViewportScrollable.class, remap = false)
public abstract class MixinViewportScrollable {

    @Shadow
    int yOffset;
    @Shadow
    int step;

    @Unique
    private final ScrollAxis aac$wheel = new ScrollAxis();

    @Unique
    private int aac$limit() {
        ViewportScrollable view = (ViewportScrollable) (Object) this;
        if (view.getAttachedWidget() == null) return 0;
        return Math.max(
            0,
            view.getAttachedWidget()
                .getSize()
                .getY()
                - view.getSize()
                    .getY());
    }

    @Inject(method = "onMouseWheel", at = @At("HEAD"), cancellable = true)
    private void aac$step(MouseEvent event, CallbackInfo ci) {
        // Waila can receive LWJGL 2 wheel units or individual lwjgl3ify notches.
        float notches = Math.abs(event.z) >= 120 ? event.z / 120f : Integer.signum(event.z);
        if (aac$wheel.wheel(-yOffset, -notches * step, aac$limit())) ci.cancel();
    }

    @Inject(method = "draw()V", at = @At("HEAD"))
    private void aac$animate(CallbackInfo ci) {
        if (!aac$wheel.isMoving()) return;
        ViewportScrollable view = (ViewportScrollable) (Object) this;
        yOffset = -Math.round(aac$wheel.position(-yOffset, aac$limit()));
        ((LayoutCropping) view.getWidget("Cropping")).setOffsets(0, yOffset);
        ((ViewportScrollable.Escalator) view.getWidget("Escalator")).setOffset(yOffset);
    }

    @Inject(method = { "attachWidget", "onMouseClick", "onMouseDrag" }, at = @At("HEAD"))
    private void aac$reset(CallbackInfo ci) {
        aac$wheel.stop();
    }
}
