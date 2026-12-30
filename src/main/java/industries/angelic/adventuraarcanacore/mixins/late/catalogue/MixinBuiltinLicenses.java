package industries.angelic.adventuraarcanacore.mixins.late.catalogue;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import industries.angelic.adventuraarcanacore.compat.catalogue.LicenseIcons;

@Pseudo
@Mixin(
    targets = { "com.cleanroommc.catalogue.client.data.MinecraftModData",
        "com.cleanroommc.catalogue.client.data.OptiFineModData" },
    remap = false)
public abstract class MixinBuiltinLicenses {

    @ModifyReturnValue(method = "getLicense", at = @At("RETURN"), require = 1)
    private String adventuraarcanacore$license(String license) {
        return LicenseIcons.decorate(license, null);
    }
}
