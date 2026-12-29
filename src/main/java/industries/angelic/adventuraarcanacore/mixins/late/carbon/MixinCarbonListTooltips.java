package industries.angelic.adventuraarcanacore.mixins.late.carbon;

import java.util.function.Consumer;

import net.minecraft.util.IChatComponent;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import carbonconfiglib.gui.base.widgets.CarbonList;

@Mixin(value = CarbonList.class, remap = false)
public abstract class MixinCarbonListTooltips {

    // Each entry's hit test scans from the first row. Carbon already identified the hovered entry during render.
    @Inject(method = "provideTooltips", at = @At("HEAD"), cancellable = true)
    private void aac$hoveredTooltip(int x, int y, Consumer<IChatComponent> tooltips, CallbackInfo ci) {
        CarbonList<?> list = (CarbonList<?>) (Object) this;
        CarbonList.ListEntry<?> row = list.getHovered();
        if (row != null) row.provideTooltips(x, y, tooltips);
        ci.cancel();
    }
}
