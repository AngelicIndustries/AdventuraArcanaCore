package industries.angelic.adventuraarcanacore.mixins.early.minecraft;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.util.ResourceLocation;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import industries.angelic.adventuraarcanacore.gui.ButtonTextures;

@Mixin(GuiButton.class)
public abstract class MixinWaystoneEntryTexture {

    // Both plain and village rows call super.drawButton. Only replace the background binding.
    @ModifyArg(
        method = "drawButton",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/texture/TextureManager;bindTexture(Lnet/minecraft/util/ResourceLocation;)V"),
        index = 0,
        require = 1)
    private ResourceLocation aac$destination(ResourceLocation texture) {
        return getClass().getName()
            .equals("net.blay09.mods.waystones.client.gui.GuiButtonWaystone") ? ButtonTextures.destination(texture)
                : texture;
    }
}
