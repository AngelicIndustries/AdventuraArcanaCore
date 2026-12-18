package industries.angelic.adventuraarcanacore.mixins.late.specialmobs;

import java.util.Arrays;

import net.minecraft.entity.EntityLiving;
import net.minecraft.util.MathHelper;
import net.minecraft.world.biome.BiomeGenBase;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import industries.angelic.adventuraarcanacore.Config;

/**
 * Special Mobs leaves vanilla mobs as they are in the biomes of Config.specialMobsVanillaBiomes: it marks them as seen
 * and skips its swap.
 */
@Pseudo
@Mixin(targets = "toast.specialMobs.ReplacementEntry", remap = false)
public abstract class MixinReplacementKeepBiomes {

    @Shadow(remap = false)
    public EntityLiving entity;

    @Inject(method = "replace", at = @At("HEAD"), cancellable = true, remap = false)
    private void adventuraarcanacore$keepInBiome(CallbackInfo ci) {
        if (entity == null || entity.worldObj == null) return;
        BiomeGenBase biome = entity.worldObj
            .getBiomeGenForCoords(MathHelper.floor_double(entity.posX), MathHelper.floor_double(entity.posZ));
        if (biome == null || !Arrays.asList(Config.specialMobsVanillaBiomes)
            .contains(biome.biomeName)) return;
        entity.getEntityData()
            .setByte("smi", (byte) 1);
        ci.cancel();
    }
}
