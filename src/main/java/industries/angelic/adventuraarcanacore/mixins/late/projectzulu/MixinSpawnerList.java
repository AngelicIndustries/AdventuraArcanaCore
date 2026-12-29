package industries.angelic.adventuraarcanacore.mixins.late.projectzulu;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import industries.angelic.adventuraarcanacore.compat.PolledListInput;
import industries.angelic.adventuraarcanacore.compat.ScrollAxis;

/** A local copy of the Forge scrolling list, with its own wheel loop. */
@Pseudo
@Mixin(targets = "com.stek101.projectzulu.common.dungeon.GuiScrollingList", remap = false)
public abstract class MixinSpawnerList {

    @Shadow
    @Final
    protected int top, bottom, slotHeight;
    @Shadow
    private float scrollDistance;
    @Shadow
    private float initialMouseClickY;

    @Shadow
    protected abstract int getContentHeight();

    @Unique
    private final ScrollAxis aac$wheel = new ScrollAxis();

    @ModifyExpressionValue(
        method = "drawScreen",
        at = @At(value = "INVOKE", target = "Lorg/lwjgl/input/Mouse;getEventDWheel()I"))
    private int aac$wheelStep(int delta) {
        return aac$step(Integer.signum(delta)) ? 0 : delta;
    }

    @Unique
    private boolean aac$step(int notches) {
        if (notches == 0) return false;
        int limit = getContentHeight() - (bottom - top - 4);
        return aac$wheel.wheel(scrollDistance, -notches * (slotHeight / 2), limit);
    }

    @Inject(method = "drawScreen", at = @At("HEAD"))
    private void aac$animate(CallbackInfo ci) {
        if (initialMouseClickY >= 0) {
            aac$wheel.stop();
            return;
        }
        GuiScreen screen = Minecraft.getMinecraft().currentScreen;
        if (screen instanceof PolledListInput) aac$step(((PolledListInput) screen).adventuraarcanacore$takeWheel());
        if (aac$wheel.isMoving())
            scrollDistance = aac$wheel.position(scrollDistance, getContentHeight() - (bottom - top - 4));
    }

    @Inject(method = "actionPerformed", at = @At("HEAD"))
    private void aac$stop(CallbackInfo ci) {
        aac$wheel.stop();
    }
}
