package industries.angelic.adventuraarcanacore.mixins.late.carbon;

import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import carbonconfiglib.gui.screens.ConfigListScreen;

@Mixin(value = ConfigListScreen.ConfigEntry.class, remap = false)
public abstract class MixinConfigFileIcon {

    // The first visible file can inherit the black top shadow's tint. Keep Carbon's scissor intact.
    @Inject(method = "render", at = @At("HEAD"))
    private void aac$clearIconTint(CallbackInfo ci) {
        GL11.glColor4f(1, 1, 1, 1);
    }
}
