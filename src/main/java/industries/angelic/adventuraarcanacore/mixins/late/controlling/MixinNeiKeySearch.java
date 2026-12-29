package industries.angelic.adventuraarcanacore.mixins.late.controlling;

import net.minecraft.client.settings.KeyBinding;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import industries.angelic.adventuraarcanacore.compat.controls.NeiKeyLabels;

@Pseudo
@Mixin(targets = "com.blamejared.controlling.client.gui.SearchType", remap = false)
public abstract class MixinNeiKeySearch {

    @WrapOperation(
        method = "lambda$getPredicate$2",
        at = @At(value = "INVOKE", target = NeiKeyLabels.DISPLAY),
        require = 1)
    private static String aac$searchShortcut(@Coerce Object binding, Operation<String> original) {
        return NeiKeyLabels.button((KeyBinding) binding, original.call(binding));
    }
}
