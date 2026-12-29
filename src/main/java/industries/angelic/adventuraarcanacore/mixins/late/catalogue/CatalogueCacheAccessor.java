package industries.angelic.adventuraarcanacore.mixins.late.catalogue;

import java.util.Map;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import com.cleanroommc.catalogue.client.ImageInfo;
import com.cleanroommc.catalogue.client.screen.CatalogueModListScreen;

@Mixin(value = CatalogueModListScreen.class, remap = false)
public interface CatalogueCacheAccessor {

    @Accessor("IMAGE_ICON_CACHE")
    static Map<String, ImageInfo> adventuraarcanacore$icons() {
        throw new AssertionError();
    }

    @Accessor("BANNER_CACHE")
    static Map<String, ImageInfo> adventuraarcanacore$banners() {
        throw new AssertionError();
    }
}
