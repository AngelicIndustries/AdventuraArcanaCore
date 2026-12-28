package industries.angelic.adventuraarcanacore.mixins.late.projectzulu;

import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import industries.angelic.adventuraarcanacore.compat.projectzulu.ZuluBrews;

@Pseudo
@Mixin(targets = "com.stek101.projectzulu.common.potion.subitem.SubItemPotionGeneric", remap = false)
public abstract class MixinPotionDuration {

    @ModifyReturnValue(method = "calculateDuration", at = @At("RETURN"), require = 1)
    private int adventuraarcanacore$duration(int original, int damage) {
        return ZuluBrews.duration(((AccessorSubItemPotion) this).adventuraarcanacore$getBottle(), damage, original);
    }

    @ModifyReturnValue(method = "getDisplayName", at = @At("RETURN"), require = 1)
    private String adventuraarcanacore$vanillaName(String original, ItemStack stack) {
        return ZuluBrews.listed(stack) ? ZuluBrews.name(stack) : original;
    }
}
