package industries.angelic.adventuraarcanacore.mixins.early.minecraft;

import java.awt.image.BufferedImage;

import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.util.ResourceLocation;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import industries.angelic.adventuraarcanacore.gui.ButtonTextures;

@Mixin(SimpleTexture.class)
public abstract class MixinButtonTextures {

    @Shadow
    @Final
    protected ResourceLocation textureLocation;

    @WrapOperation(
        method = "loadTexture",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/texture/TextureUtil;uploadTextureImageAllocate(ILjava/awt/image/BufferedImage;ZZ)I"),
        require = 1)
    private int adventuraarcanacore$buttons(int id, BufferedImage sheet, boolean blur, boolean clamp,
        Operation<Integer> upload, IResourceManager resources) {
        if ((Object) this instanceof ButtonTextures.OriginalWidgets) return upload.call(id, sheet, blur, clamp);
        return upload.call(id, ButtonTextures.apply(textureLocation, sheet, resources), blur, clamp);
    }
}
