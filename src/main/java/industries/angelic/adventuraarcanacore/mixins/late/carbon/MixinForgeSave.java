package industries.angelic.adventuraarcanacore.mixins.late.carbon;

import java.util.Set;
import java.util.function.Predicate;

import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import carbonconfiglib.gui.impl.forge.ForgeConfig;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.EventBus;
import industries.angelic.adventuraarcanacore.compat.config.CarbonConfigs;
import industries.angelic.adventuraarcanacore.compat.config.ConfigBackup;
import industries.angelic.adventuraarcanacore.compat.config.ConfigChanges;

@Mixin(value = ForgeConfig.class, remap = false)
public abstract class MixinForgeSave {

    @Shadow
    Configuration config;

    @Unique
    private Runnable aac$pending;

    @Inject(method = "save", at = @At("HEAD"))
    private void aac$beforeSave(CallbackInfo ci) {
        aac$pending = ConfigChanges.collect(config, Property::hasChanged);
    }

    @Unique
    private boolean aac$backupRestart;

    @Redirect(
        method = "loadBackup",
        at = @At(value = "INVOKE", target = "Lnet/minecraftforge/common/config/Configuration;load()V"))
    private void aac$reload(Configuration target) throws ReflectiveOperationException {
        Set<Property> changed = ConfigBackup.reload(target);
        aac$pending = ConfigChanges.collect(target, changed::contains);
        aac$backupRestart = changed.stream()
            .anyMatch(Property::requiresMcRestart);
    }

    // Carbon checks equal values for restart and uses Scala's missing threadpool Arrays on lists.
    @Redirect(
        method = "loadBackup",
        at = @At(
            value = "INVOKE",
            target = "Lcarbonconfiglib/gui/impl/forge/ForgeConfig;scanConfigs(Ljava/util/function/Predicate;)Z"))
    private boolean aac$restoredRestart(ForgeConfig owner, Predicate<Property> check) {
        return aac$backupRestart;
    }

    // ForgeModContainer selects the file to reload by the child screen's configID.
    @ModifyArg(
        method = { "save", "loadBackup" },
        at = @At(
            value = "INVOKE",
            target = "Lcpw/mods/fml/client/event/ConfigChangedEvent$OnConfigChangedEvent;<init>(Ljava/lang/String;Ljava/lang/String;ZZ)V"),
        index = 1,
        require = 2)
    private String aac$changeId(String original) {
        return CarbonConfigs.eventId(config, original);
    }

    @ModifyArg(
        method = { "save", "loadBackup" },
        at = @At(
            value = "INVOKE",
            target = "Lcpw/mods/fml/client/event/ConfigChangedEvent$PostConfigChangedEvent;<init>(Ljava/lang/String;Ljava/lang/String;ZZ)V"),
        index = 1,
        require = 2)
    private String aac$postChangeId(String original) {
        return CarbonConfigs.eventId(config, original);
    }

    // Forge's GuiConfig uses the FML bus for both events. Keep Carbon's DENY check and post exactly once.
    @Redirect(
        method = { "save", "loadBackup" },
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraftforge/common/MinecraftForge;EVENT_BUS:Lcpw/mods/fml/common/eventhandler/EventBus;"),
        require = 4)
    private EventBus aac$changeBus() {
        Runnable pending = aac$pending;
        aac$pending = null;
        if (pending != null) pending.run();
        return FMLCommonHandler.instance()
            .bus();
    }
}
