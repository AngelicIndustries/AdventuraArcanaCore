package industries.angelic.adventuraarcanacore.mixins.late.wildmobs;

import net.minecraft.entity.Entity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

import industries.angelic.adventuraarcanacore.util.SpawnHeights;

@Pseudo
@Mixin(targets = "com.wildmobsmod.entity.passive.jellyfish.EntityJellyfish", remap = false)
public abstract class MixinJellyfishSpawn {

    // Only the water branch compares against 55. The Nether has its own lava search.
    @ModifyConstant(
        method = { "getCanSpawnHere", "func_70601_bi" },
        constant = @Constant(doubleValue = 55),
        require = 1)
    private double adventuraarcanacore$waterDepth(double original) {
        return SpawnHeights.jellyfishLimit((Entity) (Object) this);
    }
}
