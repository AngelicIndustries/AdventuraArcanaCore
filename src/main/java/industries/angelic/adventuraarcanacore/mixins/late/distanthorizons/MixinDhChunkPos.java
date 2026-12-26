package industries.angelic.adventuraarcanacore.mixins.late.distanthorizons;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

import com.seibel.distanthorizons.core.pos.DhChunkPos;

@Mixin(value = DhChunkPos.class, remap = false)
public abstract class MixinDhChunkPos {

    @Shadow
    protected int x;

    @Shadow
    protected int z;

    /**
     * @author jack
     * @reason Preserve Objects.hash(x, z) including integer overflow without boxing or creating a varargs array.
     */
    @Overwrite(remap = false)
    public int hashCode() {
        return 31 * (31 + x) + z;
    }
}
