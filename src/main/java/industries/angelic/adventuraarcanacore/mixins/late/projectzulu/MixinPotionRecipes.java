package industries.angelic.adventuraarcanacore.mixins.late.projectzulu;

import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import industries.angelic.adventuraarcanacore.compat.projectzulu.ZuluBrews;
import industries.angelic.adventuraarcanacore.compat.projectzulu.ZuluPotions;

@Pseudo
@Mixin(
    targets = { "com.stek101.projectzulu.common.potion.subitem.SubItemPotionBubbling",
        "com.stek101.projectzulu.common.potion.subitem.SubItemPotionGeneric" },
    remap = false)
public abstract class MixinPotionRecipes {

    @ModifyVariable(method = "getPotionResult", at = @At("HEAD"), argsOnly = true, ordinal = 1, require = 1)
    private ItemStack adventuraarcanacore$baseBottle(ItemStack stack) {
        return ZuluPotions.brewingInput(stack);
    }

    // Both canBrew and brewPotions ask for the result. Returning null also prevents wasting the ingredient.
    @ModifyReturnValue(method = "getPotionResult", at = @At("RETURN"), require = 1)
    private ItemStack adventuraarcanacore$uniqueResult(ItemStack result, ItemStack ingredient, ItemStack input) {
        return ZuluBrews.result(result, ingredient, input);
    }
}
