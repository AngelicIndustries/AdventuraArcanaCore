package industries.angelic.adventuraarcanacore.mixins.early.minecraft;

import net.minecraft.client.gui.GuiSlot;

import org.spongepowered.asm.mixin.Mixin;

@Mixin(targets = "net.minecraft.client.gui.GuiSelectWorld$List")
public abstract class MixinWorldListScrollbar extends GuiSlot {

    protected MixinWorldListScrollbar() {
        super(null, 0, 0, 0, 0, 0);
    }

    // GuiSlot also uses this position to start dragging the thumb.
    @Override
    protected int getScrollBarX() {
        return Math.min(super.getScrollBarX() + 4, this.right - 6);
    }
}
