package industries.angelic.adventuraarcanacore.mixins.early.minecraft;

import net.minecraft.client.gui.GuiScreen;

import org.lwjgl.input.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import industries.angelic.adventuraarcanacore.compat.AngelicaWheel;

@Mixin(GuiScreen.class)
public abstract class MixinAngelicaWheel implements AngelicaWheel {

    @Unique
    private boolean aac$collectWheel;
    @Unique
    private boolean aac$inputTick;
    @Unique
    private int aac$notches;

    @Inject(method = "setWorldAndResolution", at = @At("HEAD"))
    private void aac$resetInput(CallbackInfo ci) {
        aac$collectWheel = false;
        aac$notches = 0;
    }

    @Inject(method = "handleInput", at = @At("HEAD"))
    private void aac$beginInput(CallbackInfo ci) {
        aac$inputTick = true;
    }

    @Inject(method = "handleInput", at = @At("RETURN"))
    private void aac$endInput(CallbackInfo ci) {
        aac$inputTick = false;
    }

    // Only lists that polled us collect events. A popup that cancels input never reaches TAIL.
    // Angelica also calls handleMouseInput from drawScreen, but already handles those notches.
    @Inject(method = "handleMouseInput", at = @At("TAIL"))
    private void aac$wheel(CallbackInfo ci) {
        if (aac$collectWheel && aac$inputTick) aac$notches += Integer.signum(Mouse.getEventDWheel());
    }

    @Override
    public int adventuraarcanacore$takeNotches() {
        aac$collectWheel = true;
        int steps = aac$notches;
        aac$notches = 0;
        return steps;
    }
}
