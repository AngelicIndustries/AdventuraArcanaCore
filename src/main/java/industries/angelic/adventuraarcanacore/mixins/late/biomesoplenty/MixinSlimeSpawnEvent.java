package industries.angelic.adventuraarcanacore.mixins.late.biomesoplenty;

import net.minecraft.entity.monster.EntitySlime;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "biomesoplenty.common.eventhandler.entity.SlimeSpawnEventHandler", remap = false)
public abstract class MixinSlimeSpawnEvent {

    // An ALLOW here bypasses getCanSpawnHere. It already handles Forge swamps with the patch on.
    @Inject(method = "canSlimeSpawn", at = @At("HEAD"), cancellable = true, require = 1)
    private void adventuraarcanacore$deferToVanilla(EntitySlime slime, CallbackInfoReturnable<Boolean> cir) {
        if (slime.getClass() == EntitySlime.class) cir.setReturnValue(false);
    }
}
