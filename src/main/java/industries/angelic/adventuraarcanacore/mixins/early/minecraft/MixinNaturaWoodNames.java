package industries.angelic.adventuraarcanacore.mixins.early.minecraft;

import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import industries.angelic.adventuraarcanacore.wood.NaturaNames;

// Both Natura items inherit a single translation key for all thirteen finishes.
@Mixin(ItemStack.class)
public abstract class MixinNaturaWoodNames {

    @Inject(method = "getDisplayName", at = @At("HEAD"), cancellable = true)
    private void aac$woodName(CallbackInfoReturnable<String> cir) {
        String name = NaturaNames.display((ItemStack) (Object) this);
        if (name != null) cir.setReturnValue(name);
    }
}
