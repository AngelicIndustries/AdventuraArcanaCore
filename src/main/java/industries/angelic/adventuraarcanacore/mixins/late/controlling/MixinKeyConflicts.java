package industries.angelic.adventuraarcanacore.mixins.late.controlling;

import net.minecraft.client.settings.KeyBinding;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import industries.angelic.adventuraarcanacore.compat.controls.ControlConflicts;

@Pseudo
@Mixin(targets = "com.blamejared.controlling.client.gui.GuiNewKeyBindingList$KeyEntry", remap = false)
public abstract class MixinKeyConflicts {

    @WrapOperation(
        method = { "drawEntry", "func_148279_a" },
        at = @At(value = "INVOKE", target = ControlConflicts.CHECK),
        require = 1)
    private boolean aac$checkContext(@Coerce Object binding, KeyBinding other, Operation<Boolean> original) {
        return original.call(binding, other) && ControlConflicts.show((KeyBinding) binding, other);
    }
}
