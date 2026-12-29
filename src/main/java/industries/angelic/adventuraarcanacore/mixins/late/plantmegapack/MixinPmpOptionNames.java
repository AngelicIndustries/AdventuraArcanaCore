package industries.angelic.adventuraarcanacore.mixins.late.plantmegapack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

/** PMP 4.33 still reads two older names. Accept the names its own writer uses as well. */
@Pseudo
@Mixin(targets = "plantmegapack.bin.PMPSettings", remap = false)
public abstract class MixinPmpOptionNames {

    @ModifyExpressionValue(
        method = "loadOptions",
        at = @At(value = "INVOKE", target = "Ljava/lang/String;split(Ljava/lang/String;)[Ljava/lang/String;"))
    private String[] aac$readSavedKeys(String[] parts) {
        if (parts.length < 2) return parts;
        if ("worldgenSkyRate".equals(parts[0])) parts[0] = "worldgenRateSky";
        if ("salveHealthHeartsHealed".equals(parts[0])) parts[0] = "salveHealthDuration";
        return parts;
    }
}
