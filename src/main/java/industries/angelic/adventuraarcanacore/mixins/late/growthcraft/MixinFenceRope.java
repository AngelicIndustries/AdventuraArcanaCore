package industries.angelic.adventuraarcanacore.mixins.late.growthcraft;

import java.util.ArrayList;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import cpw.mods.fml.common.registry.GameRegistry;

/** ItemRope copies the Natura species onto the roped block, but the reverse lookup has a fixed metadata of zero. */
@Pseudo
@Mixin(targets = "growthcraft.core.common.block.BlockFenceRope", remap = false)
public abstract class MixinFenceRope {

    @ModifyExpressionValue(
        method = { "onBlockActivated", "func_149727_a" },
        at = @At(value = "INVOKE", target = "Lgrowthcraft/core/common/block/BlockFenceRope;getFenceBlockMetadata()I"),
        require = 1)
    private int adventuraarcanacore$untie(int stored, World world, int x, int y, int z) {
        return (Object) this == GameRegistry.findBlock("Growthcraft", "grc.naturaFenceRope")
            ? world.getBlockMetadata(x, y, z)
            : stored;
    }

    @Inject(method = "getDrops", at = @At("RETURN"), require = 1)
    private void adventuraarcanacore$breakFence(World world, int x, int y, int z, int meta, int fortune,
        CallbackInfoReturnable<ArrayList<ItemStack>> result) {
        if (meta == 0 || (Object) this != GameRegistry.findBlock("Growthcraft", "grc.naturaFenceRope")) return;
        Block fence = GameRegistry.findBlock("Natura", "Natura.fence");
        for (ItemStack drop : result.getReturnValue()) {
            if (drop.getItem() == Item.getItemFromBlock(fence)) drop.setItemDamage(meta);
        }
    }
}
