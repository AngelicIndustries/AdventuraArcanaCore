package industries.angelic.adventuraarcanacore.mixins.late.nei;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import codechicken.lib.vec.Rectangle4i;
import codechicken.nei.SubsetWidget;
import industries.angelic.adventuraarcanacore.compat.nei.ItemPanelLayout;

@Mixin(value = SubsetWidget.SubsetTag.class, remap = false)
public abstract class MixinSubsetMenu {

    // The second int local is the panel width, including the scrollbar at this point.
    // Limit it before NEI chooses a side so child placement and mouse targets use the same bounds.
    @ModifyVariable(
        method = "resize",
        ordinal = 1,
        require = 1,
        at = @At(value = "INVOKE", target = "Lcodechicken/lib/vec/Rectangle4i;y1()I", ordinal = 0))
    private int aac$limitWidth(int width, Rectangle4i screen, Rectangle4i parent, boolean dropRight) {
        return ItemPanelLayout.subsetWidth(width, parent.x1() - screen.x1(), screen.x2() - parent.x2());
    }
}
