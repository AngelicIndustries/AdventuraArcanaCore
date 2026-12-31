package industries.angelic.adventuraarcanacore.mixins.late.harvestcraft;

import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import industries.angelic.adventuraarcanacore.food.PamMeats;

@Pseudo
@Mixin(targets = "com.pam.harvestcraft.FishRegistry", remap = false)
public abstract class MixinPamFishing {

    @ModifyArg(
        method = "registerItems",
        at = @At(
            value = "INVOKE",
            target = "Lcom/pam/harvestcraft/FishRegistry;registerNormal(Lnet/minecraft/item/ItemStack;I)V"),
        index = 0,
        require = 1)
    private static ItemStack adventuraarcanacore$catch(ItemStack original) {
        return PamMeats.fishing(original);
    }
}
