package industries.angelic.adventuraarcanacore.mixins.late.carbon;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.WrapWithCondition;

import carbonconfiglib.gui.base.widgets.AbstractScrollList;
import industries.angelic.adventuraarcanacore.compat.CarbonThumb;
import industries.angelic.adventuraarcanacore.compat.ScrollAxis;
import industries.angelic.adventuraarcanacore.compat.ThumbDrag;

@Mixin(value = AbstractScrollList.class, remap = false)
public abstract class MixinAbstractScrollList implements CarbonThumb {

    @Shadow
    private boolean scrolling;

    @Unique
    private final ThumbDrag aac$thumb = new ThumbDrag();

    @Inject(method = "updateScrollingState", at = @At("RETURN"))
    private void aac$grabThumb(double x, double y, int button, CallbackInfo ci) {
        AbstractScrollList<?> list = (AbstractScrollList<?>) (Object) this;
        if (!scrolling || !list.isMouseOver(x, y)) return;
        int height = list.getBottom() - list.getTop();
        int max = list.getMaxScroll();
        if (max <= 0 || height <= 8) return;
        int thumb = Math.min(height - 8, Math.max(32, height * height / (max + height - 4)));
        aac$thumb.begin(list.getTop(), height, thumb, list.getScrollAmount(), max);
    }

    @Override
    public boolean adventuraarcanacore$drag(boolean release) {
        if (!aac$thumb.active()) return false;
        AbstractScrollList<?> list = (AbstractScrollList<?>) (Object) this;
        list.setScrollAmount(aac$thumb.position(release));
        return true;
    }

    @Inject(method = "mouseDrag", at = @At("HEAD"), cancellable = true)
    private void aac$keepGrabPoint(CallbackInfoReturnable<Boolean> cir) {
        if (aac$thumb.active()) cir.setReturnValue(true);
    }

    @Inject(method = "mouseRelease", at = @At("HEAD"))
    private void aac$release(CallbackInfoReturnable<Boolean> cir) {
        adventuraarcanacore$drag(true);
    }

    @Unique
    private final ScrollAxis aac$wheel = new ScrollAxis();

    @WrapWithCondition(
        method = "mouseScroll",
        at = @At(value = "INVOKE", target = "Lcarbonconfiglib/gui/base/widgets/AbstractScrollList;setScrollAmount(D)V"))
    private boolean aac$wheelStep(AbstractScrollList<?> list, double target) {
        double current = list.getScrollAmount();
        return !aac$wheel.wheel((float) current, (float) (target - current), list.getMaxScroll());
    }

    @Inject(method = "render", at = @At("HEAD"))
    private void aac$animate(CallbackInfo ci) {
        if (adventuraarcanacore$drag(false) || !aac$wheel.isMoving()) return;
        AbstractScrollList<?> list = (AbstractScrollList<?>) (Object) this;
        list.setScrollAmount(aac$wheel.position((float) list.getScrollAmount(), list.getMaxScroll()));
    }

    @Inject(method = { "updateScrollingState", "clearEntries", "replaceEntries", "scroll" }, at = @At("HEAD"))
    private void aac$stopWheel(CallbackInfo ci) {
        aac$wheel.stop();
        aac$thumb.stop();
    }
}
