package industries.angelic.adventuraarcanacore.mixins.early.minecraft;

import net.minecraft.client.gui.inventory.GuiContainerCreative;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

import cpw.mods.fml.common.Loader;
import industries.angelic.adventuraarcanacore.compat.nei.CreativeSearchKey;

@Mixin(GuiContainerCreative.class)
public abstract class MixinCreativeSearchKey {

    // Fall through to GuiContainer so NEI handles the event once, in its usual order.
    @ModifyExpressionValue(
        method = "keyTyped",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/settings/GameSettings;isKeyDown(Lnet/minecraft/client/settings/KeyBinding;)Z"),
        require = 1)
    private boolean aac$openCreativeSearch(boolean pressed, char typedChar, int keyCode) {
        return pressed && !(Loader.isModLoaded("NotEnoughItems")
            && CreativeSearchKey.hasTarget((GuiContainerCreative) (Object) this, keyCode));
    }
}
