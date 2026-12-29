package industries.angelic.adventuraarcanacore.mixins.early.carbon;

import java.util.List;

import net.minecraftforge.common.config.Configuration;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.google.common.collect.BiMap;

import carbonconfiglib.impl.internal.EventHandler;
import cpw.mods.fml.client.IModGuiFactory;
import cpw.mods.fml.common.ModContainer;
import industries.angelic.adventuraarcanacore.compat.config.CarbonConfigs;
import industries.angelic.adventuraarcanacore.compat.config.OriginalSettings;
import industries.angelic.adventuraarcanacore.core.PatchSwitches;
import industries.angelic.adventuraarcanacore.core.rfb.CarbonRegistration;
import speiger.src.collections.objects.maps.interfaces.Object2ObjectMap;

@Mixin(value = EventHandler.class, remap = false)
public abstract class MixinEventHandler {

    @Shadow
    Object2ObjectMap<ModContainer, List<Configuration>> forgeConfigs;

    // Carbon finishes resolving unowned files after FML's load-complete events.
    @Inject(
        method = "registerConfigs",
        at = @At(
            value = "FIELD",
            target = "Lcarbonconfiglib/impl/internal/EventHandler;loaded:Z",
            opcode = Opcodes.PUTFIELD))
    private void aac$prepareConfigs(BiMap<ModContainer, IModGuiFactory> factories, CallbackInfo ci) {
        if (PatchSwitches.enabled("carbonOriginalSettings") || PatchSwitches.enabled("carbonTools"))
            OriginalSettings.remember(factories);
        boolean fixFiles = PatchSwitches.enabled("carbonFiles");
        if (fixFiles) CarbonRegistration.finish();
        CarbonConfigs.register(forgeConfigs, fixFiles);
    }
}
