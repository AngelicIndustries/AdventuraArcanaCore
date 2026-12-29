package industries.angelic.adventuraarcanacore.mixins.late.chromatictooltips;

import net.minecraft.client.settings.KeyBinding;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import industries.angelic.adventuraarcanacore.compat.nei.ItemZoomKey;

@Pseudo
@Mixin(targets = "com.slprime.chromatictooltips.ClientProxy", remap = false)
public abstract class MixinTooltipPageKey {

    @Shadow
    @Final
    public static KeyBinding nextPage;

    @Shadow
    @Final
    public static KeyBinding previousPage;

    // Skip only the page turn. The proxy must still mark the key held when Shift is released first.
    @WrapOperation(
        method = "onClientTick",
        at = @At(value = "INVOKE", target = "Lcom/slprime/chromatictooltips/TooltipHandler;nextTooltipPage()Z"),
        require = 1)
    private boolean aac$nextUnlessZooming(Operation<Boolean> original) {
        return !ItemZoomKey.matches(nextPage.getKeyCode()) && original.call();
    }

    @WrapOperation(
        method = "onClientTick",
        at = @At(value = "INVOKE", target = "Lcom/slprime/chromatictooltips/TooltipHandler;previousTooltipPage()Z"),
        require = 1)
    private boolean aac$previousUnlessZooming(Operation<Boolean> original) {
        return !ItemZoomKey.matches(previousPage.getKeyCode()) && original.call();
    }
}
