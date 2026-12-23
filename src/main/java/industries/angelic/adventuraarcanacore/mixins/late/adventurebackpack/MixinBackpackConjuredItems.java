package industries.angelic.adventuraarcanacore.mixins.late.adventurebackpack;

import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import industries.angelic.uraltezauber.api.item.ConjuredItemData;

@Pseudo
@Mixin(
    targets = { "com.darkona.adventurebackpack.inventory.SlotTool",
        "com.darkona.adventurebackpack.inventory.SlotBackpack" },
    remap = false)
public abstract class MixinBackpackConjuredItems {

    // Shift-click falls back to storage if the tool slot refuses a stack. Both checks must reject it
    // before the backpack decrements the source and Uralte Zauber cancels Slot.putStack.
    @Inject(method = { "isValidTool", "isValidItem" }, at = @At("HEAD"), cancellable = true, require = 1)
    private static void adventuraarcanacore$keepConjuredItem(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (ConjuredItemData.isConjuredItem(stack)) cir.setReturnValue(false);
    }
}
