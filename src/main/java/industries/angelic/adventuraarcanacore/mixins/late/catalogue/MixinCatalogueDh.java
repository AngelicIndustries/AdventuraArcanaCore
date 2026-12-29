package industries.angelic.adventuraarcanacore.mixins.late.catalogue;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.seibel.distanthorizons.common.wrappers.gui.GetConfigScreen;

@Pseudo
@Mixin(targets = "com.cleanroommc.catalogue.client.data.ForgeModData", remap = false)
public abstract class MixinCatalogueDh {

    @Shadow
    public abstract String getModId();

    @ModifyReturnValue(method = "hasConfig", at = @At("RETURN"), require = 1)
    private boolean aac$hasDhSettings(boolean original) {
        return original || "distanthorizons".equals(getModId());
    }

    @Inject(method = "openConfigScreen", at = @At("HEAD"), cancellable = true, require = 1)
    private void aac$openDhSettings(Minecraft minecraft, GuiScreen parent, CallbackInfo ci) {
        if (!"distanthorizons".equals(getModId())) return;
        minecraft.displayGuiScreen(GetConfigScreen.getScreen(parent));
        ci.cancel();
    }
}
