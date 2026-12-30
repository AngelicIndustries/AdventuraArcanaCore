package industries.angelic.adventuraarcanacore.mixins.late.dashboard;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = "com.gtnewhorizons.dashboard.DashboardConfig", remap = false)
public interface AccessorHotbarConfig {

    @Accessor("aac$hotbarRGB")
    static String adventuraarcanacore$getRGB() {
        throw new AssertionError();
    }

    @Accessor("aac$hotbarRGB")
    static void adventuraarcanacore$setRGB(String value) {
        throw new AssertionError();
    }

    @Accessor("hotbarNumberColor")
    static int adventuraarcanacore$getChatColor() {
        throw new AssertionError();
    }
}
