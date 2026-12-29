package industries.angelic.adventuraarcanacore.mixins.early.angelica;

import net.minecraft.client.gui.GuiScreen;

import org.lwjgl.input.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.gtnewhorizons.angelica.client.gui.ScrollableGuiScreen;

import industries.angelic.adventuraarcanacore.compat.AngelicaDrag;

@Mixin(value = ScrollableGuiScreen.class, remap = false)
public abstract class MixinAngelicaDrag extends GuiScreen implements AngelicaDrag.Host {

    @Unique
    private AngelicaDrag aac$held;

    @Override
    public void adventuraarcanacore$grab(AngelicaDrag control) {
        aac$held = control;
    }

    @Override
    public AngelicaDrag adventuraarcanacore$held() {
        return aac$held;
    }

    // Reese renders its frame immediately after polling input. Update the control before any rows draw.
    @Inject(method = "handleMouseScroll", at = @At("RETURN"))
    private void aac$followPointer(CallbackInfo ci) {
        if (aac$held == null) return;
        if (Mouse.isButtonDown(0)) aac$held.adventuraarcanacore$move(Mouse.getX(), Mouse.getY());
        else aac$held = null;
    }

    // The frame's release handler only visits hovered children. A drag can end anywhere.
    @Override
    protected void mouseMovedOrUp(int x, int y, int button) {
        if (button == 0 && aac$held != null) {
            AngelicaDrag held = aac$held;
            aac$held = null;
            held.adventuraarcanacore$move(Mouse.getEventX(), Mouse.getEventY());
        }
        super.mouseMovedOrUp(x, y, button);
    }

    @Override
    public void onGuiClosed() {
        aac$held = null;
        super.onGuiClosed();
    }
}
