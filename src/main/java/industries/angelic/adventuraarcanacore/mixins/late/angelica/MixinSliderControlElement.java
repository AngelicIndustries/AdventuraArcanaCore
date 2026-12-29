package industries.angelic.adventuraarcanacore.mixins.late.angelica;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;

import org.lwjgl.input.Mouse;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import industries.angelic.adventuraarcanacore.compat.AngelicaDrag;
import industries.angelic.adventuraarcanacore.core.PatchSwitches;
import me.jellysquid.mods.sodium.client.gui.options.Option;
import me.jellysquid.mods.sodium.client.gui.options.control.ControlElement;
import me.jellysquid.mods.sodium.client.gui.utils.Rect2i;

@Pseudo
@Mixin(
    targets = "me.jellysquid.mods.sodium.client.gui.options.control.element.SodiumControlElementFactory$SliderControlElement",
    remap = false)
public abstract class MixinSliderControlElement implements AngelicaDrag {

    @Shadow
    @Final
    private Rect2i sliderBounds;
    @Shadow
    @Final
    private int min;
    @Shadow
    @Final
    private int range;
    @Shadow
    @Final
    private int interval;

    @Shadow
    private void setValue(double value) {
        throw new AssertionError();
    }

    @Shadow
    private void renderSlider() {
        throw new AssertionError();
    }

    @Unique
    private int aac$scale;
    @Unique
    private int aac$anchor;
    @Unique
    private int aac$start;
    @Unique
    private boolean aac$fine;

    @Unique
    @SuppressWarnings("unchecked")
    private Option<Integer> aac$option() {
        return ((ControlElement<Integer>) (Object) this).getOption();
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void aac$grab(double x, double y, int button, CallbackInfoReturnable<Boolean> cir) {
        AngelicaDrag.Host host = AngelicaDrag.screen();
        if (host == null || button != 0 || !sliderBounds.contains((int) x, (int) y) || !aac$option().isAvailable())
            return;
        Minecraft mc = Minecraft.getMinecraft();
        aac$scale = new ScaledResolution(mc, mc.displayWidth, mc.displayHeight).getScaleFactor();
        aac$fine = false;
        host.adventuraarcanacore$grab(this);
        adventuraarcanacore$move(Mouse.getEventX(), Mouse.getEventY());
        cir.setReturnValue(true);
    }

    @Override
    public void adventuraarcanacore$move(int x, int y) {
        Option<Integer> option = aac$option();
        if (!option.isAvailable()) return;
        double guiX = (double) x / aac$scale;
        boolean precision = PatchSwitches.enabled("angelicaSliderPrecision");
        if (!PatchSwitches.enabled("angelicaSliderDrag")
            && !sliderBounds.contains((int) guiX, (Minecraft.getMinecraft().displayHeight - y - 1) / aac$scale)) return;

        // Keep fine mode until mouse-up so releasing Shift first never jumps back to the track position.
        if (precision && !aac$fine && GuiScreen.isShiftKeyDown()) {
            aac$fine = true;
            aac$anchor = x;
            aac$start = option.getValue();
        }
        if (aac$fine) {
            int steps = (x - aac$anchor) / 2;
            setValue((aac$start - min + (double) steps * interval) / range);
        } else {
            setValue(((precision ? guiX : Math.floor(guiX)) - sliderBounds.getX()) / sliderBounds.getWidth());
        }
    }

    @Inject(method = "mouseDragged", at = @At("HEAD"), cancellable = true)
    private void aac$skipRoundedDrag(double x, double y, int button, CallbackInfoReturnable<Boolean> cir) {
        AngelicaDrag.Host host = AngelicaDrag.screen();
        if (host != null) cir.setReturnValue(button == 0 && host.adventuraarcanacore$held() == this);
    }

    @Inject(method = "renderStandaloneValue", at = @At("HEAD"), cancellable = true)
    private void aac$showHeldSlider(CallbackInfo ci) {
        AngelicaDrag.Host host = AngelicaDrag.screen();
        if (host != null && host.adventuraarcanacore$held() == this
            && aac$option().isAvailable()
            && PatchSwitches.enabled("angelicaSliderDrag")) {
            renderSlider();
            ci.cancel();
        }
    }
}
