package industries.angelic.adventuraarcanacore.compat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;

/** Input already dispatched by GuiScreen before Angelica's render loop polls Mouse.next(). */
public interface AngelicaWheel {

    int adventuraarcanacore$takeNotches();

    static int take() {
        GuiScreen screen = Minecraft.getMinecraft().currentScreen;
        return screen instanceof AngelicaWheel ? ((AngelicaWheel) screen).adventuraarcanacore$takeNotches() : 0;
    }
}
