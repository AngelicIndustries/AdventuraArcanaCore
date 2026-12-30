package industries.angelic.adventuraarcanacore.compat.config;

import java.lang.reflect.Method;
import java.util.function.IntConsumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;

import org.apache.logging.log4j.LogManager;

/** Keep the native NEI and Carbon editors independent of one another and of AngelLib. */
public final class AngelColorPicker {

    private static final Method OPEN = findPicker();

    private AngelColorPicker() {}

    private static Method findPicker() {
        try {
            return Class.forName("industries.angelic.angellib.gui.ColorPicker")
                .getMethod("open", GuiScreen.class, int.class, boolean.class, IntConsumer.class);
        } catch (ReflectiveOperationException | LinkageError unavailable) {
            return null;
        }
    }

    public static boolean available() {
        return OPEN != null;
    }

    public static void open(int original, IntConsumer apply) {
        if (!available()) return;
        try {
            OPEN.invoke(null, Minecraft.getMinecraft().currentScreen, original, true, apply);
        } catch (ReflectiveOperationException | LinkageError error) {
            LogManager.getLogger("AdventuraArcanaCore")
                .warn("Could not open the AngelLib colour picker", error);
        }
    }
}
