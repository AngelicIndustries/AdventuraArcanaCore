package industries.angelic.adventuraarcanacore.mixins.late.mobrewindiceandfire;

import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import industries.angelic.adventuraarcanacore.unify.PreferredStacks;

/** Hives fill cocoons directly and use the same lookup for the ore in their treasure rooms. */
@Pseudo
@Mixin(targets = "industries.angelic.mobrewindiceandfire.block.MyrmexLoot", remap = false)
public abstract class MixinMyrmexLoot {

    @ModifyReturnValue(method = "find", at = @At("RETURN"), require = 1)
    private static ItemStack adventuraarcanacore$treasure(ItemStack stack) {
        return PreferredStacks.preferred(stack);
    }
}
