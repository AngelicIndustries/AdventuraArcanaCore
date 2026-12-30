package industries.angelic.adventuraarcanacore.mixins.late.carbon;

import net.minecraft.client.gui.GuiScreen;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import carbonconfiglib.gui.screens.ConfigScreen;
import industries.angelic.adventuraarcanacore.compat.config.CarbonColumns;

@Mixin(value = ConfigScreen.class, remap = false)
public abstract class MixinCarbonColumns extends GuiScreen {

    @Shadow
    protected abstract int countFilledList();

    @Shadow
    protected abstract void recalculateNode();

    @Unique
    private boolean aac$compact;

    // Use Carbon's own two-column navigation without changing its saved layer preference.
    @ModifyExpressionValue(
        method = { "pushNode", "recalculateNode" },
        at = @At(
            value = "INVOKE",
            target = "Lcarbonconfiglib/gui/base/widgets/CarbonCheckBox$CheckBoxState;getValue()Z"),
        require = 2)
    private boolean aac$fitLayers(boolean three) {
        return three && !aac$compact;
    }

    @Inject(method = "recalculateNode", at = @At("HEAD"))
    private void aac$measure(CallbackInfo ci) {
        aac$compact = CarbonColumns.compact(width);
    }

    // A resize calls initGui directly. Rebuild the visible lists when crossing the breakpoint.
    @Inject(method = { "initGui", "func_73866_w_" }, at = @At("HEAD"), cancellable = true, require = 1)
    private void aac$resize(CallbackInfo ci) {
        if (aac$compact != CarbonColumns.compact(width)) {
            recalculateNode();
            ci.cancel();
        }
    }

    @ModifyReturnValue(method = "totalWidth", at = @At("RETURN"))
    private float aac$balanceColumns(float original) {
        return CarbonColumns.labelFraction(width, countFilledList(), original);
    }
}
