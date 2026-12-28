package industries.angelic.adventuraarcanacore.mixins.late.custommainmenu;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import cpw.mods.fml.common.FMLCommonHandler;
import industries.angelic.adventuraarcanacore.compat.custommainmenu.InfoIcon;
import lumien.custommainmenu.configuration.elements.Button;
import lumien.custommainmenu.gui.GuiCustomButton;

@Mixin(value = GuiCustomButton.class, remap = false)
public abstract class MixinInfoButton {

    @Shadow
    @Final
    public Button b;

    @Inject(method = "drawCenteredString", at = @At("HEAD"), cancellable = true, require = 1)
    private void adventuraarcanacore$icon(FontRenderer font, String text, int x, int y, int color, boolean shadow,
        CallbackInfo ci) {
        if (!"aacInfo".equals(b.name)) return;
        // CMM passes the horizontal center and the top of the eight-pixel text line.
        InfoIcon.draw(x, y + 4);
        ci.cancel();
    }

    @WrapOperation(
        method = "drawTooltip",
        at = @At(
            value = "INVOKE",
            target = "Llumien/custommainmenu/gui/GuiCustomButton;drawHoveringText(Lnet/minecraft/client/Minecraft;Ljava/util/List;IILnet/minecraft/client/gui/FontRenderer;)V"),
        require = 1)
    private void adventuraarcanacore$branding(GuiCustomButton button, Minecraft mc, List<String> footer, int x, int y,
        FontRenderer font, Operation<Void> original) {
        if (!"aacInfo".equals(b.name)) {
            original.call(button, mc, footer, x, y, font);
            return;
        }
        List<String> lines = new ArrayList<>();
        for (String line : FMLCommonHandler.instance()
            .getBrandings(true)) {
            if (line != null && !line.isEmpty()) lines.add(line);
        }
        lines.addAll(footer);
        // CMM 1.15 clamps against the button height on bottom overflow. Anchor beside the button instead.
        // Its text starts at (x + 12, y - 12) and has a four-pixel border.
        int left = button.xPosition + button.width + 8;
        int bottom = button.yPosition + button.height - 4;
        original.call(button, mc, lines, left - 12, bottom - lines.size() * 10 + 12, font);
    }
}
