package industries.angelic.adventuraarcanacore.mixins.late.projectzulu;

import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import industries.angelic.adventuraarcanacore.compat.projectzulu.ZuluPotions;

@Pseudo
@Mixin(targets = "com.stek101.projectzulu.common.potion.subitem.SubItemPotionRegistry", remap = false)
public abstract class MixinPotionInputs {

    // Both stand slots and the brewing check must agree on which bottles can go in.
    @ModifyVariable(
        method = { "isItemPotion(Lnet/minecraft/item/ItemStack;)Z",
            "getPotion(Lnet/minecraft/item/ItemStack;)Lcom/stek101/projectzulu/common/potion/subitem/SubItemPotion;" },
        at = @At("HEAD"),
        argsOnly = true,
        require = 2)
    private ItemStack adventuraarcanacore$vanillaInput(ItemStack stack) {
        return ZuluPotions.brewingInput(stack);
    }
}
