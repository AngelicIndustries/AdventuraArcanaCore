package industries.angelic.adventuraarcanacore.mixins.late.controlling;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiSlot;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import industries.angelic.adventuraarcanacore.compat.controls.ShortcutHint;

@Pseudo
@Mixin(targets = "com.blamejared.controlling.client.gui.GuiNewControls", remap = false)
public abstract class MixinShortcutTooltip extends GuiScreen implements ShortcutHint.Host {

    @Unique
    private GuiButton aac$hovered;
    @Unique
    private GuiButton aac$previous;
    @Unique
    private long aac$since;
    @Unique
    private List<String> aac$tooltip;

    @Override
    public void aac$hoverShortcut(ShortcutHint hint, String title, GuiButton button, int code) {
        aac$hovered = button;
        if (button != aac$previous) {
            aac$since = Minecraft.getSystemTime();
            aac$tooltip = null;
        } else if (aac$tooltip == null && Minecraft.getSystemTime() - aac$since >= 250) {
            aac$tooltip = hint.lines(title, button.displayString, code);
        }
    }

    @WrapOperation(
        method = { "drawScreen", "func_73863_a" },
        at = @At(
            value = "INVOKE",
            target = "Lcom/blamejared/controlling/client/gui/GuiNewKeyBindingList;drawHoveredKeyDescriptionTooltip(II)V"),
        require = 1)
    private void aac$drawShortcut(@Coerce Object list, int mouseX, int mouseY, Operation<Void> original) {
        GuiButton button = ((GuiSlot) list).func_148141_e(mouseY) ? aac$hovered : null;
        aac$previous = button;
        aac$hovered = null;
        if (button == null || aac$tooltip == null) {
            original.call(list, mouseX, mouseY);
            return;
        }
        drawHoveringText(aac$tooltip, mouseX, mouseY, fontRendererObj);
    }
}
