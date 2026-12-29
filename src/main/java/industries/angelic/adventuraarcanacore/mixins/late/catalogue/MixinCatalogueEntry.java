package industries.angelic.adventuraarcanacore.mixins.late.catalogue;

import java.util.Iterator;
import java.util.Map;

import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.cleanroommc.catalogue.client.ImageInfo;
import com.cleanroommc.catalogue.client.data.IModData;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import industries.angelic.adventuraarcanacore.compat.catalogue.CatalogueIcons;

@Pseudo
@Mixin(targets = "com.cleanroommc.catalogue.client.screen.CatalogueModListScreen$ModListEntry", remap = false)
public abstract class MixinCatalogueEntry {

    @Shadow
    @Final
    private IModData data;
    @Shadow
    private ItemStack icon;

    @Shadow
    private ItemStack getItemIcon() {
        throw new AssertionError();
    }

    // This can scan every creative tab and item. Only visible rows without a usable image need it.
    @WrapOperation(
        method = "<init>",
        at = @At(
            value = "INVOKE",
            target = "Lcom/cleanroommc/catalogue/client/screen/CatalogueModListScreen$ModListEntry;getItemIcon()Lnet/minecraft/item/ItemStack;"))
    private ItemStack aac$deferFallback(@Coerce Object entry, Operation<ItemStack> original) {
        return null;
    }

    // Preserve Catalogue's explicit item and creative tab choices before its last-resort registry scan.
    @WrapOperation(
        method = "getItemIcon",
        at = @At(
            value = "INVOKE",
            target = "Lcpw/mods/fml/common/registry/FMLControlledNamespacedRegistry;iterator()Ljava/util/Iterator;"))
    private Iterator<?> aac$firstItem(@Coerce Object registry, Operation<Iterator<?>> original) {
        return CatalogueIcons.firstItem(data.getModId(), () -> original.call(registry));
    }

    @Inject(method = "drawIcon", at = @At("HEAD"), cancellable = true)
    private void aac$icon(int top, int left, CallbackInfo ci) {
        String id = data.getModId();
        Map<String, ImageInfo> icons = CatalogueCacheAccessor.adventuraarcanacore$icons();
        if (!icons.containsKey(id) && !CatalogueIcons.resolve(
            data,
            icons,
            CatalogueCacheAccessor.adventuraarcanacore$banners()
                .get(id))) {
            CatalogueIcons.spinner(left + 12, top + 11);
            ci.cancel();
            return;
        }
        if (icons.get(id) == null && icon == null) icon = getItemIcon();
    }
}
