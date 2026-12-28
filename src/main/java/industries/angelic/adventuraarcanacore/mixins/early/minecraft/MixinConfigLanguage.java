package industries.angelic.adventuraarcanacore.mixins.early.minecraft;

import java.util.Map;

import net.minecraft.client.resources.LanguageManager;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import industries.angelic.adventuraarcanacore.compat.config.ConfigLabels;

@Mixin(LanguageManager.class)
public abstract class MixinConfigLanguage {

    // All domains and the active resource packs have merged by this point.
    @ModifyArg(
        method = "onResourceManagerReload",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/util/StringTranslate;replaceWith(Ljava/util/Map;)V"),
        index = 0)
    private Map<String, String> aac$configLanguage(Map<String, String> translations) {
        ConfigLabels.reload(translations);
        return translations;
    }
}
