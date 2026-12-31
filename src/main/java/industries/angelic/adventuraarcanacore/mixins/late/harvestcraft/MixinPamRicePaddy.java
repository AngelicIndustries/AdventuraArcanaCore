package industries.angelic.adventuraarcanacore.mixins.late.harvestcraft;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import cpw.mods.fml.common.registry.GameRegistry;
import industries.angelic.adventuraarcanacore.food.PamFood;
import industries.angelic.adventuraarcanacore.unify.PreferredStacks;

/** Keep crops whose harvest doubled as their seed plantable after switching to Pam's food. */
@Pseudo
@Mixin(targets = "com.pam.harvestcraft.ItemPamSeedFood", remap = false)
public abstract class MixinPamRicePaddy {

    @Inject(method = { "onItemUse", "func_77648_a" }, at = @At("HEAD"), cancellable = true, require = 1)
    private void adventuraarcanacore$plant(ItemStack held, EntityPlayer player, World world, int x, int y, int z,
        int side, float hitX, float hitY, float hitZ, CallbackInfoReturnable<Boolean> result) {
        if (side != 1 || held.getItemDamage() != 0) return;
        boolean rice = held.getItem() == PamFood.produce("rice");
        Item seed;
        if (rice && world.getBlock(x, y, z) == GameRegistry.findBlock("Growthcraft|Rice", "grc.paddyField")) {
            seed = GameRegistry.findItem("Growthcraft|Rice", "grc.rice");
        } else {
            // Pam's and Plant Mega Pack share planting sites. Sneak to plant the Plant Mega Pack crop.
            if (!player.isSneaking() || (!rice && held.getItem() != PamFood.produce("peanut"))) return;
            seed = GameRegistry.findItem("plantmegapack", rice ? "foodRice" : "foodPeanuts");
        }
        if (seed == null || seed == held.getItem()) return;
        ItemStack original = new ItemStack(seed, held.stackSize);
        if (PreferredStacks.preferred(original)
            .getItem() != held.getItem()) return;

        // Keep the seed's own soil and permission checks. PMP also checks the item in the supplied stack.
        boolean planted = seed.onItemUse(original, player, world, x, y, z, side, hitX, hitY, hitZ);
        if (planted) held.stackSize = original.stackSize;
        result.setReturnValue(planted);
    }
}
