package industries.angelic.adventuraarcanacore.mixins.late.plantmegapack;

import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import industries.angelic.adventuraarcanacore.Config;
import industries.angelic.adventuraarcanacore.food.PamFood;
import industries.angelic.adventuraarcanacore.food.TomatoCrop;
import industries.angelic.adventuraarcanacore.food.WildCrops;

@Pseudo
@Mixin(targets = "plantmegapack.block.PMPBlockPlant", remap = false)
public abstract class MixinPmpTomato {

    @Inject(method = "getFoodItemStack", at = @At("HEAD"), cancellable = true, require = 1)
    private void adventuraarcanacore$tomato(String id, int count, CallbackInfoReturnable<ItemStack> result) {
        if ((Object) this == TomatoCrop.plant()) result.setReturnValue(new ItemStack(PamFood.produce("tomato"), count));
    }

    @Inject(method = "getSeedItemStack", at = @At("HEAD"), cancellable = true, require = 1)
    private void adventuraarcanacore$tomatoSeeds(String id, int count, CallbackInfoReturnable<ItemStack> result) {
        if ((Object) this == TomatoCrop.plant()) result.setReturnValue(new ItemStack(PamFood.seed("tomato"), count));
    }

    // Biomic's wild tomatoes grow on natural soil. Planting still goes through each seed item's farmland checks.
    @Inject(method = { "canBlockStay", "func_149718_j" }, at = @At("HEAD"), cancellable = true, require = 1)
    private void adventuraarcanacore$wildTomato(World world, int x, int y, int z,
        CallbackInfoReturnable<Boolean> result) {
        if ((Object) this == TomatoCrop.plant() && Config.wildFoodInBiomic
            && world.getBlock(x, y, z) == TomatoCrop.plant()
            && WildCrops.naturalGround(world.getBlock(x, y - 1, z))) result.setReturnValue(true);
    }
}
