package industries.angelic.adventuraarcanacore.compat.etfuturum;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

/** Early entity mixins can identify patched blocks without loading Et Futurum. */
public final class StickySurface {

    public interface Slime {
    }

    private StickySurface() {}

    public static Block under(Entity entity) {
        return entity.worldObj.getBlock(
            MathHelper.floor_double(entity.posX),
            MathHelper.floor_double(entity.boundingBox.minY - .2),
            MathHelper.floor_double(entity.posZ));
    }
}
