package industries.angelic.adventuraarcanacore.mixins.late.plantmegapack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;

import org.lwjgl.input.Mouse;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import cpw.mods.fml.client.GuiScrollingList;
import industries.angelic.adventuraarcanacore.compat.PolledListInput;
import industries.angelic.adventuraarcanacore.compat.ScrollAxis;

/** PMP bypasses Forge's input loop and keeps the scroll offset in a separate, saved selection state. */
@Pseudo
@Mixin(targets = "plantmegapack.gui.PMPGuiStringList", remap = false)
public abstract class MixinPmpListWheel extends GuiScrollingList {

    @Unique
    private final ScrollAxis aac$wheel = new ScrollAxis();
    @Unique
    private int aac$step;

    private MixinPmpListWheel(Minecraft mc, int width, int height, int top, int bottom, int left, int row) {
        super(mc, width, height, top, bottom, left, row);
    }

    @Inject(method = "drawScreen", at = @At("HEAD"))
    private void aac$wheelInput(int x, int y, float ticks, CallbackInfo ci) {
        GuiScreen screen = Minecraft.getMinecraft().currentScreen;
        if (!(screen instanceof PolledListInput input)) return;
        int notches = input.adventuraarcanacore$takeWheel();
        if (Mouse.isButtonDown(0)) aac$wheel.stop();
        else if (x >= left && x < left + listWidth && y >= top && y < bottom) {
            aac$step = -notches * slotHeight * 3;
        }
    }

    // Update PMP's own offset just before it clamps it. Its click, drag and restore logic all read this field.
    @Redirect(
        method = "applyScrollLimits",
        at = @At(
            value = "FIELD",
            target = "Lplantmegapack/gui/PMPGuiStringListState;scrollDistance:F",
            opcode = Opcodes.GETFIELD,
            ordinal = 0))
    private float aac$advance(@Coerce Object state) {
        AccessorPmpListState list = (AccessorPmpListState) state;
        float current = list.aac$getScrollDistance();
        if (aac$step == 0 && !aac$wheel.isMoving()) return current;
        int max = Math.max(0, getContentHeight() - (bottom - top - 4));
        if (aac$step != 0 && !aac$wheel.wheel(current, aac$step, max)) current += aac$step;
        aac$step = 0;
        float next = aac$wheel.position(current, max);
        list.aac$setScrollDistance(next);
        return next;
    }

    @Inject(method = { "resetSelectionScroll", "useListState", "setTextArray", "actionPerformed" }, at = @At("HEAD"))
    private void aac$stop(CallbackInfo ci) {
        aac$wheel.stop();
        aac$step = 0;
    }
}
