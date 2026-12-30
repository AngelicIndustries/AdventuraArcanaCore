package industries.angelic.adventuraarcanacore.mixins.late.carbon;

import net.minecraftforge.common.config.Property;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import carbonconfiglib.gui.api.node.ConfigPath;
import carbonconfiglib.gui.api.types.DataType;
import carbonconfiglib.gui.impl.forge.ForgeLeaf;
import industries.angelic.adventuraarcanacore.compat.config.SlotGrid;
import industries.angelic.adventuraarcanacore.compat.config.SlotGridElement;

@Mixin(value = ForgeLeaf.class, remap = false)
public abstract class MixinSlotGrid {

    @Shadow
    Property property;
    @Shadow
    ConfigPath path;

    @Inject(method = "fromType", at = @At("RETURN"), cancellable = true)
    private void aac$slotGrid(Property.Type type, CallbackInfoReturnable<DataType> cir) {
        if (type != Property.Type.INTEGER || property.isList()) return;
        SlotGrid grid = SlotGrid.forPath(path.toPath());
        if (grid != null)
            cir.setReturnValue(new DataType(property.getDefault(), node -> new SlotGridElement(node, grid)));
    }
}
