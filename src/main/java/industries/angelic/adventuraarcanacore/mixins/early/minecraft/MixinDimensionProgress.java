package industries.angelic.adventuraarcanacore.mixins.early.minecraft;

import net.minecraft.server.integrated.IntegratedServer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import industries.angelic.adventuraarcanacore.compat.loading.WorldProgress;
import industries.angelic.adventuraarcanacore.compat.loading.WorldProgress.Stage;

@Mixin(IntegratedServer.class)
public abstract class MixinDimensionProgress {

    @ModifyExpressionValue(
        method = "loadAllWorlds",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraftforge/common/DimensionManager;getStaticDimensionIDs()[Ljava/lang/Integer;",
            remap = false),
        require = 1)
    private Integer[] adventuraarcanacore$dimensions(Integer[] ids) {
        WorldProgress.task(Stage.START, "Forge", "Opening dimensions", ids.length);
        return ids;
    }

    @Inject(
        method = "loadAllWorlds",
        at = @At(
            value = "INVOKE",
            target = "Lcpw/mods/fml/common/eventhandler/EventBus;post(Lcpw/mods/fml/common/eventhandler/Event;)Z",
            remap = false,
            shift = At.Shift.AFTER),
        require = 1)
    private void adventuraarcanacore$opened(CallbackInfo ci) {
        WorldProgress.advance(Stage.START);
    }
}
