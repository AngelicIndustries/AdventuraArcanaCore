package industries.angelic.adventuraarcanacore.mixins.early.minecraft;

import net.minecraft.client.Minecraft;
import net.minecraftforge.common.config.Configuration;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import industries.angelic.adventuraarcanacore.core.rfb.CarbonRegistration;

@Mixin(Minecraft.class)
public abstract class MixinCarbonConfig {

    // Carbon references Minecraft classes that cannot resolve until FML has installed its remapper.
    @Inject(method = "startGame", at = @At("HEAD"))
    private void aac$enableCarbonConfig(CallbackInfo ci) {
        CarbonRegistration.enable(Configuration.class);
    }
}
