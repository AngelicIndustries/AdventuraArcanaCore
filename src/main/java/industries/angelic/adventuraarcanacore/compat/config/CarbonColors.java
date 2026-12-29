package industries.angelic.adventuraarcanacore.compat.config;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Locale;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.IntConsumer;
import java.util.regex.Pattern;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;

import org.apache.logging.log4j.LogManager;

import carbonconfiglib.gui.api.node.INode;
import carbonconfiglib.gui.base.widgets.CarbonEditBox;

/** Carbon strips the Forge entry class when creating its text widgets. Track just those nodes. */
public final class CarbonColors {

    // Virtual Forge properties can opt into a swatch even without an entry class.
    public static final Pattern ARGB = Pattern.compile("[0-9A-Fa-f]{8}");

    private static final Set<INode> colors = Collections.newSetFromMap(new WeakHashMap<>());
    private static Method open;

    private CarbonColors() {}

    public static void register(INode node) {
        if (open == null) {
            try {
                open = Class.forName("industries.angelic.angellib.gui.ColorPicker")
                    .getMethod("open", GuiScreen.class, int.class, boolean.class, IntConsumer.class);
            } catch (ReflectiveOperationException | LinkageError unavailable) {
                return;
            }
        }
        colors.add(node);
    }

    public static boolean supports(INode node) {
        return colors.contains(node);
    }

    public static int color(CarbonEditBox field) {
        String hex = field.getState()
            .getValue()
            .trim()
            .replaceFirst("^(#|0[xX])", "");
        return hex.matches("[a-fA-F0-9]{8}") ? (int) Long.parseLong(hex, 16) : 0xFF000000;
    }

    public static void edit(CarbonEditBox field, Runnable beginEdit) {
        int original = color(field);
        IntConsumer apply = value -> {
            if (value == original) return;
            // Carbon stores edits in a temporary node. Leave the row untouched on Cancel.
            if (!field.isActive()) beginEdit.run();
            field.getState()
                .setValue(String.format(Locale.ROOT, "%08X", value));
        };
        try {
            open.invoke(null, Minecraft.getMinecraft().currentScreen, original, true, apply);
        } catch (ReflectiveOperationException | LinkageError error) {
            LogManager.getLogger("AdventuraArcanaCore")
                .warn("Could not open the AngelLib colour picker", error);
        }
    }
}
