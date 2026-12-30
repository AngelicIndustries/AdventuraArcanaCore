package industries.angelic.adventuraarcanacore.mixins.late.nei;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import codechicken.nei.Button;
import codechicken.nei.CollapsibleItems;
import codechicken.nei.ItemPanel;
import codechicken.nei.LayoutManager;
import codechicken.nei.NEIClientConfig;
import industries.angelic.adventuraarcanacore.compat.nei.ItemPanelLayout;

@Mixin(value = ItemPanel.class, remap = false)
public abstract class MixinItemPanel {

    @Shadow
    protected Button toggleGroups;

    @ModifyReturnValue(method = "resizeHeader", at = @At("RETURN"), require = 1)
    private int aac$fitPages(int height) {
        if (height == 0) return height;
        ItemPanel panel = (ItemPanel) (Object) this;
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        // Reserve the final page's width even on page 1 to avoid changing the grid size as pages turn.
        int last = Math.max(1, panel.getNumPages());
        int width = font.getStringWidth(last + "/" + last);
        int available = panel.pageNext.x + panel.pageNext.w - panel.pagePrev.x;
        if (font.getStringWidth(panel.pageLabel.text) > available)
            panel.pageLabel.text = Integer.toString(panel.getPage());
        return ItemPanelLayout.header(
            panel.pagePrev,
            panel.pageNext,
            CollapsibleItems.isEmpty() ? null : toggleGroups,
            panel.pageLabel,
            width,
            height);
    }

    @ModifyReturnValue(method = "resizeFooter", at = @At("RETURN"), require = 1)
    private int aac$quantityButtonRow(int height) {
        if (height == 0 || !NEIClientConfig.showItemQuantityWidget()) return height;
        int bottom = LayoutManager.more.y;
        if (!NEIClientConfig.isSearchWidgetCentered()) bottom = Math.max(bottom, LayoutManager.searchField.y);
        return height + (bottom - LayoutManager.quantity.y);
    }
}
