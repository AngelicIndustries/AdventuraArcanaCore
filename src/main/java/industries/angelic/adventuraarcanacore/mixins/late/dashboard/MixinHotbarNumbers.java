package industries.angelic.adventuraarcanacore.mixins.late.dashboard;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import industries.angelic.adventuraarcanacore.compat.config.HotbarColor;

@Pseudo
@Mixin(targets = "com.gtnewhorizons.dashboard.client.HotbarNumbers", remap = false)
public abstract class MixinHotbarNumbers {

    // A cached chat prefix would override the RGB argument. Keep Dashboard's trimmed text and width cache.
    @ModifyArg(
        method = "getText",
        at = @At(
            value = "INVOKE",
            target = "Ljava/lang/StringBuilder;append(Ljava/lang/Object;)Ljava/lang/StringBuilder;"),
        index = 0)
    private static Object aac$plainKey(Object formatting) {
        return "";
    }

    @ModifyArg(
        method = "draw",
        at = @At(
            value = "INVOKE",
            target = "Lcom/gtnewhorizons/dashboard/client/PreviewDrawing;drawScaledString(Ljava/lang/String;FFFI)V"),
        index = 4)
    private static int aac$keyColor(int original) {
        return HotbarColor.current();
    }
}
