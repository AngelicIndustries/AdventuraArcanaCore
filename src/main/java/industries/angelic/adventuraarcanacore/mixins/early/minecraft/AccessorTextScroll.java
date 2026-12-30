package industries.angelic.adventuraarcanacore.mixins.early.minecraft;

import net.minecraft.client.gui.GuiTextField;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(GuiTextField.class)
public interface AccessorTextScroll {

    @Accessor("lineScrollOffset")
    int aac$lineScrollOffset();
}
