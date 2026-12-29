package industries.angelic.adventuraarcanacore.mixins.late.antiqueatlas;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.WrapWithCondition;

import industries.angelic.adventuraarcanacore.compat.ScrollAxis;

@Pseudo
@Mixin(targets = "hunternif.mc.atlas.client.gui.core.AGuiScrollbar", remap = false)
public abstract class MixinAtlasScrollbar {

    @Shadow
    protected int scrollPos;
    @Shadow
    protected boolean visible;
    @Shadow
    private boolean isDragged;

    @Shadow
    protected abstract int getViewportSize();

    @Shadow
    protected abstract int getContentSize();

    @Shadow
    private void doSetScrollPos(int position) {
        throw new AssertionError();
    }

    @Unique
    private final ScrollAxis aac$wheel = new ScrollAxis();

    // Atlas has already picked the active axis and checked visibility. Map zoom runs elsewhere.
    @WrapWithCondition(
        method = { "handleMouseInput", "func_146274_d" },
        at = @At(value = "INVOKE", target = "Lhunternif/mc/atlas/client/gui/core/AGuiScrollbar;doSetScrollPos(I)V"),
        require = 1)
    private boolean aac$step(@Coerce Object bar, int target) {
        return isDragged || !aac$wheel.wheel(scrollPos, target - scrollPos, getContentSize() - getViewportSize());
    }

    @Inject(method = { "drawScreen", "func_73863_a" }, at = @At("HEAD"), require = 1)
    private void aac$animate(CallbackInfo ci) {
        if (!aac$wheel.isMoving()) return;
        int max = getContentSize() - getViewportSize();
        if (isDragged || !visible || max <= 0) aac$wheel.stop();
        else doSetScrollPos(Math.round(aac$wheel.position(scrollPos, max)));
    }

    @Inject(method = { "setScrollRatio", "setScrollPos", "setUsesWheel" }, at = @At("HEAD"))
    private void aac$reset(CallbackInfo ci) {
        aac$wheel.stop();
    }
}
