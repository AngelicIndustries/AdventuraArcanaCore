package industries.angelic.adventuraarcanacore.mixins.late.codechickencore;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import codechicken.core.gui.GuiScrollPane;
import codechicken.core.gui.GuiScrollSlot;
import industries.angelic.adventuraarcanacore.compat.ScrollAxis;

/** NEI option panes still use CodeChickenCore's fractional scrolling. */
@Mixin(value = GuiScrollPane.class, remap = false)
public abstract class MixinGuiScrollPane {

    @Shadow
    protected float percentscrolled;

    @Unique
    private final ScrollAxis adventuraarcanacore$axis = new ScrollAxis();

    @Inject(method = "scroll", at = @At("HEAD"), cancellable = true)
    private void adventuraarcanacore$wheel(int amount, CallbackInfo ci) {
        GuiScrollPane pane = (GuiScrollPane) (Object) this;
        if (pane.isScrolling() || (pane instanceof GuiScrollSlot && !((GuiScrollSlot) pane).smoothScroll)) return;
        int content = pane.contentHeight();
        if (content <= pane.windowBounds().height || content <= 0) return;
        // Match GuiScrollPane.scroll's native step, expressed as a fraction of the scrollbar travel.
        float step = amount * pane.height / (2f * content);
        if (adventuraarcanacore$axis.wheel(percentscrolled, step, 1)) ci.cancel();
    }

    @Inject(method = "draw", at = @At("HEAD"))
    private void adventuraarcanacore$animate(CallbackInfo ci) {
        percentscrolled = adventuraarcanacore$axis.position(percentscrolled, 1);
    }

    @Inject(method = { "mouseClicked", "showSlot" }, at = @At("HEAD"))
    private void adventuraarcanacore$stopOnClickOrSelection(CallbackInfo ci) {
        adventuraarcanacore$axis.stop();
    }
}
