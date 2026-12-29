package industries.angelic.adventuraarcanacore.mixins.late.structurememory;

import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import industries.angelic.adventuraarcanacore.compat.ScrollAxis;

/** Use the limit computed from the filtered records, before the list lays out its click targets. */
@Pseudo
@Mixin(targets = "xsoras.structurememory.ui.MemoryScreen", remap = false)
public abstract class MixinMemoryScreen {

    @Shadow
    private int scroll;
    @Unique
    private final ScrollAxis aac$wheel = new ScrollAxis();
    @Unique
    private int aac$limit;

    @ModifyExpressionValue(
        method = { "drawScreen", "func_73863_a" },
        at = @At(value = "INVOKE", target = "Ljava/lang/Math;max(II)I", ordinal = 0),
        require = 1)
    private int aac$scrollLimit(int limit) {
        aac$limit = limit;
        return limit;
    }

    @Inject(
        method = { "drawScreen", "func_73863_a" },
        at = @At(
            value = "FIELD",
            target = "Lxsoras/structurememory/ui/MemoryScreen;scroll:I",
            opcode = Opcodes.PUTFIELD,
            shift = At.Shift.AFTER),
        require = 1)
    private void aac$animate(CallbackInfo ci) {
        scroll = Math.round(aac$wheel.position(scroll, aac$limit));
    }

    @ModifyExpressionValue(
        method = { "handleMouseInput", "func_146274_d" },
        at = @At(value = "INVOKE", target = "Lorg/lwjgl/input/Mouse;getEventDWheel()I"),
        require = 1)
    private int aac$step(int delta) {
        // The screen moves by half of a 33-pixel row per notch (integer division).
        return delta != 0 && aac$wheel.wheel(scroll, delta > 0 ? -16 : 16, aac$limit) ? 0 : delta;
    }

    @Inject(
        method = { "keyTyped", "func_73869_a", "mouseClicked", "func_73864_a", "initGui", "func_73866_w_" },
        at = @At("HEAD"),
        require = 1)
    private void aac$reset(CallbackInfo ci) {
        aac$wheel.stop();
    }
}
