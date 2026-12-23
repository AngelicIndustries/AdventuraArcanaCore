package industries.angelic.adventuraarcanacore.mixins.late.betterfoliage.v2;

import net.coderbot.iris.Iris;
import net.irisshaders.iris.api.v0.IrisApi;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.init.Blocks;
import net.minecraft.util.IIcon;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.gtnewhorizons.angelica.config.AngelicaConfig;

/** Better Foliage draws the tufts in the ground block's render call. Only the tufts need the tall grass material. */
@Pseudo
@Mixin(targets = "mods.betterfoliage.client.render.features.GrassRenderer", remap = false)
public abstract class MixinGrassRenderer {

    // Both the mixed and single texture paths draw a pair of crossed squares.
    @Redirect(
        method = "renderWorldBlock",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/RenderBlocks;drawCrossedSquares(Lnet/minecraft/util/IIcon;DDDF)V",
            remap = true),
        require = 2)
    private void adventuraarcanacore$shortGrass(RenderBlocks renderer, IIcon icon, double x, double y, double z,
        float size) {
        if (!AngelicaConfig.enableIris || !IrisApi.getInstance()
            .isShaderPackInUse()) {
            renderer.drawCrossedSquares(icon, x, y, z, size);
            return;
        }

        Iris.setShaderMaterialOverride(Blocks.tallgrass, 1);
        try {
            renderer.drawCrossedSquares(icon, x, y, z, size);
        } finally {
            Iris.resetShaderMaterialOverride();
        }
    }
}
