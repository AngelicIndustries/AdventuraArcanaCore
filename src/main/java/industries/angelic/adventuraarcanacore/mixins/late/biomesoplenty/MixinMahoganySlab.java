package industries.angelic.adventuraarcanacore.mixins.late.biomesoplenty;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/** WOOD2 has six textures and recipes. The creative list ends one entry early in BoP 2.1.0.2308. */
@Pseudo
@Mixin(targets = "biomesoplenty.common.blocks.BlockBOPSlab", remap = false)
public abstract class MixinMahoganySlab {

    @ModifyConstant(method = { "getSubBlocks", "func_149666_a" }, constant = @Constant(intValue = 5), require = 1)
    private int adventuraarcanacore$includeMahogany(int count) {
        return count + 1;
    }
}
