package industries.angelic.adventuraarcanacore.mixins.late.nei;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(targets = "codechicken.nei.recipe.RecipeSearchBar", remap = false)
public abstract class MixinRecipeSearchBar {

    // NEI inlines FIELD_MARGIN, FIELD_MARGIN - GAP and FIELD_MARGIN / 2.
    // Reserve three digits on each side of the slash without shifting the field as pages turn.
    @Unique
    private static final int AAC_COUNTER_WIDTH = 48;

    @ModifyConstant(method = "place", constant = @Constant(intValue = 40), require = 1)
    private int aac$reserveCounter(int original) {
        return AAC_COUNTER_WIDTH;
    }

    @ModifyConstant(method = "updateCounter", constant = @Constant(intValue = 38), require = 1)
    private int aac$fitCounter(int original) {
        return AAC_COUNTER_WIDTH - 2;
    }

    @ModifyConstant(method = "draw", constant = @Constant(intValue = 20), require = 1)
    private int aac$centerCounter(int original) {
        return AAC_COUNTER_WIDTH / 2;
    }
}
