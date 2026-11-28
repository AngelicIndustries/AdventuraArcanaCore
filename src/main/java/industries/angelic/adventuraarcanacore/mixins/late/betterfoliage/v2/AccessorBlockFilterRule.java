package industries.angelic.adventuraarcanacore.mixins.late.betterfoliage.v2;

import net.minecraft.block.Block;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

/** One of Better Foliage 2.0's block filter rules: whether it takes a block, and whether to keep it out. */
@Pseudo
@Mixin(targets = "mods.betterfoliage.config.blockfilters.BlockFilter$BlockFilterRule", remap = false)
public interface AccessorBlockFilterRule {

    @Invoker(value = "matchesBlock", remap = false)
    boolean adventuraarcanacore$matchesBlock(Block block, int metadata);

    @Accessor(value = "isBlockingRule", remap = false)
    boolean adventuraarcanacore$isBlockingRule();
}
