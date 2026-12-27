package industries.angelic.adventuraarcanacore.mixins.early.minecraft;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

@Mixin(EntitySlime.class)
public abstract class MixinSwampSlimeSpawn extends EntityLiving {

    private MixinSwampSlimeSpawn(World world) {
        super(world);
    }

    @ModifyExpressionValue(
        method = "getCanSpawnHere",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/World;getBiomeGenForCoords(II)Lnet/minecraft/world/biome/BiomeGenBase;"),
        require = 1)
    private BiomeGenBase adventuraarcanacore$swamp(BiomeGenBase biome) {
        if (((Object) this).getClass() == EntitySlime.class
            && BiomeDictionary.isBiomeOfType(biome, BiomeDictionary.Type.SWAMP)) return BiomeGenBase.swampland;
        return biome;
    }

    // The height map gives the first open block. Keep vanilla's strict comparisons and all its other rolls.
    @ModifyConstant(method = "getCanSpawnHere", constant = @Constant(doubleValue = 50), require = 1)
    private double adventuraarcanacore$aboveGround(double original) {
        if (((Object) this).getClass() != EntitySlime.class) return original;
        return worldObj.getHeightValue(MathHelper.floor_double(posX), MathHelper.floor_double(posZ)) - 1;
    }

    @ModifyConstant(method = "getCanSpawnHere", constant = @Constant(doubleValue = 70), require = 1)
    private double adventuraarcanacore$atSurface(double original) {
        if (((Object) this).getClass() != EntitySlime.class) return original;
        return worldObj.getHeightValue(MathHelper.floor_double(posX), MathHelper.floor_double(posZ)) + 1;
    }
}
