package industries.angelic.adventuraarcanacore.mixins.late.catalogue;

import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import cpw.mods.fml.common.ModContainer;
import industries.angelic.adventuraarcanacore.compat.catalogue.CatalogueImages;
import industries.angelic.adventuraarcanacore.compat.catalogue.CatalogueMetadata;
import industries.angelic.adventuraarcanacore.compat.catalogue.LicenseIcons;

// Read the final values so both Catalogue's customModInfo and the mod's own fields take precedence.
@Pseudo
@Mixin(targets = "com.cleanroommc.catalogue.client.data.ForgeModData", remap = false)
public abstract class MixinForgeModData implements CatalogueImages.Source {

    @Shadow
    @Final
    private ModContainer info;

    @Shadow
    public abstract String getItemIcon();

    @Override
    public ModContainer adventuraarcanacore$container() {
        return info;
    }

    @ModifyReturnValue(method = { "getVersion", "getInnerVersion" }, at = @At("RETURN"), require = 2)
    private String adventuraarcanacore$version(String original) {
        return CatalogueMetadata.version(info.getModId(), info.getDisplayVersion(), original);
    }

    @ModifyReturnValue(method = "getHomepage", at = @At("RETURN"), require = 1)
    private String adventuraarcanacore$website(String original) {
        return CatalogueMetadata.link(info.getModId(), "website", original);
    }

    // Catalogue 1.0.8 checks for null properties in getLicense but not getIssueTracker.
    @ModifyExpressionValue(
        method = "getIssueTracker",
        at = @At(
            value = "INVOKE",
            target = "Lcpw/mods/fml/common/ModContainer;getCustomModProperties()Ljava/util/Map;"),
        require = 1)
    private Map<String, String> adventuraarcanacore$properties(Map<String, String> properties) {
        return properties == null ? ModContainer.EMPTY_PROPERTIES : properties;
    }

    @ModifyReturnValue(method = "getIssueTracker", at = @At("RETURN"), require = 1)
    private String adventuraarcanacore$issues(String original) {
        return CatalogueMetadata.link(info.getModId(), "issues", original);
    }

    @ModifyReturnValue(method = "getLicense", at = @At("RETURN"), require = 1)
    private String adventuraarcanacore$license(String original) {
        String id = info.getModId();
        String fallback = CatalogueMetadata.get(id, "license");
        String license = StringUtils.isNotBlank(original) ? original : fallback;
        if (StringUtils.isBlank(license)) return original;
        String icon = CatalogueMetadata.get(id, "icon");
        if (icon != null && !LicenseIcons.matches(license, fallback)) icon = null;
        return LicenseIcons.decorate(license, icon);
    }

    @ModifyReturnValue(method = "getBanner", at = @At("RETURN"), require = 1)
    private String adventuraarcanacore$banner(String original) {
        return CatalogueImages.fallback(original, info, "logo");
    }

    @ModifyReturnValue(method = "getImageIcon", at = @At("RETURN"), require = 1)
    private String adventuraarcanacore$icon(String original) {
        if (StringUtils.isNotBlank(getItemIcon())) return original;
        return CatalogueImages.fallback(original, info, "imageIcon");
    }
}
