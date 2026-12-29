package industries.angelic.adventuraarcanacore.mixins.late.carbon;

import net.minecraft.client.gui.GuiScreen;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import carbonconfiglib.gui.base.screen.BaseCarbonScreen;
import carbonconfiglib.gui.screens.BackupSelectionScreen;

@Mixin(value = BackupSelectionScreen.class, remap = false)
public abstract class MixinCarbonBackupReturn {

    // The selector replaced its parent on open. Pushing the parent would keep drawing the selector underneath.
    @Redirect(
        method = "onClose",
        at = @At(
            value = "INVOKE",
            target = "Lcarbonconfiglib/gui/screens/BackupSelectionScreen;pushScreen(Lnet/minecraft/client/gui/GuiScreen;)V"))
    private void aac$returnToParent(BackupSelectionScreen selector, GuiScreen parent) {
        BaseCarbonScreen.setExternalScreen(parent);
    }
}
