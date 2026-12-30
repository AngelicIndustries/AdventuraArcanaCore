package industries.angelic.adventuraarcanacore.mixins.late.catalogue;

import java.awt.image.BufferedImage;
import java.io.IOException;

import org.apache.commons.lang3.StringUtils;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import cpw.mods.fml.common.ModContainer;
import industries.angelic.adventuraarcanacore.compat.catalogue.CatalogueImages;
import industries.angelic.adventuraarcanacore.compat.catalogue.CatalogueMetadata;

@Pseudo
@Mixin(targets = "com.cleanroommc.catalogue.client.ImageType", remap = false)
public abstract class MixinImageType {

    @Shadow
    @Final
    private String type;

    // BANNER normally re-reads mcmod.info's logo from the original mod's resource pack.
    // Intercept only the read, preserving Catalogue's size checks, texture registration and cache.
    @WrapOperation(
        method = "load",
        at = @At(
            value = "INVOKE",
            target = "Lcom/cleanroommc/catalogue/client/ImageType;readImage(Lcom/cleanroommc/catalogue/client/data/IModData;Ljava/lang/String;)Ljava/awt/image/BufferedImage;"),
        require = 1)
    private BufferedImage adventuraarcanacore$readImage(@Coerce Object imageType, @Coerce Object data, String resource,
        Operation<BufferedImage> read) throws IOException {
        if (!(data instanceof CatalogueImages.Source source)) return read.call(imageType, data, resource);
        ModContainer mod = source.adventuraarcanacore$container();
        String key = switch (type) {
            case "banner" -> "logo";
            case "icon" -> "imageIcon";
            default -> null;
        };
        String fallback = key == null ? null : CatalogueMetadata.get(mod.getModId(), key);
        if (fallback == null && "banner".equals(type) && StringUtils.isNotBlank(resource)) {
            fallback = CatalogueMetadata.get(mod.getModId(), "imageIcon");
        }
        if (StringUtils.isBlank(fallback)) return read.call(imageType, data, resource);
        if (!fallback.equals(resource)) {
            try {
                BufferedImage image = read.call(imageType, data, resource);
                // Catalogue rejects non-square icons, for example Mo' Creatures' wide banner.
                if (image != null && (!"icon".equals(type) || image.getWidth() == image.getHeight())) return image;
            } catch (Exception e) {
                // Some mods declare a logo which was omitted from the published jar.
                if (!(e instanceof IOException)) throw e;
            }
        }
        return CatalogueImages.load(mod, fallback, "icon".equals(type));
    }
}
