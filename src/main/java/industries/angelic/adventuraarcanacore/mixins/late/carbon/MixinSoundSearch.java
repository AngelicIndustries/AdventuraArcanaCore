package industries.angelic.adventuraarcanacore.mixins.late.carbon;

import java.util.Locale;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import carbonconfiglib.gui.nodes.base.BaseElement;
import carbonconfiglib.gui.nodes.base.IElementContext;
import industries.angelic.adventuraarcanacore.compat.config.SoundPage;

@Mixin(value = BaseElement.class, remap = false)
public abstract class MixinSoundSearch {

    @Shadow
    protected IElementContext context;

    @Shadow
    public abstract String getNodeName();

    @Inject(method = "containsSearch", at = @At("RETURN"), cancellable = true)
    private void aac$matchSoundId(String search, CallbackInfoReturnable<Boolean> cir) {
        if (context instanceof SoundPage.Screen && !cir.getReturnValueZ()
            && getNodeName().toLowerCase(Locale.ROOT)
                .contains(search))
            cir.setReturnValue(true);
    }
}
