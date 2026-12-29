package industries.angelic.adventuraarcanacore.mixins.late.plantmegapack;

import net.minecraft.client.gui.GuiScreen;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "plantmegapack.gui.PMPGuiConfigDecorators", remap = false)
public abstract class MixinPmpDecoratorDetails extends GuiScreen {

    @Inject(
        method = { "drawScreen", "func_73863_a" },
        at = @At(value = "INVOKE", target = "Lplantmegapack/gui/PMPGuiStringList;drawScreen(IIF)V"),
        require = 1)
    private void aac$shadeDetails(CallbackInfo ci) {
        int left = width / 2 + 2;
        drawRect(left - 2, 36, left + 156, 82, 0x88000000);
    }

    @ModifyConstant(method = "drawDecoratorInfo", constant = @Constant(intValue = 0x606060))
    private int aac$label(int original) {
        return 0xE0E0E0;
    }

    @ModifyConstant(method = "drawDecoratorInfo", constant = @Constant(intValue = 0x80C080))
    private int aac$value(int original) {
        return 0xB4E89E;
    }
}
