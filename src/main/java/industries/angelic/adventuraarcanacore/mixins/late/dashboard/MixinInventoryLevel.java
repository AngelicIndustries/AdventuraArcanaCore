package industries.angelic.adventuraarcanacore.mixins.late.dashboard;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import industries.angelic.adventuraarcanacore.gui.MenuHud;

@Pseudo
@Mixin(targets = "com.gtnewhorizons.dashboard.client.VanillaHudElements", remap = false)
public abstract class MixinInventoryLevel {

    // Dashboard draws the number after Forge draws the bar. Leave the editor and saved positions alone.
    @ModifyArg(
        method = "drawExperienceLevel",
        at = @At(
            value = "INVOKE",
            target = "Lcom/gtnewhorizons/dashboard/api/HudElement;getDefaultBounds(II)Lcom/gtnewhorizons/dashboard/api/HudBounds;"),
        index = 1,
        require = 0)
    private static int aac$levelHeight(int height) {
        return height + Math.max(0, MenuHud.inventoryXpOffset() - 2);
    }
}
