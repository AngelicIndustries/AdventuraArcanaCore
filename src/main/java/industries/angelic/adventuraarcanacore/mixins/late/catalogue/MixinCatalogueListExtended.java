package industries.angelic.adventuraarcanacore.mixins.late.catalogue;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiSlot;

import org.lwjgl.input.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.WrapWithCondition;

import industries.angelic.adventuraarcanacore.compat.ScrollAxis;
import industries.angelic.adventuraarcanacore.compat.ThumbDrag;

// Both Catalogue panes replace GuiSlot.drawScreen entirely, bypassing Hodgepodge's input path.
@Pseudo
@Mixin(targets = "com.cleanroommc.catalogue.client.screen.widget.CatalogueListExtended", remap = false)
public abstract class MixinCatalogueListExtended {

    @Shadow
    private boolean scrolling;

    @Shadow
    public abstract void setClampedAmountScrolled(float amount);

    @Unique
    private final ScrollAxis aac$wheel = new ScrollAxis();

    @Shadow
    public boolean visible;

    @Shadow
    private int getScrollBarLeft() {
        throw new AssertionError();
    }

    @Shadow
    protected abstract int getScrollThumbHeight();

    @Unique
    private final ThumbDrag aac$thumb = new ThumbDrag();

    // Catalogue normally uses the previous draw's rounded mouseY for every event in this tick.
    @Inject(method = "handleMouseInput", at = @At("HEAD"), cancellable = true)
    private void aac$thumbInput(CallbackInfo ci) {
        if (!visible) {
            aac$thumb.stop();
            return;
        }
        if (aac$thumb.active()) {
            if (Mouse.getEventButton() == 0 && !Mouse.getEventButtonState()) {
                setClampedAmountScrolled(aac$thumb.position(true));
            }
            ci.cancel();
            return;
        }
        if (Mouse.getEventButton() != 0 || !Mouse.getEventButtonState()) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.currentScreen == null) return;
        int x = Mouse.getEventX() * mc.currentScreen.width / mc.displayWidth;
        int y = mc.currentScreen.height - 1 - Mouse.getEventY() * mc.currentScreen.height / mc.displayHeight;
        GuiSlot list = (GuiSlot) (Object) this;
        int left = getScrollBarLeft();
        if (x < left || x >= left + 6 || y < list.top || y >= list.bottom || list.func_148135_f() <= 0) return;
        aac$wheel.stop();
        scrolling = false;
        aac$thumb.begin(
            list.top,
            list.bottom - list.top,
            getScrollThumbHeight(),
            list.getAmountScrolled(),
            list.func_148135_f());
        ci.cancel();
    }

    // The three earlier calls are scrollbar drag updates and must stay immediate.
    @WrapWithCondition(
        method = "handleMouseInput",
        slice = @Slice(from = @At(value = "INVOKE", target = "Lorg/lwjgl/input/Mouse;getEventDWheel()I")),
        at = @At(
            value = "INVOKE",
            target = "Lcom/cleanroommc/catalogue/client/screen/widget/CatalogueListExtended;setAmountScrolled(F)V"))
    private boolean aac$wheelStep(@Coerce GuiSlot list, float target) {
        int current = list.getAmountScrolled();
        // GuiSlot exposes the floored position. Catalogue adds an integral half-row to the float position.
        int step = (int) Math.floor(target) - current;
        return scrolling || !aac$wheel.wheel(current, step, list.func_148135_f());
    }

    @Inject(method = { "drawScreen", "func_148128_a" }, at = @At("HEAD"), require = 1)
    private void aac$animate(CallbackInfo ci) {
        if (aac$thumb.active()) {
            setClampedAmountScrolled(aac$thumb.position(false));
            return;
        }
        if (!aac$wheel.isMoving()) return;
        if (scrolling) {
            aac$wheel.stop();
            return;
        }
        GuiSlot list = (GuiSlot) (Object) this;
        setClampedAmountScrolled(aac$wheel.position(list.getAmountScrolled(), list.func_148135_f()));
    }

    @Inject(method = { "setAmountScrolled", "clampAmountScrolled", "clearEntries" }, at = @At("HEAD"))
    private void aac$stopWheel(CallbackInfo ci) {
        aac$wheel.stop();
        aac$thumb.stop();
    }
}
