package industries.angelic.adventuraarcanacore.mixins.late.controlling;

import net.minecraft.client.settings.KeyBinding;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.blamejared.controlling.client.gui.GuiNewKeyBindingList$KeyEntry", remap = false)
public abstract class MixinKeyLabel {

    @Shadow
    @Final
    private KeyBinding keybinding;

    @Shadow
    @Final
    @Mutable
    private String keyDesc;

    @Inject(method = "<init>", at = @At("RETURN"), require = 1)
    private void aac$trimWaila(CallbackInfo ci) {
        if ("Waila".equals(keybinding.getKeyCategory()) && keyDesc.regionMatches(true, 0, "[Waila]", 0, 7)) {
            keyDesc = keyDesc.substring(7)
                .trim();
        }
    }
}
