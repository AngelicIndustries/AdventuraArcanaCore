package industries.angelic.adventuraarcanacore.mixins.early.minecraft;

import net.minecraft.item.ItemStack;
import net.minecraftforge.common.ChestGenHooks;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import industries.angelic.adventuraarcanacore.unify.PreferredStacks;

@Mixin(value = ChestGenHooks.class, remap = false)
public abstract class MixinPreferredChestLoot {

    @ModifyVariable(method = "generateStacks", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 1)
    private static ItemStack adventuraarcanacore$chest(ItemStack input) {
        return PreferredStacks.preferred(input);
    }
}
