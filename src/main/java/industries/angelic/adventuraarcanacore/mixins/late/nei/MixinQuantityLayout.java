package industries.angelic.adventuraarcanacore.mixins.late.nei;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import codechicken.nei.LayoutManager;
import codechicken.nei.LayoutStyleMinecraft;
import codechicken.nei.NEIClientConfig;
import codechicken.nei.NEIClientUtils;
import industries.angelic.adventuraarcanacore.compat.nei.ItemPanelLayout;

@Mixin(value = LayoutStyleMinecraft.class, remap = false)
public abstract class MixinQuantityLayout {

    @Inject(method = "layoutFooter", at = @At("RETURN"), require = 1)
    private void aac$fitQuantity(CallbackInfo ci) {
        if (!NEIClientConfig.showItemQuantityWidget()) return;
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        if (!NEIClientConfig.isSearchWidgetCentered() && LayoutManager.searchField.w
            < 12 + font.getStringWidth(NEIClientUtils.translate("inventory.search.placeholder"))) {
            ItemPanelLayout.stackSearch(
                LayoutManager.itemPanel,
                LayoutManager.searchField,
                LayoutManager.quantity,
                LayoutManager.less,
                LayoutManager.more);
        }
        String hint = NEIClientUtils.translate("itempanel.quantity.default");
        ItemPanelLayout
            .quantity(LayoutManager.quantity, LayoutManager.less, LayoutManager.more, font.getStringWidth(hint));
    }
}
