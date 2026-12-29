package industries.angelic.adventuraarcanacore.mixins.late.angelica;

import net.coderbot.iris.gui.element.IrisGuiSlot;
import net.minecraft.client.gui.GuiSlot;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import industries.angelic.adventuraarcanacore.compat.AngelicaWheel;
import industries.angelic.adventuraarcanacore.compat.ScrollAxis;
import industries.angelic.adventuraarcanacore.core.PatchSwitches;

// Iris replaces GuiSlot.drawScreen, including its wheel loop and drag handling.
@Mixin(value = IrisGuiSlot.class, remap = false)
public abstract class MixinIrisGuiSlotScroll {

    @Shadow
    boolean scrolling;

    @Unique
    private final ScrollAxis aac$wheel = new ScrollAxis();

    @Unique
    private int aac$lastScroll;

    // Read the stored delta after VintageResourcify has suppressed wheel events behind its popups.
    @ModifyVariable(
        method = { "drawScreen", "func_148128_a" },
        slice = @Slice(from = @At(value = "INVOKE", target = "Lorg/lwjgl/input/Mouse;getEventDWheel()I")),
        at = @At(value = "STORE", ordinal = 0),
        index = 7,
        require = 0)
    private int aac$wheelStep(int delta) {
        if (delta == 0 || scrolling || !PatchSwitches.enabled("scrollIris")) return delta;
        GuiSlot list = (GuiSlot) (Object) this;
        aac$lastScroll = list.getAmountScrolled();
        float step = -Integer.signum(delta) * list.slotHeight / 2f;
        return aac$wheel.wheel(aac$lastScroll, step, list.func_148135_f()) ? 0 : delta;
    }

    @Inject(method = { "drawScreen", "func_148128_a" }, at = @At("HEAD"), require = 1)
    private void aac$animate(CallbackInfo ci) {
        GuiSlot list = (GuiSlot) (Object) this;
        int steps = AngelicaWheel.take();
        if (!scrolling && steps != 0) {
            aac$lastScroll = list.getAmountScrolled();
            float pixels = -steps * list.slotHeight / 2f;
            if (!PatchSwitches.enabled("scrollIris")
                || !aac$wheel.wheel(aac$lastScroll, pixels, list.func_148135_f())) {
                list.scrollBy(Math.round(pixels));
            }
        }
        if (!aac$wheel.isMoving()) return;
        int current = list.getAmountScrolled();
        // Search, navigation and scrollToIndex can change the position between draws.
        if (scrolling || current != aac$lastScroll) {
            aac$wheel.stop();
            return;
        }
        int next = Math.round(aac$wheel.position(current, list.func_148135_f()));
        if (current != next) list.scrollBy(next - current);
        aac$lastScroll = list.getAmountScrolled();
    }
}
