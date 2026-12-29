package industries.angelic.adventuraarcanacore.mixins.late.carbon;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

import carbonconfiglib.gui.base.screen.BaseCarbonScreen;

@Mixin(value = BaseCarbonScreen.class, remap = false)
public abstract class MixinCarbonWheel {

    // lwjgl3ify already counts wheel steps. Dividing by 120 makes Carbon discard normal input.
    @ModifyConstant(method = { "drawScreen", "func_73863_a" }, constant = @Constant(doubleValue = 120.0), require = 1)
    private double aac$wheelUnit(double unit) {
        return 1.0;
    }
}
