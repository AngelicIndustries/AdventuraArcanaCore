package industries.angelic.adventuraarcanacore.mixins.late.controlling;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;

import industries.angelic.adventuraarcanacore.compat.controls.ShortcutHint;

@Pseudo
@Mixin(targets = "com.blamejared.controlling.client.gui.SearchType", remap = false)
public abstract class MixinShortcutSearch {

    // ALL combines these predicates with the category predicate. Leave category searches alone.
    @ModifyReturnValue(method = "lambda$getPredicate$1", at = @At("RETURN"), require = 1)
    private static boolean aac$description(boolean found, String query, @Coerce Object entry) {
        return found || ShortcutHint.matches(((ShortcutHint.Entry) entry).getKeybinding(), query, null);
    }

    @ModifyReturnValue(method = "lambda$getPredicate$2", at = @At("RETURN"), require = 1)
    private static boolean aac$combination(boolean found, String query, @Coerce Object entry,
        @Local(ordinal = 1) String displayName) {
        return found || ShortcutHint.matches(((ShortcutHint.Entry) entry).getKeybinding(), query, displayName);
    }
}
