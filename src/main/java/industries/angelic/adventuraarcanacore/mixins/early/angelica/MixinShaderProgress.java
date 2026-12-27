package industries.angelic.adventuraarcanacore.mixins.early.angelica;

import java.util.Map;
import java.util.Set;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import industries.angelic.adventuraarcanacore.compat.loading.WorldProgress;
import industries.angelic.adventuraarcanacore.compat.loading.WorldProgress.Stage;

@Pseudo
@Mixin(targets = "net.coderbot.iris.pipeline.DeferredWorldRenderingPipeline", remap = false)
public abstract class MixinShaderProgress {

    @Inject(
        method = "<init>",
        at = @At(
            value = "INVOKE",
            target = "Ljava/util/Objects;requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;",
            ordinal = 0),
        require = 0)
    private void adventuraarcanacore$shaders(CallbackInfo ci) {
        WorldProgress.task(Stage.CLIENT, "Angelica", "Preparing shaders", 0);
    }

    // The first batch joined by the 2.2.x pipeline is the attribute transform map.
    @WrapOperation(
        method = "<init>",
        at = @At(value = "INVOKE", target = "Ljava/util/Map;entrySet()Ljava/util/Set;", ordinal = 0),
        require = 0)
    private Set<?> adventuraarcanacore$batch(Map<?, ?> jobs, Operation<Set<?>> original) {
        WorldProgress.transforms(jobs);
        return original.call(jobs);
    }

    @Inject(method = "<init>", at = @At("RETURN"), require = 0)
    private void adventuraarcanacore$draw(CallbackInfo ci) {
        WorldProgress.task(Stage.CLIENT, "Angelica", "Preparing the first frame", 0);
    }
}
