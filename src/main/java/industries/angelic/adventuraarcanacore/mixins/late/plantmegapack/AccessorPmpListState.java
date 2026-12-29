package industries.angelic.adventuraarcanacore.mixins.late.plantmegapack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = "plantmegapack.gui.PMPGuiStringListState", remap = false)
public interface AccessorPmpListState {

    @Accessor("scrollDistance")
    float aac$getScrollDistance();

    @Accessor("scrollDistance")
    void aac$setScrollDistance(float value);
}
