package industries.angelic.adventuraarcanacore.mixins.early.minecraft;

import net.minecraftforge.client.GuiIngameForge;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import industries.angelic.adventuraarcanacore.gui.MenuHud;

@Mixin(value = GuiIngameForge.class, remap = false)
public abstract class MixinInventoryBars {

    // Keep Forge's row stacking and Dashboard's transformations. Only change the local height for these draws.
    @ModifyVariable(
        method = { "renderHealth", "renderFood", "renderArmor", "renderAir", "renderHealthMount" },
        at = @At("HEAD"),
        argsOnly = true,
        ordinal = 1,
        require = 5)
    private int aac$lowerBars(int height) {
        return height + MenuHud.inventoryBarOffset();
    }

    @ModifyVariable(
        method = { "renderExperience", "renderJumpBar" },
        at = @At("HEAD"),
        argsOnly = true,
        ordinal = 1,
        require = 2)
    private int aac$lowerXp(int height) {
        return height + MenuHud.inventoryXpOffset();
    }
}
