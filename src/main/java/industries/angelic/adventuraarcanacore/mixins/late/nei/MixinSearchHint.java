package industries.angelic.adventuraarcanacore.mixins.late.nei;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

import codechicken.nei.SearchField;
import industries.angelic.adventuraarcanacore.compat.nei.ItemPanelLayout;

@Mixin(value = SearchField.GuiSearchField.class, remap = false)
public abstract class MixinSearchHint {

    @ModifyConstant(
        method = "<init>(Lcodechicken/nei/SearchTokenParser;)V",
        constant = @Constant(intValue = 0xFF303030),
        require = 1)
    private int aac$searchHint(int original) {
        return ItemPanelLayout.HINT_COLOR;
    }
}
