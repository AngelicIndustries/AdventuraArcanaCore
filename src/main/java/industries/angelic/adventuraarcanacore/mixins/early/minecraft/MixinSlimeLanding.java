package industries.angelic.adventuraarcanacore.mixins.early.minecraft;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import cpw.mods.fml.common.Loader;
import industries.angelic.adventuraarcanacore.compat.etfuturum.StickySurface;

@Mixin(Entity.class)
public abstract class MixinSlimeLanding {

    // A full cube never gets the overlap callback EFR uses to restore the bounce.
    // Intercept only the velocity reset after landing, leaving web handling alone.
    @WrapOperation(
        method = "moveEntity",
        slice = @Slice(from = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;updateFallState(DZ)V")),
        at = @At(value = "FIELD", target = "Lnet/minecraft/entity/Entity;motionY:D", opcode = Opcodes.PUTFIELD),
        require = 1)
    private void adventuraarcanacore$land(Entity entity, double velocity, Operation<Void> original) {
        if (entity.onGround && entity.motionY < 0
            && !entity.isSneaking()
            && StickySurface.under(entity) instanceof StickySurface.Slime) {
            velocity = -entity.motionY * (entity instanceof EntityLivingBase ? 1 : .8);
            if (velocity < .1) {
                double drag = .4 + velocity * .2;
                entity.motionX *= drag;
                entity.motionZ *= drag;
            }
        }
        original.call(entity, velocity);
    }

    @WrapOperation(
        method = "func_145775_I",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/block/Block;onEntityCollidedWithBlock(Lnet/minecraft/world/World;IIILnet/minecraft/entity/Entity;)V"),
        require = 1)
    private void adventuraarcanacore$bedContact(Block block, World world, int x, int y, int z, Entity entity,
        Operation<Void> original) {
        double previous = entity.motionY;
        original.call(block, world, x, y, z, entity);
        // EFR keys pending bounces by entity id. On an integrated server a player can pick up the
        // other side's bounce while rising through the bed. Let EFR consume it, but keep the ascent.
        if (block == Blocks.bed && world.isRemote
            && !entity.onGround
            && previous > 0
            && entity.motionY > 0
            && entity.motionY != previous
            && Loader.isModLoaded("etfuturum")) {
            entity.motionY = previous;
        }
    }
}
