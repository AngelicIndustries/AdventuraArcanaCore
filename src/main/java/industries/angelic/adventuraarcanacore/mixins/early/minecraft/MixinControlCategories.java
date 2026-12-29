package industries.angelic.adventuraarcanacore.mixins.early.minecraft;

import net.minecraft.client.settings.KeyBinding;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import cpw.mods.fml.common.Loader;

@Mixin(KeyBinding.class)
public abstract class MixinControlCategories {

    // Change the constructor argument so the category registry, sorting and search all agree.
    @ModifyVariable(method = "<init>", at = @At("HEAD"), argsOnly = true, ordinal = 1, require = 1)
    private static String aac$category(String category, String description, int code, String original) {
        if ("Activate item in inventory".equals(description) && "Miscellaneous".equals(category))
            return "key.categories.misc";
        if ("nei.options.keys.showenchant".equals(description) && "nei.options.keys".equals(category)) return "Waila";
        if ("key.ae2_terminal_search".equals(description) && "key.categories.bogosorter".equals(category)
            && Loader.isModLoaded("controlling")
            && !Loader.isModLoaded("appliedenergistics2")) return "key.categories.bogosorter.hidden";
        return category;
    }
}
