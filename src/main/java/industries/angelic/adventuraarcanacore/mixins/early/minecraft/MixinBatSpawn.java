package industries.angelic.adventuraarcanacore.mixins.early.minecraft;

import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.EntityBat;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

import industries.angelic.adventuraarcanacore.util.SpawnHeights;

@Mixin(EntityBat.class)
public abstract class MixinBatSpawn {

    @ModifyConstant(method = "getCanSpawnHere", constant = @Constant(intValue = 63), require = 1)
    private int adventuraarcanacore$surface(int original) {
        if (((Object) this).getClass() != EntityBat.class) return original;
        return SpawnHeights.surface((Entity) (Object) this);
    }
}
