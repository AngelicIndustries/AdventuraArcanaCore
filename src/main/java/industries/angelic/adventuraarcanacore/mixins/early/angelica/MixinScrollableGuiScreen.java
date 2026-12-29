package industries.angelic.adventuraarcanacore.mixins.early.angelica;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.gtnewhorizons.angelica.client.gui.ScrollableGuiScreen;
import com.gtnewhorizons.angelica.compat.mojang.Element;

import industries.angelic.adventuraarcanacore.compat.AngelicaWheel;

@Mixin(value = ScrollableGuiScreen.class, remap = false)
public abstract class MixinScrollableGuiScreen {

    @Shadow
    public abstract List<? extends Element> children();

    @Inject(method = "handleMouseScroll", at = @At("HEAD"))
    private void aac$scroll(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        int steps = AngelicaWheel.take();
        for (int i = 0; i < Math.abs(steps); i++) {
            for (Element child : children()) child.mouseScrolled(mouseX, mouseY, Integer.signum(steps));
        }
    }
}
