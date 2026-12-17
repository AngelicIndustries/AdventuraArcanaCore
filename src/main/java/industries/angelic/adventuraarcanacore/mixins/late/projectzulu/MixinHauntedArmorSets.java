package industries.angelic.adventuraarcanacore.mixins.late.projectzulu;

import net.minecraft.entity.EntityLiving;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import industries.angelic.adventuraarcanacore.compat.projectzulu.HauntedArmorSets;

/**
 * Project Zulu's haunted armor wore iron or gold wherever it appeared. It now wears one of the hauntedArmorSets for
 * its dimension: other mods' armor too, and only the Aether's in the Aether.
 */
@Pseudo
@Mixin(targets = "com.stek101.projectzulu.common.mobs.entity.EntityHauntedArmor", remap = false)
public abstract class MixinHauntedArmorSets {

    @Inject(method = "setRandomArmor", at = @At("HEAD"), cancellable = true, remap = false, require = 1)
    private void adventuraarcanacore$suitForDimension(World world, CallbackInfo ci) {
        ItemStack[] equipment = HauntedArmorSets.pick(world.provider.dimensionId, world.rand);
        if (equipment == null) return;
        EntityLiving self = (EntityLiving) (Object) this;
        for (int slot = 0; slot < equipment.length; slot++) self.setCurrentItemOrArmor(slot, equipment[slot]);
        ci.cancel();
    }
}
