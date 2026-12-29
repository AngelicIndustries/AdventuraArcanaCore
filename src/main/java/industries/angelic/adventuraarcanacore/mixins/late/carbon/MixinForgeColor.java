package industries.angelic.adventuraarcanacore.mixins.late.carbon;

import net.minecraftforge.common.config.Property;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import carbonconfiglib.gui.api.node.INode;
import carbonconfiglib.gui.impl.forge.ForgeLeaf;
import industries.angelic.adventuraarcanacore.compat.config.CarbonColors;
import industries.angelic.adventuraarcanacore.compat.config.LLibrarySettings;

@Mixin(value = ForgeLeaf.class, remap = false)
public abstract class MixinForgeColor {

    @Shadow
    Property property;

    @Inject(method = "asNode", at = @At("RETURN"))
    private void aac$recordColor(CallbackInfoReturnable<INode> cir) {
        Class<?> entry = property.getConfigEntryClass();
        if (property.getValidationPattern() == CarbonColors.ARGB || LLibrarySettings.isAccent(property)
            || entry != null && entry.getName()
                .equals("industries.angelic.angellib.gui.ColorEntry"))
            CarbonColors.register(cir.getReturnValue());
    }
}
