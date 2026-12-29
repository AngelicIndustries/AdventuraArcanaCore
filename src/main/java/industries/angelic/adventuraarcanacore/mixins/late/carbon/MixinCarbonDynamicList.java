package industries.angelic.adventuraarcanacore.mixins.late.carbon;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.WrapWithCondition;

import carbonconfiglib.gui.base.widgets.CarbonDynamicList;
import carbonconfiglib.gui.base.widgets.CarbonList;
import industries.angelic.adventuraarcanacore.compat.CarbonThumb;
import industries.angelic.adventuraarcanacore.compat.ScrollAxis;

@Mixin(value = CarbonDynamicList.class, remap = false)
public abstract class MixinCarbonDynamicList {

    @Shadow
    protected boolean draggingStarted;

    @Unique
    private final ScrollAxis aac$dynamicWheel = new ScrollAxis();

    // Dynamic lists override both wheel and render. Let the hovered widget consume the event first.
    @WrapWithCondition(
        method = "mouseScroll",
        at = @At(value = "INVOKE", target = "Lcarbonconfiglib/gui/base/widgets/CarbonDynamicList;scroll(I)V"))
    private boolean aac$dynamicStep(CarbonDynamicList<?> list, int step) {
        return draggingStarted || !aac$dynamicWheel.wheel((float) list.getScrollAmount(), step, list.getMaxScroll());
    }

    @Inject(method = "render", at = @At("HEAD"))
    private void aac$animateDynamicList(CallbackInfo ci) {
        if (((CarbonThumb) this).adventuraarcanacore$drag(false) || !aac$dynamicWheel.isMoving()) return;
        CarbonDynamicList<?> list = (CarbonDynamicList<?>) (Object) this;
        float next = aac$dynamicWheel.position((float) list.getScrollAmount(), list.getMaxScroll());
        // CarbonList keeps a separate SmoothDouble. Finish it immediately to avoid a second easing pass.
        if (list instanceof CarbonList<?>) {
            ((CarbonList<?>) list).setScrollAmount(next, true);
        } else {
            list.setScrollAmount(next);
        }
    }

    @Inject(method = { "updateScrollingState", "replaceEntries", "scroll" }, at = @At("HEAD"))
    private void aac$stopDynamicWheel(CallbackInfo ci) {
        aac$dynamicWheel.stop();
    }
}
