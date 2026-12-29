package industries.angelic.adventuraarcanacore.mixins.late.controlling;

import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.KeyBinding;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

@Pseudo
@Mixin(
    targets = { "com.blamejared.controlling.client.gui.GuiNewKeyBindingList$KeyEntry",
        "com.blamejared.controlling.client.gui.GuiVisualKeyboard$KeyButton" },
    remap = false)
public abstract class MixinActionLabel {

    // Battlegear translates key.special before registration. Keep that saved ID and change only the display lookup.
    @WrapOperation(
        method = { "<init>", "getMatchingBindings" },
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/settings/KeyBinding;getKeyDescription()Ljava/lang/String;",
            remap = true),
        require = 1)
    private String aac$actionLabel(KeyBinding binding, Operation<String> original) {
        String id = original.call(binding);
        if ("key.categories.battlegear".equals(binding.getKeyCategory())
            && ("Special".equals(id) || I18n.format("key.special")
                .equals(id))) {
            return "adventuraarcanacore.controls.battlegearSpecial";
        }
        if ("Shoulder Surfing".equals(binding.getKeyCategory()) && "Toggle perspective".equals(id)) {
            return "adventuraarcanacore.controls.shoulderView";
        }
        return id;
    }
}
