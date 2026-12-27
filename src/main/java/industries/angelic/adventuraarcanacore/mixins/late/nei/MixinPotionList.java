package industries.angelic.adventuraarcanacore.mixins.late.nei;

import net.minecraft.potion.PotionEffect;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import codechicken.nei.GuiPotionCreator;

@Mixin(value = GuiPotionCreator.GuiSlotPotionEffects.class, remap = false)
public abstract class MixinPotionList {

    // A previously truncated ID can point at an empty registry slot.
    @Redirect(
        method = "getEffect",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/potion/PotionEffect;getPotionID()I", remap = true))
    private int adventuraarcanacore$skipMissingEffect(PotionEffect effect) {
        return effect == null ? -1 : effect.getPotionID();
    }
}
