package industries.angelic.adventuraarcanacore.mixins.late.carbon;

import java.io.File;

import net.minecraftforge.common.config.Configuration;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import industries.angelic.adventuraarcanacore.compat.config.ConfigChanges;

// Older Ping Display 1.1.0 reloads only from the Done button on its Forge screen.
@Pseudo
@Mixin(targets = "industries.angelic.olderpingdisplay.Config", remap = false)
public abstract class MixinOlderPingSettings {

    @Shadow
    public static Configuration getRawConfig() {
        throw new AssertionError();
    }

    @Shadow
    public static void loadConfig(File file) {
        throw new AssertionError();
    }

    // Keep Carbon and the original GUI attached to the same Configuration on subsequent loads.
    @Redirect(method = "loadConfig", at = @At(value = "NEW", target = "net/minecraftforge/common/config/Configuration"))
    private static Configuration aac$reuse(File file) {
        Configuration previous = getRawConfig();
        return previous != null && file.equals(previous.getConfigFile()) ? previous : new Configuration(file);
    }

    @Unique
    private static boolean aac$applying;

    // Carbon has already loaded the backup or saved these properties. Loading a second
    // time would replace the Property objects referenced by open controls.
    @Redirect(
        method = "loadConfig",
        at = @At(value = "INVOKE", target = "Lnet/minecraftforge/common/config/Configuration;load()V"))
    private static void aac$read(Configuration config) {
        if (!aac$applying) config.load();
    }

    @Inject(method = "loadConfig", at = @At("RETURN"))
    private static void aac$bind(File file, CallbackInfo ci) {
        Configuration config = getRawConfig();
        if (aac$applying) return;
        Runnable reload = () -> {
            aac$applying = true;
            try {
                loadConfig(file);
            } finally {
                aac$applying = false;
            }
        };
        for (String name : config.getCategory("general")
            .keySet()) {
            ConfigChanges.bind(config, "general", name, reload);
        }
    }
}
