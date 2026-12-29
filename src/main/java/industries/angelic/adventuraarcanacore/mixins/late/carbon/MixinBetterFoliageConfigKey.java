package industries.angelic.adventuraarcanacore.mixins.late.carbon;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import industries.angelic.adventuraarcanacore.compat.config.ConfigShortcuts;

@Pseudo
@Mixin(targets = "mods.betterfoliage.client.ClientRegistry", remap = false)
public abstract class MixinBetterFoliageConfigKey {

    @Inject(
        method = "onKeyPressed",
        at = @At(value = "NEW", target = "mods/betterfoliage/config/gui/ConfigsGui"),
        cancellable = true,
        require = 1)
    private void aac$openRegisteredConfig(CallbackInfo ci) {
        if (ConfigShortcuts.open("BetterFoliage")) ci.cancel();
    }
}
