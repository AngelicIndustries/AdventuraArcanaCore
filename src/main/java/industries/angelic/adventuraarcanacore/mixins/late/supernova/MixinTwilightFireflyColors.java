package industries.angelic.adventuraarcanacore.mixins.late.supernova;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import industries.angelic.adventuraarcanacore.compat.supernova.SupernovaColors;
import twilightforest.block.TFBlocks;

/** Replace Supernova's orange defaults before it reads the player's block color overrides. */
@Pseudo
@Mixin(targets = "com.mitchej123.supernova.compat.colors.TwilightForestColors", remap = false)
public abstract class MixinTwilightFireflyColors {

    @Inject(method = "register", at = @At("TAIL"), require = 1)
    private static void adventuraarcanacore$fireflies(CallbackInfo ci) {
        SupernovaColors.register(TFBlocks.firefly, -1, 10, 15, 7);
        SupernovaColors.register(TFBlocks.fireflyJar, -1, 10, 15, 7);
    }
}
