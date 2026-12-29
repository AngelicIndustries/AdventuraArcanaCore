package industries.angelic.adventuraarcanacore.mixins.late.carbon;

import org.lwjgl.input.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import carbonconfiglib.gui.base.screen.BaseCarbonScreen;

@Mixin(value = BaseCarbonScreen.class, remap = false)
public abstract class MixinCarbonWheel {

    // Catalogue reads individual events, leaving the accumulated delta for Carbon's first draw.
    @Inject(method = { "initGui", "func_73866_w_" }, at = @At("HEAD"), require = 1)
    private void aac$discardPreviousScreenWheel(CallbackInfo ci) {
        Mouse.getDWheel();
    }

    // lwjgl3ify already counts wheel steps. Dividing by 120 makes Carbon discard normal input.
    @ModifyConstant(method = { "drawScreen", "func_73863_a" }, constant = @Constant(doubleValue = 120.0), require = 1)
    private double aac$wheelUnit(double unit) {
        return 1.0;
    }
}
