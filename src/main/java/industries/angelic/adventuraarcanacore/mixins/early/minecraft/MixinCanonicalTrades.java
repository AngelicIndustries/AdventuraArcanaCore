package industries.angelic.adventuraarcanacore.mixins.early.minecraft;

import net.minecraft.item.ItemStack;
import net.minecraft.village.MerchantRecipe;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import industries.angelic.adventuraarcanacore.unify.PreferredStacks;

/** Piglins construct offers with stacks. Myrmex and existing villagers load them from NBT. */
@Mixin(MerchantRecipe.class)
public abstract class MixinCanonicalTrades {

    @Shadow
    private ItemStack itemToBuy;
    @Shadow
    private ItemStack secondItemToBuy;
    @Shadow
    private ItemStack itemToSell;

    @Inject(
        method = {
            "<init>(Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemStack;)V",
            "readFromTags" },
        at = @At("RETURN"),
        require = 2)
    private void adventuraarcanacore$preferredTrade(CallbackInfo ci) {
        itemToBuy = PreferredStacks.preferred(itemToBuy);
        secondItemToBuy = PreferredStacks.preferred(secondItemToBuy);
        itemToSell = PreferredStacks.preferred(itemToSell);
    }
}
