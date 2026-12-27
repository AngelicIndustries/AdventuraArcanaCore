package industries.angelic.adventuraarcanacore.mixins.early.minecraft;

import java.util.Map;

import net.minecraft.client.resources.LanguageManager;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import industries.angelic.adventuraarcanacore.compat.mobrewindmm.SeaNaga;

@Mixin(LanguageManager.class)
public abstract class MixinSeaNagaNames {

    // Forge only fills missing keys. Change MM's entries after all resource domains load, before StringTranslate.
    @ModifyArg(
        method = "onResourceManagerReload",
        at = @At(
            value = "INVOKE",
            target = "Lcpw/mods/fml/common/registry/LanguageRegistry;mergeLanguageTable(Ljava/util/Map;Ljava/lang/String;)V",
            remap = false),
        index = 0,
        require = 1)
    private Map<String, String> adventuraarcanacore$seaNaga(Map<String, String> translations, String language) {
        SeaNaga.rename(translations, language);
        return translations;
    }
}
