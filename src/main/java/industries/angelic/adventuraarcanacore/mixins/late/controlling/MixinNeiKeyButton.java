package industries.angelic.adventuraarcanacore.mixins.late.controlling;

import net.minecraft.client.settings.KeyBinding;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import industries.angelic.adventuraarcanacore.compat.controls.NeiKeyLabels;

@Pseudo
@Mixin(targets = "com.blamejared.controlling.client.gui.GuiNewKeyBindingList$KeyEntry", remap = false)
public abstract class MixinNeiKeyButton {

    @Shadow
    @Final
    private KeyBinding keybinding;

    @ModifyExpressionValue(
        method = "<init>",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/resources/I18n;format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;",
            ordinal = 0,
            remap = true),
        require = 1)
    private String aac$action(String label) {
        return NeiKeyLabels.action(keybinding.getKeyDescription(), label);
    }

    @ModifyExpressionValue(
        method = { "drawEntry", "func_148279_a" },
        at = @At(value = "INVOKE", target = NeiKeyLabels.DISPLAY),
        require = 1)
    private String aac$shortcut(String button) {
        return NeiKeyLabels.button(keybinding, button);
    }
}
