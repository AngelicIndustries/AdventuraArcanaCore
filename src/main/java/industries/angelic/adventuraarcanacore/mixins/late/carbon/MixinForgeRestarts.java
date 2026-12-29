package industries.angelic.adventuraarcanacore.mixins.late.carbon;

import net.minecraftforge.common.config.Configuration;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import carbonconfiglib.gui.impl.forge.ForgeConfig;
import industries.angelic.adventuraarcanacore.compat.config.ConfigRestarts;

@Mixin(value = ForgeConfig.class, remap = false)
public abstract class MixinForgeRestarts {

    @Shadow
    Configuration config;

    @Shadow
    public abstract String getModId();

    @Inject(
        method = "<init>(Lcpw/mods/fml/common/ModContainer;Lnet/minecraftforge/common/config/Configuration;Ljava/lang/String;)V",
        at = @At("RETURN"))
    private void aac$inheritRestarts(CallbackInfo ci) {
        ConfigRestarts.inherit(config, getModId());
    }

    @Inject(
        method = "loadBackup",
        at = @At(
            value = "INVOKE",
            target = "Lcarbonconfiglib/gui/impl/forge/ForgeConfig;scanConfigs(Ljava/util/function/Predicate;)Z"))
    private void aac$restoredRestarts(CallbackInfo ci) {
        ConfigRestarts.inherit(config, getModId());
    }
}
