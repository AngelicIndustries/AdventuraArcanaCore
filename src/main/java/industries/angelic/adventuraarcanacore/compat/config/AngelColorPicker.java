package industries.angelic.adventuraarcanacore.compat.config;

import java.lang.reflect.Method;
import java.util.function.IntConsumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;

import org.apache.logging.log4j.LogManager;

/** Keep the native NEI and Carbon editors independent of one another and of AngelLib. */
public final class AngelColorPicker {

    private static final Method OPEN = findPicker(false);
    private static final Method RGB = findPicker(true);

    private AngelColorPicker() {}

    private static Method findPicker(boolean rgb) {
        try {
            Class<?> picker = Class.forName("industries.angelic.angellib.gui.ColorPicker");
            if (rgb) return picker.getMethod("openRgb", GuiScreen.class, int.class, IntConsumer.class);
            return picker.getMethod("open", GuiScreen.class, int.class, boolean.class, IntConsumer.class);
        } catch (ReflectiveOperationException | LinkageError unavailable) {
            return null;
        }
    }

    public static boolean available() {
        return OPEN != null;
    }

    public static void open(int original, IntConsumer apply) {
        open(original, true, apply);
    }

    public static boolean rgbAvailable() {
        return RGB != null;
    }

    public static void open(int original, boolean alpha, IntConsumer apply) {
        if (alpha ? !available() : !rgbAvailable()) return;
        try {
            if (!alpha) {
                IntConsumer opaque = value -> apply.accept(value | 0xFF000000);
                RGB.invoke(null, Minecraft.getMinecraft().currentScreen, original, opaque);
                return;
            }
            OPEN.invoke(null, Minecraft.getMinecraft().currentScreen, original, true, apply);
        } catch (ReflectiveOperationException | LinkageError error) {
            LogManager.getLogger("AdventuraArcanaCore")
                .warn("Could not open the AngelLib colour picker", error);
        }
    }
}
