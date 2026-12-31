package industries.angelic.adventuraarcanacore.mixins.late.harvestcraft;

import net.minecraft.block.Block;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = "com.pam.harvestcraft.ItemPamSeedFood", remap = false)
public interface AccessorPamSeedFood {

    @Accessor(value = "plantId", remap = false)
    void adventuraarcanacore$setFoodCrop(Block crop);
}
