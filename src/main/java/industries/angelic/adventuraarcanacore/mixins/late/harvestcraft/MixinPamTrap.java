package industries.angelic.adventuraarcanacore.mixins.late.harvestcraft;

import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import industries.angelic.adventuraarcanacore.food.PamMeats;

@Pseudo
@Mixin(targets = "com.pam.harvestcraft.TrapRecipes", remap = false)
public abstract class MixinPamTrap {

    @ModifyArg(
        method = "initRecipes",
        at = @At(
            value = "INVOKE",
            target = "Lcom/pam/harvestcraft/TrapRecipes;addAnimalRecipe(Lnet/minecraft/item/Item;Lnet/minecraft/item/ItemStack;)V"),
        index = 1,
        require = 1)
    private static ItemStack adventuraarcanacore$catch(ItemStack original) {
        return PamMeats.trap(original);
    }
}
