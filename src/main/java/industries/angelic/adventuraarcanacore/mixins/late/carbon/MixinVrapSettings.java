package industries.angelic.adventuraarcanacore.mixins.late.carbon;

import java.io.File;

import net.minecraftforge.common.config.Configuration;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import industries.angelic.adventuraarcanacore.compat.config.ConfigChanges;

// VRAP 1.0.3 applies this setting through a custom Forge entry.
@Pseudo
@Mixin(targets = "industries.angelic.vrap.VrapConfig", remap = false)
public abstract class MixinVrapSettings {

    @Shadow
    private static Configuration configuration;

    @Shadow
    public static void setCurseForgeTokenUrl(String value) {
        throw new AssertionError();
    }

    @Inject(method = "load", at = @At("RETURN"))
    private static void aac$bind(File file, CallbackInfo ci) {
        ConfigChanges.bind(
            configuration,
            "general",
            "curseForgeTokenUrl",
            () -> setCurseForgeTokenUrl(
                configuration.getCategory("general")
                    .get("curseForgeTokenUrl")
                    .getString()));
    }
}
