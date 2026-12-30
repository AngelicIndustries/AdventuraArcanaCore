package industries.angelic.adventuraarcanacore.mixins.late.carbon;

import net.minecraftforge.common.config.Property;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import carbonconfiglib.gui.api.node.ConfigPath;
import carbonconfiglib.gui.api.node.INode;
import carbonconfiglib.gui.api.types.DataType;
import carbonconfiglib.gui.impl.forge.ForgeLeaf;
import industries.angelic.adventuraarcanacore.compat.config.CarbonColors;
import industries.angelic.adventuraarcanacore.compat.config.ColorFormat;

@Mixin(value = ForgeLeaf.class, remap = false)
public abstract class MixinForgeColor {

    @Shadow
    Property property;

    @Shadow
    ConfigPath path;

    @Unique
    private ColorFormat aac$color;

    // Use Carbon's editable text widget for packed integers. Forge keeps the numeric validator and save handler.
    @Inject(method = "fromType", at = @At("RETURN"), cancellable = true)
    private void aac$colorEditor(Property.Type type, CallbackInfoReturnable<DataType> cir) {
        aac$color = CarbonColors.format(property, path.toPath());
        if (aac$color != null && type == Property.Type.INTEGER) cir.setReturnValue(DataType.STRING);
    }

    @Inject(method = "asNode", at = @At("RETURN"))
    private void aac$recordColor(CallbackInfoReturnable<INode> cir) {
        CarbonColors.register(cir.getReturnValue(), aac$color);
    }
}
