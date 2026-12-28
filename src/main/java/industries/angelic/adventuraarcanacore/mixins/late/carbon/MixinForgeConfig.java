package industries.angelic.adventuraarcanacore.mixins.late.carbon;

import net.minecraftforge.common.config.Configuration;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import carbonconfiglib.gui.api.node.IConfigNode;
import carbonconfiglib.gui.impl.forge.ForgeConfig;
import industries.angelic.adventuraarcanacore.compat.config.ConfigTree;

@Mixin(value = ForgeConfig.class, remap = false)
public abstract class MixinForgeConfig {

    @Shadow
    Configuration config;

    @Shadow
    public abstract String getModId();

    @Shadow
    public abstract String getFileName();

    @Inject(method = "getRootNode", at = @At("HEAD"), cancellable = true)
    private void aac$configTree(CallbackInfoReturnable<IConfigNode> cir) {
        cir.setReturnValue(new ConfigTree(config, getModId(), getFileName()));
    }
}
