package industries.angelic.adventuraarcanacore.mixins.late.betterfoliage.v2;

import net.minecraft.block.Block;
import net.minecraft.world.IBlockAccess;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

import industries.angelic.adventuraarcanacore.compat.betterfoliage.SaltGrassTint;

/** Salt grass has a white multiplier. SaltyMod draws the biome color on a separate grass_top overlay. */
@Pseudo
@Mixin(targets = "mods.betterfoliage.client.render.features.GrassRenderer", remap = false)
public abstract class MixinSaltGrassTint {

    @ModifyExpressionValue(
        method = "setGrassColor",
        at = @At(
            value = "INVOKE",
            target = "Lmods/betterfoliage/client/registries/GrassRegistry;getColorForSprite(Lnet/minecraft/util/IIcon;)I"),
        require = 1)
    private int adventuraarcanacore$saltGrassTint(int fallback, @Local(argsOnly = true) Block block,
        @Local(argsOnly = true) IBlockAccess world, @Local(argsOnly = true, ordinal = 0) int x,
        @Local(argsOnly = true, ordinal = 1) int y, @Local(argsOnly = true, ordinal = 2) int z) {
        return SaltGrassTint.color(fallback, block, world, x, y, z);
    }
}
