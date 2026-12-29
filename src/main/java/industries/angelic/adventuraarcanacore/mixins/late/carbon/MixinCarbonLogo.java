package industries.angelic.adventuraarcanacore.mixins.late.carbon;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import carbonconfiglib.gui.base.screen.BaseCarbonScreen;
import carbonconfiglib.gui.base.widgets.ModLogo;

@Mixin(value = BaseCarbonScreen.class, remap = false)
public abstract class MixinCarbonLogo {

    // Carbon ignores the returned logo. Skip registration, including the click target.
    @Inject(method = "modlogo(IIII)Lcarbonconfiglib/gui/base/widgets/ModLogo;", at = @At("HEAD"), cancellable = true)
    private void aac$skipLogo(int x, int y, int width, int height, CallbackInfoReturnable<ModLogo> cir) {
        cir.setReturnValue(null);
    }
}
