package industries.angelic.adventuraarcanacore.mixins.early.minecraft;

import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import industries.angelic.adventuraarcanacore.compat.wildmobs.ArcticWolves;

/**
 * A wolf that spawns in a snowy biome has an arctic coat for life, saved with it and passed on to its pups: one
 * parent's
 * at random. Only vanilla's own wolves get it; other mods' wolves keep their looks.
 */
@Mixin(EntityWolf.class)
public abstract class MixinWolfArcticCoat extends EntityTameable implements ArcticWolves.Coat {

    private MixinWolfArcticCoat(World world) {
        super(world);
    }

    @Inject(method = "entityInit", at = @At("TAIL"), require = 1)
    private void adventuraarcanacore$watchCoat(CallbackInfo ci) {
        dataWatcher.addObject(ArcticWolves.WATCHER, Byte.valueOf((byte) 0));
    }

    @Override
    public boolean adventuraarcanacore$isArctic() {
        return dataWatcher.getWatchableObjectByte(ArcticWolves.WATCHER) == 1;
    }

    @Unique
    private void adventuraarcanacore$setArctic(boolean arctic) {
        dataWatcher.updateObject(ArcticWolves.WATCHER, Byte.valueOf((byte) (arctic ? 1 : 0)));
    }

    // Natural spawns, world generation and spawn eggs all come through here
    @Override
    public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
        data = super.onSpawnWithEgg(data);
        if (((Object) this).getClass() == EntityWolf.class) {
            BiomeGenBase biome = worldObj
                .getBiomeGenForCoords(MathHelper.floor_double(posX), MathHelper.floor_double(posZ));
            adventuraarcanacore$setArctic(biome != null && biome.getEnableSnow());
        }
        return data;
    }

    @Inject(method = "writeEntityToNBT", at = @At("TAIL"), require = 1)
    private void adventuraarcanacore$saveCoat(NBTTagCompound tag, CallbackInfo ci) {
        if (adventuraarcanacore$isArctic()) tag.setBoolean(ArcticWolves.NBT, true);
    }

    @Inject(method = "readEntityFromNBT", at = @At("TAIL"), require = 1)
    private void adventuraarcanacore$loadCoat(NBTTagCompound tag, CallbackInfo ci) {
        adventuraarcanacore$setArctic(tag.getBoolean(ArcticWolves.NBT));
    }

    @Inject(
        method = "createChild(Lnet/minecraft/entity/EntityAgeable;)Lnet/minecraft/entity/passive/EntityWolf;",
        at = @At("RETURN"),
        require = 1)
    private void adventuraarcanacore$inheritCoat(EntityAgeable mate, CallbackInfoReturnable<EntityWolf> cir) {
        EntityWolf pup = cir.getReturnValue();
        if (pup == null || pup.getClass() != EntityWolf.class) return;
        boolean mine = adventuraarcanacore$isArctic();
        boolean theirs = mate instanceof ArcticWolves.Coat coat && coat.adventuraarcanacore$isArctic();
        ((MixinWolfArcticCoat) (Object) pup).adventuraarcanacore$setArctic(rand.nextBoolean() ? mine : theirs);
    }
}
