package industries.angelic.adventuraarcanacore.mixins.late.dashboard;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

import com.gtnewhorizon.gtnhlib.config.Config;

@Pseudo
@Mixin(targets = "com.gtnewhorizons.dashboard.DashboardConfig", remap = false)
public abstract class MixinHotbarConfig {

    // GTNHLib owns loading and saving. Leave the original 0-15 field usable in unpatched profiles.
    @Unique
    @Config.Name("hotbarNumberRGB")
    @Config.DefaultString("")
    @Config.Pattern("(?:#?[0-9a-fA-F]{6})?")
    @Config.LangKey("adventuraarcanacore.dashboard.hotbarRGB")
    @Config.Comment("Hotbar slot key color as #RRGGBB. Leave blank to use the original chat color.")
    private static String aac$hotbarRGB;
}
