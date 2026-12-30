package industries.angelic.adventuraarcanacore.mixins.late.nei;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.inventory.GuiContainer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import codechicken.nei.BookmarkContainerInfo;
import codechicken.nei.BookmarkPanel;
import codechicken.nei.LayoutManager;
import codechicken.nei.bookmark.BookmarkStorage;
import industries.angelic.adventuraarcanacore.compat.nei.ItemPanelLayout;

@Mixin(value = BookmarkPanel.class, remap = false)
public abstract class MixinBookmarkPanel {

    @Shadow
    protected BookmarkStorage storage;

    @Shadow
    protected abstract String getNamespaceLabelText(boolean shortFormat);

    @ModifyReturnValue(method = "resizeHeader", at = @At("RETURN"), require = 1)
    private int aac$bookmarkPages(int height) {
        if (height == 0 || storage.isEmpty()) return height;
        BookmarkPanel panel = (BookmarkPanel) (Object) this;
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        String text = panel.pageLabel.text;
        int width = font.getStringWidth(text) - font.getStringWidth(Integer.toString(panel.getPage()))
            + font.getStringWidth(Integer.toString(panel.getNumPages()));
        if (font.getStringWidth(text) > panel.pageNext.x + panel.pageNext.w - panel.pagePrev.x)
            panel.pageLabel.text = Integer.toString(panel.getPage());
        return ItemPanelLayout.header(panel.pagePrev, panel.pageNext, null, panel.pageLabel, width, height);
    }

    @ModifyReturnValue(method = "resizeFooter", at = @At("RETURN"), require = 1)
    private int aac$bookmarkLists(int height, GuiContainer gui) {
        if (storage.isEmpty()) return height;
        BookmarkPanel panel = (BookmarkPanel) (Object) this;
        boolean pull = !panel.getGrid()
            .isEmpty() && BookmarkContainerInfo.getBookmarkContainerHandler(gui) != null;
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        String full = getNamespaceLabelText(false);
        String shortLabel = getNamespaceLabelText(true);
        int fullWidth = font.getStringWidth(full);
        boolean compact = fullWidth + 28 > panel.w;
        panel.namespaceLabel.text = compact ? shortLabel : full;
        return ItemPanelLayout.bookmarkFooter(
            panel,
            LayoutManager.bookmarksButton,
            panel.namespacePrev,
            panel.namespaceNext,
            panel.namespaceLabel,
            pull ? panel.pullBookmarkedItems : null,
            compact ? font.getStringWidth(shortLabel) : fullWidth,
            height);
    }
}
