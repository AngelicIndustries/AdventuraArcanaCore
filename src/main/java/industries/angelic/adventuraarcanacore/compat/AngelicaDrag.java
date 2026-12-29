package industries.angelic.adventuraarcanacore.compat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;

/** One active left-button drag per video settings screen, in physical window pixels. */
public interface AngelicaDrag {

    void adventuraarcanacore$move(int x, int y);

    interface Host {

        void adventuraarcanacore$grab(AngelicaDrag control);

        AngelicaDrag adventuraarcanacore$held();
    }

    static Host screen() {
        GuiScreen screen = Minecraft.getMinecraft().currentScreen;
        return screen instanceof Host ? (Host) screen : null;
    }
}
