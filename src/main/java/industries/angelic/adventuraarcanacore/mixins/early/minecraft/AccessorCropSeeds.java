package industries.angelic.adventuraarcanacore.mixins.early.minecraft;

import net.minecraft.block.Block;
import net.minecraft.item.ItemSeeds;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ItemSeeds.class)
public interface AccessorCropSeeds {

    @Accessor("field_150925_a")
    void adventuraarcanacore$setSeedCrop(Block crop);
}
