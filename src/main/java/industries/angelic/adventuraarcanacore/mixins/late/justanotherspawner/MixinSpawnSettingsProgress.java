package industries.angelic.adventuraarcanacore.mixins.late.justanotherspawner;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import industries.angelic.adventuraarcanacore.compat.loading.WorldProgress;

@Pseudo
@Mixin(targets = "jas.spawner.modern.world.WorldSettings", remap = false)
public abstract class MixinSpawnSettingsProgress {

    @Inject(method = "loadWorldSettings", at = @At("HEAD"), require = 0)
    private void adventuraarcanacore$load(CallbackInfo ci) {
        WorldProgress.serverTask("Just Another Spawner", "Loading spawn rules");
    }

    @Inject(
        method = "loadWorldSettings",
        at = @At(
            value = "INVOKE",
            target = "Ljas/spawner/modern/spawner/creature/entry/BiomeSpawnListRegistry;loadFromConfig(Ljava/io/File;Ljas/common/global/ImportedSpawnList;)V"),
        require = 0)
    private void adventuraarcanacore$biomes(CallbackInfo ci) {
        WorldProgress.serverTask("Just Another Spawner", "Loading biome spawn lists");
    }

    @Inject(method = "saveWorldSettings", at = @At("HEAD"), require = 0)
    private void adventuraarcanacore$save(CallbackInfo ci) {
        WorldProgress.serverTask("Just Another Spawner", "Saving spawn settings");
    }

    @Inject(method = { "loadWorldSettings", "saveWorldSettings" }, at = @At("RETURN"), require = 0)
    private void adventuraarcanacore$done(CallbackInfo ci) {
        WorldProgress.serverTask("Forge", "Starting server mods");
    }
}
