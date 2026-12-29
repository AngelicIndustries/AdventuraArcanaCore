package industries.angelic.adventuraarcanacore.mixins.late.controlling;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiControls;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.settings.KeyBinding;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import industries.angelic.adventuraarcanacore.compat.controls.ShortcutHint;
import industries.angelic.adventuraarcanacore.compat.controls.ShortcutInfo;

@Pseudo
@Mixin(targets = "com.blamejared.controlling.client.gui.GuiNewKeyBindingList$KeyEntry", remap = false)
public abstract class MixinShortcutMarker implements ShortcutHint.Entry {

    @Shadow
    @Final
    private KeyBinding keybinding;
    @Shadow
    @Final
    private String keyDesc;
    @Shadow
    @Final
    private GuiButton btnChangeKeyBinding;

    @Unique
    private int aac$labelWidth;

    // Decorate only the rendered label. Reserve the whole token before Controlling trims long names.
    @WrapOperation(
        method = "drawKeyDescription",
        at = @At(
            value = "INVOKE",
            target = "Lcom/blamejared/controlling/client/gui/GuiNewKeyBindingList$KeyEntry;trimWithEllipsis(Ljava/lang/String;I)Ljava/lang/String;"),
        require = 1)
    private String aac$infoIcon(@Coerce Object row, String label, int width, Operation<String> original) {
        if (ShortcutHint.forBinding(keybinding) == null) return original.call(row, label, width);
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        String suffix = ShortcutInfo.suffix(font);
        int available = width - font.getStringWidth(suffix);
        if (available <= 0) return original.call(row, label, width);
        String display = original.call(row, label, available) + suffix;
        aac$labelWidth = font.getStringWidth(display);
        return display;
    }

    // Leave Controlling's disabled-modifiers warning alone.
    @ModifyExpressionValue(
        method = { "drawEntry", "func_148279_a" },
        at = @At(
            value = "INVOKE",
            target = "Lcom/blamejared/controlling/keybinding/ComboKeyBinding;controlling$areModifiersDisabled()Z"),
        require = 1)
    private boolean aac$markShortcut(boolean disabled, int index, int x, int y, int width, int height,
        Tessellator tessellator, int mouseX, int mouseY, boolean hovered) {
        if (disabled) return true;
        ShortcutHint hint = ShortcutHint.forBinding(keybinding);
        if (hint == null) return false;
        Minecraft mc = Minecraft.getMinecraft();
        GuiButton button = btnChangeKeyBinding;
        int left = button.xPosition - 10 - aac$labelWidth;
        boolean over = mouseX >= left && mouseX < button.xPosition + button.width
            && mouseY >= y
            && mouseY < y + button.height;
        if (over && mc.currentScreen instanceof ShortcutHint.Host host
            && ((GuiControls) mc.currentScreen).buttonId == null)
            host.aac$hoverShortcut(hint, keyDesc, button, keybinding.getKeyCode());
        return false;
    }
}
