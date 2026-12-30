package industries.angelic.adventuraarcanacore.mixins.early.minecraft;

import net.minecraft.client.gui.inventory.GuiContainer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(GuiContainer.class)
public interface AccessorInventoryBounds {

    @Accessor("guiLeft")
    int aac$left();

    @Accessor("guiTop")
    int aac$top();

    @Accessor("ySize")
    int aac$height();
}
