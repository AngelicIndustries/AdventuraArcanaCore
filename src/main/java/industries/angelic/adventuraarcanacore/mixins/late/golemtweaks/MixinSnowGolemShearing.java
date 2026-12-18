package industries.angelic.adventuraarcanacore.mixins.late.golemtweaks;

import java.util.ArrayList;

import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import ganymedes01.etfuturum.configuration.configs.ConfigEntities;

/** Et Futurum handles vanilla snowmen on world join. Golem Tweaks also registers its own summonable snow golem. */
@Pseudo
@Mixin(targets = "golem_tweaks.entity_extensions.EntitySnowGolemExtension", remap = false)
public abstract class MixinSnowGolemShearing {

    @Inject(method = "isShearable", at = @At("HEAD"), cancellable = true, require = 1)
    private void adventuraarcanacore$leaveShearingToEtFuturum(CallbackInfoReturnable<Boolean> cir) {
        if (ConfigEntities.enableShearableSnowGolems) cir.setReturnValue(false);
    }

    /** Some tools call onSheared directly. Keep the pumpkin on the golem and drop nothing. */
    @Inject(method = "onSheared", at = @At("HEAD"), cancellable = true, require = 1)
    private void adventuraarcanacore$keepPumpkin(CallbackInfoReturnable<ArrayList<ItemStack>> cir) {
        if (ConfigEntities.enableShearableSnowGolems) cir.setReturnValue(new ArrayList<>());
    }
}
