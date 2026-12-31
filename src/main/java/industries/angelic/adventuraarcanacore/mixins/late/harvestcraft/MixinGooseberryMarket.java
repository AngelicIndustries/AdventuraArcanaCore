package industries.angelic.adventuraarcanacore.mixins.late.harvestcraft;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import cpw.mods.fml.common.registry.GameRegistry;

/** Both the market screen and the purchase packet use this getter, after PMP registers the bush. */
@Pseudo
@Mixin(targets = "com.pam.harvestcraft.MarketData", remap = false)
public abstract class MixinGooseberryMarket {

    @Inject(method = "getItem", at = @At("RETURN"), cancellable = true, require = 1)
    private void adventuraarcanacore$gooseberryBush(CallbackInfoReturnable<ItemStack> result) {
        ItemStack offer = result.getReturnValue();
        if (offer == null
            || !"harvestcraft:pamgooseberrySapling".equals(Item.itemRegistry.getNameForObject(offer.getItem()))) return;
        Item bush = GameRegistry.findItem("plantmegapack", "berrybushGoose");
        if (bush != null) result.setReturnValue(new ItemStack(bush, offer.stackSize));
    }
}
