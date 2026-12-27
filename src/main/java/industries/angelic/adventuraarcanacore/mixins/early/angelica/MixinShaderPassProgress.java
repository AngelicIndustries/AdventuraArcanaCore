package industries.angelic.adventuraarcanacore.mixins.early.angelica;

import net.coderbot.iris.gbuffer_overrides.matching.InputAvailability;
import net.coderbot.iris.gbuffer_overrides.matching.RenderCondition;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import industries.angelic.adventuraarcanacore.compat.loading.WorldProgress;
import industries.angelic.adventuraarcanacore.compat.loading.WorldProgress.Stage;

@Pseudo
@Mixin(targets = "net.coderbot.iris.gbuffer_overrides.matching.ProgramTable", remap = false)
public abstract class MixinShaderPassProgress {

    @Inject(
        method = "<init>",
        at = @At(
            value = "INVOKE",
            target = "Lnet/coderbot/iris/gbuffer_overrides/matching/RenderCondition;values()[Lnet/coderbot/iris/gbuffer_overrides/matching/RenderCondition;"),
        require = 0)
    private void adventuraarcanacore$begin(CallbackInfo ci) {
        if (WorldProgress.active()) WorldProgress.task(
            Stage.CLIENT,
            "Angelica",
            "Mapping shader passes",
            RenderCondition.values().length * InputAvailability.NUM_VALUES);
    }

    @Inject(
        method = "<init>",
        at = @At(value = "INVOKE", target = "Ljava/util/List;add(Ljava/lang/Object;)Z", shift = At.Shift.AFTER),
        require = 0)
    private void adventuraarcanacore$pass(CallbackInfo ci) {
        WorldProgress.advance(Stage.CLIENT);
    }

    @Inject(method = "<init>", at = @At("RETURN"), require = 0)
    private void adventuraarcanacore$finish(CallbackInfo ci) {
        WorldProgress.task(Stage.CLIENT, "Angelica", "Building shader programs", 0);
    }
}
