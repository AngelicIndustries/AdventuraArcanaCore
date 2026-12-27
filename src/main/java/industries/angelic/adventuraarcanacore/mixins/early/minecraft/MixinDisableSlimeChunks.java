package industries.angelic.adventuraarcanacore.mixins.early.minecraft;

import net.minecraft.entity.monster.EntitySlime;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(EntitySlime.class)
public abstract class MixinDisableSlimeChunks {

    @ModifyConstant(method = "getCanSpawnHere", constant = @Constant(doubleValue = 40), require = 1)
    private double adventuraarcanacore$noSlimeChunks(double original) {
        return ((Object) this).getClass() == EntitySlime.class ? Double.NEGATIVE_INFINITY : original;
    }
}
