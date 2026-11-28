package industries.angelic.adventuraarcanacore.mixins.late.betterfoliage;

import java.util.List;

import net.minecraft.block.Block;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import industries.angelic.adventuraarcanacore.compat.betterfoliage.FilterCache;

/**
 * Better Foliage's block filters remember each block's answer in a plain HashMap keyed by a boxed long, filled as
 * chunks are drawn. Angelica draws chunks on several threads, and a lookup during another thread's put could find the
 * block and then get nothing back, crashing the game (a NullPointerException in BlockFilterSet.matches). Every lookup
 * also boxed a new key: half of the garbage chunk drawing made. The answers now sit in AAC's FilterCache, read with no
 * lock and no allocation. This is Better Foliage 1.2.4's layout; v2 holds the same patch for 2.0.
 */
@Pseudo
@Mixin(targets = "mods.betterfoliage.config.BlockFilterSet", remap = false)
public abstract class MixinBlockFilterCache {

    @Shadow(remap = false)
    @Final
    private List<?> rules;

    @Unique
    private FilterCache adventuraarcanacore$cache;

    @Inject(method = "<init>(Ljava/util/List;)V", at = @At("RETURN"), remap = false, require = 1)
    private void adventuraarcanacore$cache(List<?> rules, CallbackInfo ci) {
        adventuraarcanacore$cache = new FilterCache(this::adventuraarcanacore$evaluate);
    }

    /**
     * @author jack
     * @reason It runs for every block of every chunk drawn, on several threads at once, so it must neither lock nor
     *         allocate, and a cancellable inject would allocate on every call.
     */
    @Overwrite(remap = false)
    public boolean matches(Block block, int metadata) {
        return adventuraarcanacore$cache.matches(block, metadata);
    }

    /** What Better Foliage's rules say, the first that takes the block deciding. */
    @Unique
    private boolean adventuraarcanacore$evaluate(Block block, int metadata) {
        for (Object rule : rules) {
            AccessorBlockFilterRule filter = (AccessorBlockFilterRule) rule;
            if (filter.adventuraarcanacore$matchesBlock(block, metadata))
                return !filter.adventuraarcanacore$isBlockingRule();
        }
        return false;
    }
}
