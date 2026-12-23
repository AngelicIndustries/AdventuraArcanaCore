package industries.angelic.adventuraarcanacore.mixins.early.gaiablossom;

import java.util.LinkedHashSet;
import java.util.Set;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.gtnewhorizon.gtnhmixins.LateMixin;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import cpw.mods.fml.common.discovery.ASMDataTable;
import cpw.mods.fml.common.discovery.ASMDataTable.ASMData;

@Mixin(value = ASMDataTable.class, remap = false)
public abstract class MixinGaiaLateMixins {

    // GaiaCore's loader is excluded from transformation. Filter its discovery without changing Forge's index.
    @ModifyReturnValue(method = "getAll", at = @At("RETURN"))
    private Set<ASMData> adventuraarcanacore$skipGaiaIntegrations(Set<ASMData> entries, String annotation) {
        if (!LateMixin.class.getName()
            .equals(annotation)) return entries;
        Set<ASMData> filtered = new LinkedHashSet<>(entries);
        filtered.removeIf(entry -> "henrykado.gaiablossom.asm.GaiaCore$GaiaLateMixins".equals(entry.getClassName()));
        return filtered;
    }
}
