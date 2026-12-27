package industries.angelic.adventuraarcanacore.mixins.late.twilightforest;

import net.minecraft.entity.Entity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

import industries.angelic.adventuraarcanacore.util.SpawnHeights;
import twilightforest.entity.passive.EntityTFMobileFirefly;

@Mixin(value = EntityTFMobileFirefly.class, remap = false)
public abstract class MixinMobileFireflySpawn {

    @ModifyConstant(method = { "getCanSpawnHere", "func_70601_bi" }, constant = @Constant(intValue = 63), require = 1)
    private int adventuraarcanacore$surface(int original) {
        return SpawnHeights.fireflyLimit((Entity) (Object) this, original);
    }
}
