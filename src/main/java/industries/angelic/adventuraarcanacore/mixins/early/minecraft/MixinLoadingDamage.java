package industries.angelic.adventuraarcanacore.mixins.early.minecraft;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.DamageSource;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import industries.angelic.adventuraarcanacore.compat.fluxloading.LoadingServer;

@Mixin(EntityPlayerMP.class)
public abstract class MixinLoadingDamage {

    // Other mods can still deal damage while terrain is loading.
    @Inject(method = "attackEntityFrom", at = @At("HEAD"), cancellable = true, require = 1)
    private void adventuraarcanacore$protectLoadingPlayer(DamageSource source, float damage,
        CallbackInfoReturnable<Boolean> cir) {
        EntityPlayerMP player = (EntityPlayerMP) (Object) this;
        if (LoadingServer.host(player.mcServer) == player) cir.setReturnValue(false);
    }
}
