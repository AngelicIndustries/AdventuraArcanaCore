package industries.angelic.adventuraarcanacore.mixins.early.minecraft;

import net.minecraft.client.network.NetHandlerPlayClient;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import industries.angelic.adventuraarcanacore.compat.loading.WorldProgress;
import industries.angelic.adventuraarcanacore.compat.loading.WorldProgress.Stage;

@Mixin(NetHandlerPlayClient.class)
public abstract class MixinJoinProgress {

    @Inject(method = "handleJoinGame", at = @At("HEAD"), require = 1)
    private void adventuraarcanacore$joined(CallbackInfo ci) {
        WorldProgress.stage(Stage.CLIENT);
    }
}
