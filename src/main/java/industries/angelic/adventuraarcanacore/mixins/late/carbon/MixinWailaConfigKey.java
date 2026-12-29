package industries.angelic.adventuraarcanacore.mixins.late.carbon;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import industries.angelic.adventuraarcanacore.compat.config.ConfigShortcuts;

@Pseudo
@Mixin(targets = "mcp.mobius.waila.client.KeyEvent", remap = false)
public abstract class MixinWailaConfigKey {

    @Inject(
        method = "onKeyEvent",
        at = @At(value = "NEW", target = "mcp/mobius/waila/gui/screens/config/ScreenConfig"),
        cancellable = true,
        require = 1)
    private void aac$openRegisteredConfig(CallbackInfo ci) {
        if (ConfigShortcuts.open("Waila")) ci.cancel();
    }
}
