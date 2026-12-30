package industries.angelic.adventuraarcanacore.mixins.late.serverutilities;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = "serverutils.client.gui.GuiSidebar$GuiButtonSidebar", remap = false)
public interface AccessorSidebarButton {

    @Accessor("x")
    int aac$x();

    @Accessor("y")
    int aac$y();

    @Accessor("x")
    void aac$x(int x);

    @Accessor("y")
    void aac$y(int y);
}
